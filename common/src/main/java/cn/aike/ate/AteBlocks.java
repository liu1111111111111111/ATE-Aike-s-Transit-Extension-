package cn.aike.ate;

import cn.aike.ate.block.AteLiftCallButton;
import cn.aike.ate.block.AteLiftPanel;
import cn.aike.ate.block.BrandLiftButtonsBlock;
import cn.aike.ate.block.GlassLiftDoorBlock;
import cn.aike.ate.block.LiftArrivalLightBlock;
import cn.aike.ate.block.LiftArrivalSoundPlayerBlock;
import cn.aike.ate.block.OpaqueLiftDoorBlock;
import mtr.RegistryObject;
import net.minecraft.world.level.block.Block;

public class AteBlocks {

	public static final RegistryObject<Block> ATE_LIFT_CALL_BUTTON = new RegistryObject<>(AteLiftCallButton::new);
	public static final RegistryObject<Block> ATE_LIFT_PANEL = new RegistryObject<>(AteLiftPanel::new);
	public static final RegistryObject<Block> LIFT_ARRIVAL_LIGHT = new RegistryObject<>(LiftArrivalLightBlock::new);
	public static final RegistryObject<Block> LIFT_ARRIVAL_SOUND_PLAYER = new RegistryObject<>(LiftArrivalSoundPlayerBlock::new);
	public static final RegistryObject<Block> GLASS_LIFT_DOOR_1 = new RegistryObject<>(GlassLiftDoorBlock::new);
	public static final RegistryObject<Block> OPAQUE_LIFT_DOOR_1 = new RegistryObject<>(OpaqueLiftDoorBlock::new);

	// ===== 品牌外呼（富士达、日立、迅达）=====
	public static final RegistryObject<Block> HITACHI_VIB681_SINGLE = new RegistryObject<>(() -> new BrandLiftButtonsBlock(
			BrandLiftButtonsBlock.PANEL_SINGLE, BrandLiftButtonsBlock.PANEL_DUAL,
			() -> AteBlockEntityTypes.HITACHI_VIB681_SINGLE_ENTITY.get()));
	public static final RegistryObject<Block> SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE = new RegistryObject<>(() -> new BrandLiftButtonsBlock(
			BrandLiftButtonsBlock.PANEL_SINGLE, BrandLiftButtonsBlock.PANEL_DUAL,
			() -> AteBlockEntityTypes.SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE_ENTITY.get()));

	// ===== 品牌按钮（迅达）=====
	public static final RegistryObject<Block> SCHINDLER_FI_GS_BUTTON_1 = new RegistryObject<>(() -> new BrandLiftButtonsBlock(
			BrandLiftButtonsBlock.BUTTON_SINGLE, BrandLiftButtonsBlock.BUTTON_DUAL,
			() -> AteBlockEntityTypes.SCHINDLER_FI_GS_BUTTON_1_ENTITY.get()));
}
