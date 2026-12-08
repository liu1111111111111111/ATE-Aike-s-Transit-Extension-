package cn.aike.ate.block;

import cn.aike.ate.AteBlockEntityTypes;
import cn.aike.ate.item.ItemDispatchPanelLinker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 电梯智能分配面板（群控派梯）—— v27 全新实现。
 *
 * 与旧版 smart_dispatch_panel 的区别：完全不依赖 MTR 外呼方块实体
 * （TileEntityLiftButtons）的任何内部链路。方块是纯原版 HorizontalBlock +
 * EntityBlock，实体自带原版同步（getUpdateTag / getUpdatePacket /
 * onDataPacket），连接数据用自带的连接器写入，客户端一定能收到。
 *
 * 放置约定与 MTR 外呼一致：FACING = 玩家放置时的水平朝向（面板面向玩家）。
 */
public class GroupDispatchPanelBlock extends HorizontalDirectionalBlock implements EntityBlock {

	/** 整面薄板形状（贴墙一面，厚 1 像素） */
	private static final VoxelShape SHAPE_NORTH = Block.box(0, 0, 0, 16, 16, 1);
	private static final VoxelShape SHAPE_SOUTH = Block.box(0, 0, 15, 16, 16, 16);
	private static final VoxelShape SHAPE_EAST = Block.box(15, 0, 0, 16, 16, 16);
	private static final VoxelShape SHAPE_WEST = Block.box(0, 0, 0, 1, 16, 16);

	public GroupDispatchPanelBlock() {
		super(Properties.of(Material.METAL).strength(1.5f).noOcclusion());
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACING)) {
			case NORTH -> SHAPE_NORTH;
			case SOUTH -> SHAPE_SOUTH;
			case EAST -> SHAPE_EAST;
			case WEST -> SHAPE_WEST;
			default -> SHAPE_NORTH;
		};
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new GroupDispatchPanelEntity(pos, state);
	}

	/** 服务端每刻调用实体的面板逻辑（提交倒计时） */
	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
		return type == AteBlockEntityTypes.GROUP_DISPATCH_PANEL_ENTITY.get() && !world.isClientSide
				? (lvl, pos, st, be) -> ((GroupDispatchPanelEntity) be).tickPanel()
				: null;
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos,
	                             Player player, InteractionHand hand, BlockHitResult hit) {
		// 手持面板连接器时放行，让连接器的 useOn 处理连接/清空
		if (player != null && player.getItemInHand(hand).getItem() instanceof ItemDispatchPanelLinker) {
			return InteractionResult.PASS;
		}

		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}

		final BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity instanceof GroupDispatchPanelEntity entity) {
			final double lx = hit.getLocation().x - pos.getX();
			final double ly = hit.getLocation().y - pos.getY();
			final double lz = hit.getLocation().z - pos.getZ();
			final Direction facing = state.getValue(FACING);

			// 换算成面板横向视觉坐标 u（0 = 玩家左手边）；
			// FACING = 玩家放置朝向，与旧版面板一致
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
