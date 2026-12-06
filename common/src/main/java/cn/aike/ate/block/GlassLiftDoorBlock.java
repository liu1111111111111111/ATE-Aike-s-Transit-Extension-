package cn.aike.ate.block;

import cn.aike.ate.AteBlockEntityTypes;
import cn.aike.ate.AteItems;
import mtr.block.BlockPSDAPGDoorBase;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

public class GlassLiftDoorBlock extends BlockPSDAPGDoorBase {

    @Override
    public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
        return new GlassLiftDoorTileEntity(pos, state);
    }

    @Override
    public Item asItem() {
        return AteItems.GLASS_LIFT_DOOR_1.get();
    }

    public static class GlassLiftDoorTileEntity extends TileEntityPSDAPGDoorBase {

        public GlassLiftDoorTileEntity(BlockPos pos, BlockState state) {
            super(AteBlockEntityTypes.GLASS_LIFT_DOOR_TILE_ENTITY.get(), pos, state);
        }
    }
}