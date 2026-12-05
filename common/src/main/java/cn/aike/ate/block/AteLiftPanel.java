package cn.aike.ate.block;

import cn.aike.ate.AteBlockEntityTypes;
import mtr.block.BlockLiftPanelEven1;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class AteLiftPanel extends BlockLiftPanelEven1 {

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new TileEntityAteLiftPanel(pos, state);
	}

	@Override
	public BlockEntityType<? extends BlockEntityMapper> getType() {
		return AteBlockEntityTypes.ATE_LIFT_PANEL.get();
	}

	public static class TileEntityAteLiftPanel extends BlockLiftPanelEven1.TileEntityLiftPanelEven1 {

		public TileEntityAteLiftPanel(BlockPos pos, BlockState state) {
			super(pos, state);
		}

		@Override
		public BlockEntityType<?> getType() {
			return AteBlockEntityTypes.ATE_LIFT_PANEL.get();
		}
	}
}
