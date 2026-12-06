package cn.aike.ate.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public class BrandLiftButtonsBlockEntity extends AbstractLiftButtonsBlockEntity {

    private final Supplier<BlockEntityType<? extends mtr.mappings.BlockEntityMapper>> entityType;

    public BrandLiftButtonsBlockEntity(BlockPos pos, BlockState state,
                                       Supplier<BlockEntityType<? extends mtr.mappings.BlockEntityMapper>> entityType) {
        super(pos, state);
        this.entityType = entityType;
    }

    @Override
    public BlockEntityType<?> getType() {
        return entityType.get();
    }
}