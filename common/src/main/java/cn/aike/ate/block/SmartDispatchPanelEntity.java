package cn.aike.ate.block;

import mtr.block.BlockLiftTrackFloor;
import mtr.data.Lift;
import mtr.data.RailwayData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 电梯智能分配面板（群控派梯）实体。
 *
 * 按键输入楼层号（0.5 秒内连续按键拼成一条命令，超时自动提交），
 * 提交后在已连接的电梯里挑一部空闲的派过去：先呼到面板本层，再登记目标层。
 * 左屏显示输入的楼层，右屏显示派梯编号（A~Z，按连接顺序编号）。
 *
 * 计时入口：实体的实例 tick() 在 MTR 3.2.2 不会被调用，
 * 由 SmartDispatchPanelBlock.tick(Level, BlockPos, T) 每游戏刻调用 tickPanel()。
 */
public class SmartDispatchPanelEntity extends AbstractLiftButtonsBlockEntity {

	/** 提交倒计时：0.5 秒 = 10 tick，每次按键重置 */
	private static final int COMMIT_TICKS = 10;
	/** 输入缓冲区最大长度 */
	private static final int MAX_INPUT_LENGTH = 4;

	/** 按键对应的字符（3 列 4 行，从左上角开始按行排列） */
	public static final char[] BUTTON_CHARS = {'1', '2', '3', '4', '5', '6', '7', '8', '9', '1', '0', '-'};

	private static final String KEY_DISPLAY_FLOOR = "display_floor";
	private static final String KEY_DISPLAY_LIFT = "display_lift";

	/** 输入缓冲区（未提交的按键） */
	private final StringBuilder inputBuffer = new StringBuilder();
	/** 提交倒计时，0 表示没有待提交的输入 */
	private int commitTimer = 0;

	/** 左屏：最近一次提交的楼层输入 */
	private String displayFloor = "";
	/** 右屏：最近一次派梯的编号（A~Z），无效输入显示 ?? */
	private String displayLift = "";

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

	public SmartDispatchPanelEntity(BlockPos pos, BlockState state) {
		super(pos, state);
	}

	// ===== 计时入口（由方块层派发，服务端每刻执行） =====

	/** 面板服务端逻辑：提交倒计时归零后派梯 */
	public void tickPanel() {
		if (level == null || level.isClientSide) return;

		if (commitTimer > 0) {
			commitTimer--;
			if (commitTimer == 0) {
				submitInput();
			}
		}
	}

	// ===== 按键处理 =====

	/**
	 * 按点击坐标换算按钮序号（3 列 4 行）。
	 * u：面板横向视觉坐标（0 = 玩家左手边），ly：方块内高度 0~1。
	 * 列区：0.08~0.36 / 0.36~0.64 / 0.64~0.92；
	 * 行区（从上到下）：0.48~0.62 / 0.34~0.48 / 0.20~0.34 / 0.06~0.20。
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
			// 无效输入：右屏显示 ??，不派梯
			displayFloor = input;
			displayLift = "??";
			syncDisplay();
			feedback("无效输入：" + input);
			return;
		}

		final List<Lift> lifts = getConnectedLifts();
		if (lifts.isEmpty()) {
			displayFloor = input;
			displayLift = "??";
			syncDisplay();
			feedback("面板未连接电梯");
			return;
		}

		// 在已连接电梯里找有目标楼层的：优先空闲的，全忙则取第一部有该层的
		Lift chosen = null;
		int chosenIndex = -1;
		Integer chosenTargetY = null;
		for (int i = 0; i < lifts.size() && i < 26; i++) {
			final Lift lift = lifts.get(i);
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
			// 没有任何已连接电梯有这个楼层
			displayFloor = input;
			displayLift = "??";
			syncDisplay();
			feedback("电梯没有 " + input + " 层");
			return;
		}

		// 先呼叫到面板本层（该梯有面板这一层时才呼），再登记目标层
		final int panelY = worldPosition.getY();
		if (chosenTargetY != panelY && hasFloorAtY(chosen, panelY)) {
			chosen.pressButton(panelY);
		}
		chosen.pressButton(chosenTargetY);

		displayFloor = input;
		displayLift = String.valueOf((char) ('A' + chosenIndex));
		syncDisplay();
		feedback("已派电梯 " + displayLift + " 去往 " + input + " 层");
	}

	/** 给面板附近的玩家发一条屏幕提示，方便确认按键和连接状态 */
	private void feedback(String message) {
		if (level == null) return;
		final Player player = level.getNearestPlayer(
				worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, 16, false);
		if (player != null) {
			player.displayClientMessage(new TextComponent(message), true);
		}
	}

	private void syncDisplay() {
		setChanged();
		syncData();
	}

	// ===== 连接反馈 =====

	/**
	 * 连接器连上 / 移除器断开楼层轨道时，给附近玩家一条提示，
	 * 让"连没连上"立刻看得见。
	 */
	@Override
	public void registerFloor(BlockPos pos, boolean isAdd) {
		super.registerFloor(pos, isAdd);
		feedback(isAdd ? "已连接楼层轨道（" + pos.getX() + " " + pos.getY() + " " + pos.getZ() + "）"
				: "已断开楼层轨道");
	}

	// ===== 楼层解析 =====

	/**
	 * 把输入解析成楼层数字：纯数字 = 第 n 层，负数 = 地下 n 层。
	 * 单独的 "-" 或空串无效。
	 */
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
		// 去掉结尾的 F/f（如 "1F"）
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

	/** 电梯是否空闲（没有方向指令也没有待执行指令） */
	private static boolean isLiftIdle(Lift lift) {
		return lift.getLiftDirection() == Lift.LiftDirection.NONE && !lift.liftInstructions.hasInstructions();
	}

	private static boolean hasFloorAtY(Lift lift, int y) {
		for (BlockPos floorPos : getLiftFloors(lift)) {
			if (floorPos.getY() == y) return true;
		}
		return false;
	}

	// ===== 已连接电梯 =====

	/** 按连接顺序取已连接的电梯（先连的编号靠前） */
	private List<Lift> getConnectedLifts() {
		final List<Lift> result = new ArrayList<>();
		if (level == null) return result;
		final RailwayData railwayData = RailwayData.getInstance(level);
		if (railwayData == null) return result;

		forEachTrackPosition(level, (trackPos, tile) -> {
			for (final Lift lift : railwayData.lifts) {
				if (lift.hasFloor(trackPos) && !result.contains(lift)) {
					result.add(lift);
				}
			}
		});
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

	// ===== 显示状态存取与同步 =====

	public String getDisplayFloor() {
		return displayFloor;
	}

	public String getDisplayLift() {
		return displayLift;
	}

	@Override
	public void readCompoundTag(CompoundTag compoundTag) {
		super.readCompoundTag(compoundTag);
		displayFloor = compoundTag.getString(KEY_DISPLAY_FLOOR);
		displayLift = compoundTag.getString(KEY_DISPLAY_LIFT);
	}

	@Override
	public void writeCompoundTag(CompoundTag compoundTag) {
		super.writeCompoundTag(compoundTag);
		compoundTag.putString(KEY_DISPLAY_FLOOR, displayFloor);
		compoundTag.putString(KEY_DISPLAY_LIFT, displayLift);
	}
}
