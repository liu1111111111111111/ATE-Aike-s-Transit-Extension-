package cn.aike.ate.block;

import cn.aike.ate.AteBlockEntityTypes;
import mtr.block.BlockLiftButtons;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class AteLiftCallButton extends BlockLiftButtons {

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new TileEntityAteLiftCallButton(pos, state);
	}

	@Override
	public BlockEntityType<? extends BlockEntityMapper> getType() {
		return AteBlockEntityTypes.ATE_LIFT_CALL_BUTTON.get();
	}

	public static class TileEntityAteLiftCallButton extends BlockLiftButtons.TileEntityLiftButtons {

		public TileEntityAteLiftCallButton(BlockPos pos, BlockState state) {
			super(pos, state);
		}

		@Override
		public BlockEntityType<?> getType() {
			return AteBlockEntityTypes.ATE_LIFT_CALL_BUTTON.get();
		}
	}
}
