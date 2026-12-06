package cn.aike.ate.block;

import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * 通用品牌电梯按钮/外呼方块：注册名决定品牌（hitachi_vib681_single、
 * schindler_linea_panel_1_black_single），
 * 模型和贴图按注册名对应。
 */
public class BrandLiftButtonsBlock extends AbstractLiftButtonsBlock {

    // 外呼面板形状（窄条竖版）
    public static final VoxelShape PANEL_SINGLE = Block.box(6.5, 1, 0, 9.5, 14, 0.1);
    public static final VoxelShape PANEL_DUAL = Block.box(5, 1, 0, 11, 14, 0.1);
    // 单按钮形状
    public static final VoxelShape BUTTON_SINGLE = Block.box(5.5, 5, 0, 10.5, 10, 0.1);
    public static final VoxelShape BUTTON_DUAL = Block.box(5.5, 2, 0, 10.5, 12, 0.1);

    private final VoxelShape singleShape;
    private final VoxelShape dualShape;
    private final Supplier<BlockEntityType<? extends BlockEntityMapper>> entityType;

    public BrandLiftButtonsBlock(VoxelShape singleShape, VoxelShape dualShape,
                                 Supplier<BlockEntityType<? extends BlockEntityMapper>> entityType) {
        this.singleShape = singleShape;
        this.dualShape = dualShape;
        this.entityType = entityType;
    }

    @Override
    public BlockEntityType<? extends BlockEntityMapper> getBlockEntityType() {
        return entityType.get();
    }

    @Override
    public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
        return new BrandLiftButtonsBlockEntity(pos, state, entityType);
    }

    @Override
    protected VoxelShape getSingleBaseShape() {
        return singleShape;
    }

    @Override
    protected VoxelShape getDualBaseShape() {
        return dualShape;
    }
}
