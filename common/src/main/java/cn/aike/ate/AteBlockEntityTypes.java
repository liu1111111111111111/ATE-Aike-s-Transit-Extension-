package cn.aike.ate;

import cn.aike.ate.block.AteLiftCallButton;
import cn.aike.ate.block.AteLiftPanel;
import cn.aike.ate.block.BrandLiftButtonsBlockEntity;
import cn.aike.ate.block.GlassLiftDoorBlock;
import cn.aike.ate.block.LiftArrivalLightBlock;
import cn.aike.ate.block.LiftArrivalSoundPlayerEntity;
import cn.aike.ate.block.OpaqueLiftDoorBlock;
import mtr.RegistryObject;
import mtr.mappings.RegistryUtilities;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class AteBlockEntityTypes {

	public static final RegistryObject<BlockEntityType<AteLiftCallButton.TileEntityAteLiftCallButton>> ATE_LIFT_CALL_BUTTON = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(AteLiftCallButton.TileEntityAteLiftCallButton::new, AteBlocks.ATE_LIFT_CALL_BUTTON.get()));

	public static final RegistryObject<BlockEntityType<AteLiftPanel.TileEntityAteLiftPanel>> ATE_LIFT_PANEL = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(AteLiftPanel.TileEntityAteLiftPanel::new, AteBlocks.ATE_LIFT_PANEL.get()));

	public static final RegistryObject<BlockEntityType<LiftArrivalLightBlock.Entity>> LIFT_ARRIVAL_LIGHT_BLOCK_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(LiftArrivalLightBlock.Entity::new, AteBlocks.LIFT_ARRIVAL_LIGHT.get()));

	public static final RegistryObject<BlockEntityType<LiftArrivalSoundPlayerEntity>> LIFT_ARRIVAL_SOUND_PLAYER_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(LiftArrivalSoundPlayerEntity::new, AteBlocks.LIFT_ARRIVAL_SOUND_PLAYER.get()));

	public static final RegistryObject<BlockEntityType<GlassLiftDoorBlock.GlassLiftDoorTileEntity>> GLASS_LIFT_DOOR_TILE_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(GlassLiftDoorBlock.GlassLiftDoorTileEntity::new, AteBlocks.GLASS_LIFT_DOOR_1.get()));

	public static final RegistryObject<BlockEntityType<OpaqueLiftDoorBlock.OpaqueLiftDoorTileEntity>> OPAQUE_LIFT_DOOR_TILE_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(OpaqueLiftDoorBlock.OpaqueLiftDoorTileEntity::new, AteBlocks.OPAQUE_LIFT_DOOR_1.get()));

	// ===== 品牌外呼（富士达、日立、迅达）=====
	public static final RegistryObject<BlockEntityType<BrandLiftButtonsBlockEntity>> HITACHI_VIB681_SINGLE_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(
			(pos, state) -> new BrandLiftButtonsBlockEntity(pos, state, () -> HITACHI_VIB681_SINGLE_ENTITY.get()),
			AteBlocks.HITACHI_VIB681_SINGLE.get()));

	public static final RegistryObject<BlockEntityType<BrandLiftButtonsBlockEntity>> SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(
			(pos, state) -> new BrandLiftButtonsBlockEntity(pos, state, () -> SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE_ENTITY.get()),
			AteBlocks.SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE.get()));

	// ===== 品牌按钮（迅达）=====
	public static final RegistryObject<BlockEntityType<BrandLiftButtonsBlockEntity>> SCHINDLER_FI_GS_BUTTON_1_ENTITY = new RegistryObject<>(() -> RegistryUtilities.getBlockEntityType(
			(pos, state) -> new BrandLiftButtonsBlockEntity(pos, state, () -> SCHINDLER_FI_GS_BUTTON_1_ENTITY.get()),
			AteBlocks.SCHINDLER_FI_GS_BUTTON_1.get()));
}
