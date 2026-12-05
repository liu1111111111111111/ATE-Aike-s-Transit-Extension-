package cn.aike.ate;

import cn.aike.ate.block.AteLiftCallButton;
import cn.aike.ate.block.AteLiftPanel;
import mtr.RegistryObject;
import net.minecraft.world.level.block.Block;

public class AteBlocks {

	public static final RegistryObject<Block> ATE_LIFT_CALL_BUTTON = new RegistryObject<>(AteLiftCallButton::new);
	public static final RegistryObject<Block> ATE_LIFT_PANEL = new RegistryObject<>(AteLiftPanel::new);
}
