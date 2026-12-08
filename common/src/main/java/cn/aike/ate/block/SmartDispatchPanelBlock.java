package cn.aike.ate.block;

import cn.aike.ate.AteBlockEntityTypes;
import cn.aike.ate.item.ItemLiftPartsLinkModifier;
import mtr.Items;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 电梯智能分配面板（群控派梯）。
 *
 * 整面薄板贴墙放置，面板上有 3 列 4 行按键（1~9、首层、0、负号）
 * 和左右两块显示屏。用连接器把面板与电梯的楼层轨道连接后，
 * 输入楼层号即自动派一部空闲电梯过来。
 *
 * 重要：MTR 3.2.2 的方块实体计时入口是「方块的 tick(Level, BlockPos, T)」
 * （EntityBlockMapper.getTicker 只回调方块这一层），实体自己的实例 tick()
 * 不会被任何代码调用。所以面板的提交倒计时必须在这里派发给实体，
 * 这就是此前面板"按了没反应"的根因。
 */
public class SmartDispatchPanelBlock extends AbstractLiftButtonsBlock {

	/** 整面薄板形状（贴墙一面，厚 1 像素） */
	public static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16, 1);

	public SmartDispatchPanelBlock() {
		super();
	}

	@Override
	protected VoxelShape getSingleBaseShape() {
		return SHAPE;
	}

	@Override
	protected VoxelShape getDualBaseShape() {
		return SHAPE;
	}

	@Override
	public BlockEntityType<? extends BlockEntityMapper> getBlockEntityType() {
		return AteBlockEntityTypes.SMART_DISPATCH_PANEL_ENTITY.get();
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new SmartDispatchPanelEntity(pos, state);
	}

	/**
	 * 方块层计时：先保留 MTR 原版外呼实体的清理逻辑，
	 * 再把面板自己的服务端逻辑（提交倒计时）派发给实体。
	 */
	@Override
	public <T extends BlockEntityMapper> void tick(Level world, BlockPos pos, T blockEntity) {
		super.tick(world, pos, blockEntity);
		if (blockEntity instanceof SmartDispatchPanelEntity panel) {
			panel.tickPanel();
		}
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos,
	                             Player player, InteractionHand hand, BlockHitResult hit) {
		// 连接器 / 移除器 / 配件修改器放行，让它们完成连接逻辑
		if (player.isHolding(Items.LIFT_BUTTONS_LINK_CONNECTOR.get())
				|| player.isHolding(Items.LIFT_BUTTONS_LINK_REMOVER.get())
				|| player.getMainHandItem().getItem() instanceof ItemLiftPartsLinkModifier
				|| player.getOffhandItem().getItem() instanceof ItemLiftPartsLinkModifier) {
			return InteractionResult.PASS;
		}

		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}

		final BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity instanceof SmartDispatchPanelEntity entity) {
			final double lx = hit.getLocation().x - pos.getX();
			final double ly = hit.getLocation().y - pos.getY();
			final double lz = hit.getLocation().z - pos.getZ();
			final Direction facing = state.getValue(FACING);

			// 换算成面板横向视觉坐标 u（0 = 玩家左手边）
			final double u;
			switch (facing) {
				case NORTH -> u = lx;
				case SOUTH -> u = 1 - lx;
				case EAST -> u = lz;
				default -> u = 1 - lz;
			}

			final int index = entity.getButtonIndex(u, ly);
			if (index >= 0) {
				entity.onButtonPressed(index);
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.CONSUME;
	}
}
