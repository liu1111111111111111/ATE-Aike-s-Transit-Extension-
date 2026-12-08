package cn.aike.ate.block;

import cn.aike.ate.AteBlockEntityTypes;
import mtr.block.BlockLiftTrackFloor;
import mtr.data.Lift;
import mtr.data.RailwayData;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 电梯智能分配面板（群控派梯）实体 —— v27 全新实现。
 *
 * 不再继承 MTR 的 TileEntityLiftButtons：连接的楼层轨道存在自己的
 * NBT 里，客户端同步走原版标准链路（getUpdateTag / getUpdatePacket /
 * onDataPacket），不经过 MTR 的任何同步代码，客户端一定能收到。
 *
 * 按键输入楼层号（5 秒内连续按键拼成一条命令，超时自动提交），
 * 提交后在已连接的电梯里挑一部空闲的，先显示派梯编号，延迟 8.5 秒才
 * 真正呼叫：先呼到面板本层，再登记目标层——给玩家留出找电梯的时间。
 * 左屏显示输入的楼层，右屏显示派梯编号（A~Z，按连接顺序编号）。
 */
public class GroupDispatchPanelEntity extends BlockEntityMapper {

	/** 提交倒计时：5 秒 = 100 tick，每次按键重置 */
	private static final int COMMIT_TICKS = 100;
	/** 派遣执行延迟：8.5 秒 = 170 tick */
	private static final int DISPATCH_DELAY_TICKS = 170;
	/** 输入缓冲区最大长度 */
	private static final int MAX_INPUT_LENGTH = 4;

	/** 按键对应的字符（3 列 4 行，从左上角开始按行排列） */
	public static final char[] BUTTON_CHARS = {'1', '2', '3', '4', '5', '6', '7', '8', '9', '1', '0', '-'};

	private static final String KEY_TRACK_POSITIONS = "track_positions";
	private static final String KEY_DISPLAY_FLOOR = "display_floor";
	private static final String KEY_DISPLAY_LIFT = "display_lift";

	/** 已连接的楼层轨道（按连接顺序，服务端与客户端各持一份） */
	private final List<BlockPos> trackPositions = new ArrayList<>();

	/** 输入缓冲区（未提交的按键） */
	private final StringBuilder inputBuffer = new StringBuilder();
	/** 提交倒计时，0 表示没有待提交的输入 */
	private int commitTimer = 0;

	/** 左屏：最近一次提交的楼层输入 */
	private String displayFloor = "";
	/** 右屏：最近一次派梯的编号（A~Z），无效输入显示 ?? */
	private String displayLift = "";

	/** 待执行的派遣：延迟期内的新输入会追加新的派遣，各排各的倒计时 */
	private static final class PendingDispatch {
		final Lift lift;
		final int targetY;
		final String liftLetter;
		int ticksRemaining;

		PendingDispatch(Lift lift, int targetY, String liftLetter) {
			this.lift = lift;
			this.targetY = targetY;
			this.liftLetter = liftLetter;
			this.ticksRemaining = DISPATCH_DELAY_TICKS;
		}
	}

	/** 待执行的派遣队列 */
	private final List<PendingDispatch> pendingDispatches = new ArrayList<>();

	/** Lift.floors 是 protected，反射读取一次后缓存 */
	private static Field liftFloorsField;

	static {
		try {
			liftFloorsField = Lift.class.getDeclaredField("floors");
			liftFloorsField.setAccessible(true);
		} catch (Exception e) {
			liftFloorsField = null;
		}
	}

	@SuppressWarnings("unchecked")
	public GroupDispatchPanelEntity(BlockPos pos, BlockState state) {
		super((BlockEntityType<? extends BlockEntityMapper>) AteBlockEntityTypes.GROUP_DISPATCH_PANEL_ENTITY.get(), pos, state);
	}

	// ===== 连接管理（由自带连接器调用，仅服务端） =====

	/** 连接一条楼层轨道 */
	public void connectTrack(BlockPos trackPos) {
		if (level == null || level.isClientSide) return;
		if (!trackPositions.contains(trackPos)) {
			trackPositions.add(trackPos);
		}
		syncToClients();
		feedback("已连接楼层轨道（" + trackPos.getX() + " " + trackPos.getY() + " " + trackPos.getZ() + "）");
	}

	/** 清空所有连接 */
	public void clearTracks() {
		if (level == null || level.isClientSide) return;
		trackPositions.clear();
		pendingDispatches.clear();
		syncToClients();
		feedback("已清空面板连接");
	}

	/** 已连接的楼层轨道（渲染器客户端直接读这份同步数据） */
	public List<BlockPos> getTrackPositions() {
		return Collections.unmodifiableList(trackPositions);
	}

	// ===== 服务端每刻逻辑（由方块层 getTicker 派发） =====

	public void tickPanel() {
		if (level == null || level.isClientSide) return;

		if (commitTimer > 0) {
			commitTimer--;
			if (commitTimer == 0) {
				submitInput();
			}
		}

		// 各派遣独立倒计时，到点执行
		if (!pendingDispatches.isEmpty()) {
			final List<PendingDispatch> executed = new ArrayList<>();
			for (final PendingDispatch dispatch : pendingDispatches) {
				dispatch.ticksRemaining--;
				if (dispatch.ticksRemaining <= 0) {
					executeDispatch(dispatch);
					executed.add(dispatch);
				}
			}
			pendingDispatches.removeAll(executed);
		}
	}

	// ===== 按键处理 =====

	/**
	 * 按点击坐标换算按钮序号（3 列 4 行）。
	 * u：面板横向视觉坐标（0 = 玩家左手边），ly：方块内高度 0~1。
	 */
	public int getButtonIndex(double u, double ly) {
		final int col;
		if (u >= 0.08 && u < 0.36) {
			col = 0;
		} else if (u >= 0.36 && u < 0.64) {
			col = 1;
		} else if (u >= 0.64 && u <= 0.92) {
			col = 2;
		} else {
			return -1;
		}

		final int row;
		if (ly >= 0.48 && ly < 0.62) {
			row = 0;
		} else if (ly >= 0.34 && ly < 0.48) {
			row = 1;
		} else if (ly >= 0.20 && ly < 0.34) {
			row = 2;
		} else if (ly >= 0.06 && ly < 0.20) {
			row = 3;
		} else {
			return -1;
		}

		return row * 3 + col;
	}

	/** 按下按钮：拼入输入缓冲区并重置 0.5 秒提交定时器 */
	public void onButtonPressed(int index) {
		if (index < 0 || index >= BUTTON_CHARS.length) return;
		if (level == null || level.isClientSide) return;

		if (inputBuffer.length() >= MAX_INPUT_LENGTH) {
			inputBuffer.setLength(0);
		}
		inputBuffer.append(BUTTON_CHARS[index]);
		commitTimer = COMMIT_TICKS;
	}

	/** 提交输入：解析楼层并派梯 */
	private void submitInput() {
		final String input = inputBuffer.toString();
		inputBuffer.setLength(0);

		final Integer targetFloorNumber = parseFloorNumber(input);
		if (targetFloorNumber == null) {
			displayFloor = input;
			displayLift = "??";
			syncToClients();
			feedback("无效输入：" + input);
			return;
		}

		final List<Lift> lifts = getConnectedLifts();
		if (lifts.isEmpty()) {
			displayFloor = input;
			displayLift = "??";
			syncToClients();
			feedback("面板未连接电梯");
			return;
		}

		// 在已连接电梯里找有目标楼层的：跳过已在派遣等待中的，
		// 优先空闲的，全忙则取第一部有该层的
		Lift chosen = null;
		int chosenIndex = -1;
		Integer chosenTargetY = null;
		for (int i = 0; i < lifts.size() && i < 26; i++) {
			final Lift lift = lifts.get(i);
			if (isLiftPending(lift)) continue;
			final Integer targetY = findFloorY(lift, targetFloorNumber);
			if (targetY == null) continue;
			if (isLiftIdle(lift)) {
				chosen = lift;
				chosenIndex = i;
				chosenTargetY = targetY;
				break;
			}
			if (chosen == null) {
				chosen = lift;
				chosenIndex = i;
				chosenTargetY = targetY;
			}
		}

		if (chosen == null || chosenTargetY == null) {
			displayFloor = input;
			displayLift = "??";
			syncToClients();
			feedback(allLiftsPending(lifts) ? "电梯都在派遣中" : "电梯没有 " + input + " 层");
			return;
		}

		// 先显示派梯编号，延迟 8.5 秒再真正呼叫，给玩家留出找电梯的时间；
		// 等待期内的新输入会追加派遣下一部电梯
		final String liftLetter = String.valueOf((char) ('A' + chosenIndex));
		pendingDispatches.add(new PendingDispatch(chosen, chosenTargetY, liftLetter));

		displayFloor = input;
		displayLift = liftLetter;
		syncToClients();
		feedback("已派电梯 " + liftLetter + " 去往 " + input + " 层，8.5 秒后呼叫");
	}

	/** 该电梯是否已在派遣等待中 */
	private boolean isLiftPending(Lift lift) {
		for (final PendingDispatch dispatch : pendingDispatches) {
			if (dispatch.lift == lift) return true;
		}
		return false;
	}

	/** 所有已连接电梯都在派遣等待中 */
	private boolean allLiftsPending(List<Lift> lifts) {
		if (lifts.isEmpty()) return false;
		for (final Lift lift : lifts) {
			if (!isLiftPending(lift)) return false;
		}
		return true;
	}

	/** 派遣倒计时到点：真正呼叫电梯（先呼到面板本层，再登记目标层） */
	private void executeDispatch(PendingDispatch dispatch) {
		final int panelY = worldPosition.getY();
		if (dispatch.targetY != panelY && hasFloorAtY(dispatch.lift, panelY)) {
			dispatch.lift.pressButton(panelY);
		}
		dispatch.lift.pressButton(dispatch.targetY);
		feedback("电梯 " + dispatch.liftLetter + " 已呼叫");
	}

	/** 给面板附近的玩家发一条屏幕提示 */
	private void feedback(String message) {
		if (level == null) return;
		final Player player = level.getNearestPlayer(
				worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, 16, false);
		if (player != null) {
			player.displayClientMessage(new TextComponent(message), true);
		}
	}

	// ===== 楼层解析与派梯 =====

	private static Integer parseFloorNumber(String input) {
		if (input == null || input.isEmpty()) return null;
		try {
			return Integer.parseInt(input);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * 楼层名牌转数字："5" → 5，"5F" → 5，"G" → 1，"B2" → -2，"-2" → -2，
	 * 其余（如 "大堂"）不识别。
	 */
	private static Integer floorNameToNumber(String name) {
		if (name == null || name.isEmpty()) return null;
		String s = name.trim();
		if (s.isEmpty()) return null;
		final char c0 = Character.toUpperCase(s.charAt(0));
		try {
			if (c0 == 'G' && s.length() == 1) return 1;
			if (c0 == 'B' && s.length() > 1) {
				return -Integer.parseInt(s.substring(1));
			}
			if (c0 == '-') {
				return -Integer.parseInt(s.substring(1));
			}
		} catch (NumberFormatException e) {
			return null;
		}
		final char last = Character.toUpperCase(s.charAt(s.length() - 1));
		if (last == 'F' && s.length() > 1) {
			s = s.substring(0, s.length() - 1);
		}
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/** 在电梯楼层里找目标楼层对应的 Y 坐标 */
	private Integer findFloorY(Lift lift, int targetFloorNumber) {
		for (BlockPos floorPos : getLiftFloors(lift)) {
			if (level.getBlockEntity(floorPos) instanceof BlockLiftTrackFloor.TileEntityLiftTrackFloor tile) {
				final Integer floorNumber = floorNameToNumber(tile.getFloorNumber());
				if (floorNumber != null && floorNumber == targetFloorNumber) {
					return floorPos.getY();
				}
			}
		}
		return null;
	}

	private static boolean isLiftIdle(Lift lift) {
		return lift.getLiftDirection() == Lift.LiftDirection.NONE && !lift.liftInstructions.hasInstructions();
	}

	private static boolean hasFloorAtY(Lift lift, int y) {
		for (BlockPos floorPos : getLiftFloors(lift)) {
			if (floorPos.getY() == y) return true;
		}
		return false;
	}

	/** 按连接顺序取已连接的电梯（先连的编号靠前） */
	private List<Lift> getConnectedLifts() {
		final List<Lift> result = new ArrayList<>();
		if (level == null) return result;
		final RailwayData railwayData = RailwayData.getInstance(level);
		if (railwayData == null) return result;

		for (final BlockPos trackPos : trackPositions) {
			for (final Lift lift : railwayData.lifts) {
				if (lift.hasFloor(trackPos) && !result.contains(lift)) {
					result.add(lift);
				}
			}
		}
		return result;
	}

	@SuppressWarnings("unchecked")
	private static List<BlockPos> getLiftFloors(Lift lift) {
		if (liftFloorsField == null) return Collections.emptyList();
		try {
			final Object value = liftFloorsField.get(lift);
			if (value instanceof List) {
				return (List<BlockPos>) value;
			}
		} catch (Exception ignored) {
		}
		return Collections.emptyList();
	}

	// ===== 显示状态读取 =====

	public String getDisplayFloor() {
		return displayFloor;
	}

	public String getDisplayLift() {
		return displayLift;
	}

	// ===== 存档与客户端同步（原版标准链路） =====

	/** 同步给所有客户端：标脏 + 让区块源把方块实体数据包发出去 */
	private void syncToClients() {
		setChanged();
		if (level instanceof ServerLevel serverLevel) {
			serverLevel.getChunkSource().blockChanged(worldPosition);
		}
	}

	@Override
	public CompoundTag getUpdateTag() {
		final CompoundTag tag = super.getUpdateTag();
		writeCompoundTag(tag);
		return tag;
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public void readCompoundTag(CompoundTag compoundTag) {
		super.readCompoundTag(compoundTag);
		trackPositions.clear();
		for (final long data : compoundTag.getLongArray(KEY_TRACK_POSITIONS)) {
			trackPositions.add(BlockPos.of(data));
		}
		displayFloor = compoundTag.getString(KEY_DISPLAY_FLOOR);
		displayLift = compoundTag.getString(KEY_DISPLAY_LIFT);
	}

	@Override
	public void writeCompoundTag(CompoundTag compoundTag) {
		super.writeCompoundTag(compoundTag);
		final long[] data = new long[trackPositions.size()];
		for (int i = 0; i < trackPositions.size(); i++) {
			data[i] = trackPositions.get(i).asLong();
		}
		compoundTag.putLongArray(KEY_TRACK_POSITIONS, data);
		compoundTag.putString(KEY_DISPLAY_FLOOR, displayFloor);
		compoundTag.putString(KEY_DISPLAY_LIFT, displayLift);
	}
}
