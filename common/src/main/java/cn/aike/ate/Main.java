package cn.aike.ate;

import cn.aike.ate.network.SetSoundIndexPacket;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Main {

	public static final String MOD_ID = "ate";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	public static void init(RegistriesWrapper registries) {
		// ===== 原有内容（富士达）=====
		registries.registerBlockAndItem("fujitec_mic400_1", AteBlocks.FUJITEC_MIC400_1, AteItemGroups.BLOCK_GROUP);
		registries.registerBlockEntityType("fujitec_mic400_1", AteBlockEntityTypes.FUJITEC_MIC400_1_ENTITY);
		registries.registerBlockAndItem("fujitec_mic400_1_panel", AteBlocks.ATE_LIFT_PANEL, AteItemGroups.BLOCK_GROUP);
		registries.registerBlockEntityType("fujitec_mic400_1_panel", AteBlockEntityTypes.ATE_LIFT_PANEL);

		// ===== 新增方块 =====
		registries.registerBlockAndItem("lift_arrival_light", AteBlocks.LIFT_ARRIVAL_LIGHT, AteItemGroups.BLOCK_GROUP);
		registries.registerBlockEntityType("lift_arrival_light", AteBlockEntityTypes.LIFT_ARRIVAL_LIGHT_BLOCK_ENTITY);

		registries.registerBlockAndItem("lift_arrival_sound_player", AteBlocks.LIFT_ARRIVAL_SOUND_PLAYER, AteItemGroups.BLOCK_GROUP);
		registries.registerBlockEntityType("lift_arrival_sound_player", AteBlockEntityTypes.LIFT_ARRIVAL_SOUND_PLAYER_ENTITY);

		// ===== 品牌外呼与按钮（注册名和贴图文件一一对应）=====
		registries.registerBlockAndItem("hitachi_vib681_single", AteBlocks.HITACHI_VIB681_SINGLE, AteItemGroups.BLOCK_GROUP);
		registries.registerBlockEntityType("hitachi_vib681_single", AteBlockEntityTypes.HITACHI_VIB681_SINGLE_ENTITY);

		registries.registerBlockAndItem("schindler_linea_panel_1_black_single", AteBlocks.SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE, AteItemGroups.BLOCK_GROUP);
		registries.registerBlockEntityType("schindler_linea_panel_1_black_single", AteBlockEntityTypes.SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE_ENTITY);

		// ===== 智能分配面板（群控派梯）=====
		registries.registerBlockAndItem("smart_dispatch_panel", AteBlocks.SMART_DISPATCH_PANEL, AteItemGroups.BLOCK_GROUP);
		registries.registerBlockEntityType("smart_dispatch_panel", AteBlockEntityTypes.SMART_DISPATCH_PANEL_ENTITY);

		// ===== 智能分配面板 v27（全新实现，自带同步与连接器）=====
		registries.registerBlockAndItem("group_dispatch_panel", AteBlocks.GROUP_DISPATCH_PANEL, AteItemGroups.BLOCK_GROUP);
		registries.registerBlockEntityType("group_dispatch_panel", AteBlockEntityTypes.GROUP_DISPATCH_PANEL_ENTITY);
		registries.registerItem("dispatch_panel_linker", AteItems.DISPATCH_PANEL_LINKER, AteItemGroups.TOOL_GROUP);


		// 电梯门：方块不自动生成物品，用自定义物品（能一次放两格宽）
		registries.registerBlock("glass_lift_door_1", AteBlocks.GLASS_LIFT_DOOR_1);
		registries.registerBlockEntityType("glass_lift_door_1", AteBlockEntityTypes.GLASS_LIFT_DOOR_TILE_ENTITY);
		registries.registerItem("glass_lift_door_1", AteItems.GLASS_LIFT_DOOR_1, AteItemGroups.BLOCK_GROUP);

		registries.registerBlock("opaque_lift_door_1", AteBlocks.OPAQUE_LIFT_DOOR_1);
		registries.registerBlockEntityType("opaque_lift_door_1", AteBlockEntityTypes.OPAQUE_LIFT_DOOR_TILE_ENTITY);
		registries.registerItem("opaque_lift_door_1", AteItems.OPAQUE_LIFT_DOOR_1, AteItemGroups.BLOCK_GROUP);

		// ===== 新增独立物品 =====
		registries.registerItem("lift_floor_setter", AteItems.LIFT_FLOOR_SETTER, AteItemGroups.TOOL_GROUP);
		registries.registerItem("lift_auto_connector", AteItems.LIFT_BUTTON_AUTO_CONNECTOR, AteItemGroups.TOOL_GROUP);
		registries.registerItem("lift_parts_link_modifier", AteItems.LIFT_PARTS_LINK_MODIFIER, AteItemGroups.TOOL_GROUP);
		registries.registerItem("mod_logo", AteItems.MOD_LOGO, AteItemGroups.TOOL_GROUP);
		registries.registerItem("onboard_tool", AteItems.ONBOARD_TOOL, AteItemGroups.TOOL_GROUP);

		// ===== 到站音效 =====
		registries.registerSoundEvent("lift_arrival_sound_1", AteSounds.LIFT_ARRIVAL_SOUND_1.get());
		registries.registerSoundEvent("lift_arrival_sound_2", AteSounds.LIFT_ARRIVAL_SOUND_2.get());
		registries.registerSoundEvent("lift_arrival_sound_3", AteSounds.LIFT_ARRIVAL_SOUND_3.get());
		registries.registerSoundEvent("lift_arrival_sound_4", AteSounds.LIFT_ARRIVAL_SOUND_4.get());
		registries.registerSoundEvent("lift_arrival_sound_5", AteSounds.LIFT_ARRIVAL_SOUND_5.get());
		registries.registerSoundEvent("lift_arrival_sound_6", AteSounds.LIFT_ARRIVAL_SOUND_6.get());
		registries.registerSoundEvent("lift_arrival_sound_7", AteSounds.LIFT_ARRIVAL_SOUND_7.get());
		registries.registerSoundEvent("lift_arrival_sound_8", AteSounds.LIFT_ARRIVAL_SOUND_8.get());
		registries.registerSoundEvent("lift_arrival_sound_9", AteSounds.LIFT_ARRIVAL_SOUND_9.get());
		registries.registerSoundEvent("lift_arrival_sound_10", AteSounds.LIFT_ARRIVAL_SOUND_10.get());

		// ===== 网络包 =====
		SetSoundIndexPacket.register();
	}
}
