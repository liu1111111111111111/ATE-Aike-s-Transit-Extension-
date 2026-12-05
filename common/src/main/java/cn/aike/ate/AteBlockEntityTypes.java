package cn.aike.ate;

import mtr.render.RenderLiftButtons;
import cn.aike.ate.block.AteLiftCallButton;
import cn.aike.ate.block.AteLiftPanel;
import mtr.RegistryObject;
import mtr.mappings.RegistryUtilities;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class AteBlockEntityTypes {

	public static final RegistryObject<BlockEntityType<AteLiftCallButton.TileEntityAteLiftCallButton>> ATE_LIFT_CALL_BUTTON = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(AteLiftCallButton.TileEntityAteLiftCallButton::new, AteBlocks.ATE_LIFT_CALL_BUTTON.get()));

	public static final RegistryObject<BlockEntityType<AteLiftPanel.TileEntityAteLiftPanel>> ATE_LIFT_PANEL = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(AteLiftPanel.TileEntityAteLiftPanel::new, AteBlocks.ATE_LIFT_PANEL.get()));
}
