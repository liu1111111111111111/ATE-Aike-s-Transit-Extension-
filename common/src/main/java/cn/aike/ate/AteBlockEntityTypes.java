package cn.aike.ate;

import cn.aike.ate.block.AteLiftCallButton;
import mtr.RegistryObject;
import mtr.mappings.RegistryUtilities;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class AteBlockEntityTypes {

	public static final RegistryObject<BlockEntityType<AteLiftCallButton.TileEntityAteLiftCallButton>> ATE_LIFT_CALL_BUTTON = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(AteLiftCallButton.TileEntityAteLiftCallButton::new, AteBlocks.ATE_LIFT_CALL_BUTTON.get()));
}
