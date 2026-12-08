package cn.aike.ate;

import cn.aike.ate.block.AteLiftPanel;
import cn.aike.ate.block.BrandLiftButtonsBlock;
import cn.aike.ate.block.GlassLiftDoorBlock;
import cn.aike.ate.block.GroupDispatchPanelBlock;
import cn.aike.ate.block.LiftArrivalLightBlock;
import cn.aike.ate.block.LiftArrivalSoundPlayerBlock;
import cn.aike.ate.block.OpaqueLiftDoorBlock;
import cn.aike.ate.block.SmartDispatchPanelBlock;
import mtr.RegistryObject;
import net.minecraft.world.level.block.Block;

public class AteBlocks {

	public static final RegistryObject<Block> ATE_LIFT_PANEL = new RegistryObject<>(AteLiftPanel::new);
	public static final RegistryObject<Block> LIFT_ARRIVAL_LIGHT = new RegistryObject<>(LiftArrivalLightBlock::new);
	public static final RegistryObject<Block> LIFT_ARRIVAL_SOUND_PLAYER = new RegistryObject<>(LiftArrivalSoundPlayerBlock::new);
	public static final RegistryObject<Block> GLASS_LIFT_DOOR_1 = new RegistryObject<>(GlassLiftDoorBlock::new);
	public static final RegistryObject<Block> OPAQUE_LIFT_DOOR_1 = new RegistryObject<>(OpaqueLiftDoorBlock::new);

	// ===== 品牌外呼（富士达、日立、迅达）=====
	public static final RegistryObject<Block> FUJITEC_MIC400_1 = new RegistryObject<>(() -> new BrandLiftButtonsBlock(
			BrandLiftButtonsBlock.PANEL_SINGLE, BrandLiftButtonsBlock.PANEL_DUAL,
			() -> AteBlockEntityTypes.FUJITEC_MIC400_1_ENTITY.get()));
	public static final RegistryObject<Block> HITACHI_VIB681_SINGLE = new RegistryObject<>(() -> new BrandLiftButtonsBlock(
			BrandLiftButtonsBlock.PANEL_SINGLE, BrandLiftButtonsBlock.PANEL_DUAL,
			() -> AteBlockEntityTypes.HITACHI_VIB681_SINGLE_ENTITY.get()));
	public static final RegistryObject<Block> SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE = new RegistryObject<>(() -> new BrandLiftButtonsBlock(
			BrandLiftButtonsBlock.PANEL_SINGLE, BrandLiftButtonsBlock.PANEL_DUAL,
			() -> AteBlockEntityTypes.SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE_ENTITY.get()));

	// ===== 智能分配面板（群控派梯）=====
	public static final RegistryObject<Block> SMART_DISPATCH_PANEL = new RegistryObject<>(SmartDispatchPanelBlock::new);

	// ===== 智能分配面板 v27（全新实现，自带同步与连接器）=====
	public static final RegistryObject<Block> GROUP_DISPATCH_PANEL = new RegistryObject<>(GroupDispatchPanelBlock::new);
}
