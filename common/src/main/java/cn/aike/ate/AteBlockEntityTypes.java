package cn.aike.ate;

import cn.aike.ate.block.AteLiftPanel;
import cn.aike.ate.block.BrandLiftButtonsBlockEntity;
import cn.aike.ate.block.GlassLiftDoorBlock;
import cn.aike.ate.block.GroupDispatchPanelEntity;
import cn.aike.ate.block.LiftArrivalLightBlock;
import cn.aike.ate.block.LiftArrivalSoundPlayerEntity;
import cn.aike.ate.block.OpaqueLiftDoorBlock;
import cn.aike.ate.block.SmartDispatchPanelEntity;
import mtr.RegistryObject;
import mtr.mappings.RegistryUtilities;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class AteBlockEntityTypes {

	public static final RegistryObject<BlockEntityType<AteLiftPanel.TileEntityAteLiftPanel>> ATE_LIFT_PANEL = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(AteLiftPanel.TileEntityAteLiftPanel::new, AteBlocks.ATE_LIFT_PANEL.get()));

	public static final RegistryObject<BlockEntityType<LiftArrivalLightBlock.Entity>> LIFT_ARRIVAL_LIGHT_BLOCK_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(LiftArrivalLightBlock.Entity::new, AteBlocks.LIFT_ARRIVAL_LIGHT.get()));

	public static final RegistryObject<BlockEntityType<LiftArrivalSoundPlayerEntity>> LIFT_ARRIVAL_SOUND_PLAYER_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(LiftArrivalSoundPlayerEntity::new, AteBlocks.LIFT_ARRIVAL_SOUND_PLAYER.get()));

	public static final RegistryObject<BlockEntityType<GlassLiftDoorBlock.GlassLiftDoorTileEntity>> GLASS_LIFT_DOOR_TILE_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(GlassLiftDoorBlock.GlassLiftDoorTileEntity::new, AteBlocks.GLASS_LIFT_DOOR_1.get()));

	public static final RegistryObject<BlockEntityType<OpaqueLiftDoorBlock.OpaqueLiftDoorTileEntity>> OPAQUE_LIFT_DOOR_TILE_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(OpaqueLiftDoorBlock.OpaqueLiftDoorTileEntity::new, AteBlocks.OPAQUE_LIFT_DOOR_1.get()));

	// ===== 品牌外呼（富士达、日立、迅达）=====
	public static final RegistryObject<BlockEntityType<BrandLiftButtonsBlockEntity>> FUJITEC_MIC400_1_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(
			(pos, state) -> new BrandLiftButtonsBlockEntity(pos, state, () -> AteBlockEntityTypes.FUJITEC_MIC400_1_ENTITY.get()),
			AteBlocks.FUJITEC_MIC400_1.get()));
	public static final RegistryObject<BlockEntityType<BrandLiftButtonsBlockEntity>> HITACHI_VIB681_SINGLE_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(
			(pos, state) -> new BrandLiftButtonsBlockEntity(pos, state, () -> AteBlockEntityTypes.HITACHI_VIB681_SINGLE_ENTITY.get()),
			AteBlocks.HITACHI_VIB681_SINGLE.get()));

	public static final RegistryObject<BlockEntityType<BrandLiftButtonsBlockEntity>> SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(
			(pos, state) -> new BrandLiftButtonsBlockEntity(pos, state, () -> AteBlockEntityTypes.SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE_ENTITY.get()),
			AteBlocks.SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE.get()));

	// ===== 智能分配面板（群控派梯）=====
	public static final RegistryObject<BlockEntityType<SmartDispatchPanelEntity>> SMART_DISPATCH_PANEL_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(
			SmartDispatchPanelEntity::new,
			AteBlocks.SMART_DISPATCH_PANEL.get()));

	// ===== 智能分配面板 v27（全新实现，自带同步与连接器）=====
	public static final RegistryObject<BlockEntityType<GroupDispatchPanelEntity>> GROUP_DISPATCH_PANEL_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(
			GroupDispatchPanelEntity::new,
			AteBlocks.GROUP_DISPATCH_PANEL.get()));
}
