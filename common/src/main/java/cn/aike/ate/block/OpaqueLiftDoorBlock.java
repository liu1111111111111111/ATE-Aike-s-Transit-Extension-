package cn.aike.ate.block;

import cn.aike.ate.AteBlockEntityTypes;
import cn.aike.ate.AteItems;
import mtr.block.BlockPSDAPGDoorBase;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

public class OpaqueLiftDoorBlock extends BlockPSDAPGDoorBase {

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new OpaqueLiftDoorTileEntity(pos, state);
	}

	@Override
	public Item asItem() {
		return AteItems.OPAQUE_LIFT_DOOR_1.get();
	}

	public static class OpaqueLiftDoorTileEntity extends TileEntityPSDAPGDoorBase {

		public OpaqueLiftDoorTileEntity(BlockPos pos, BlockState state) {
			super(AteBlockEntityTypes.OPAQUE_LIFT_DOOR_TILE_ENTITY.get(), pos, state);
		}
	}
}
