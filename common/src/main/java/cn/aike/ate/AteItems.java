package cn.aike.ate;

import cn.aike.ate.item.ItemGlassLiftDoor;
import cn.aike.ate.item.ItemDispatchPanelLinker;
import cn.aike.ate.item.ItemLiftAutoConnector;
import cn.aike.ate.item.ItemLiftPartsLinkModifier;
import cn.aike.ate.item.ItemOpaqueLiftDoor;
import mtr.RegistryObject;
import mtr.mappings.RegistryUtilities;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public class AteItems {
	public static final RegistryObject<Item> LIFT_FLOOR_SETTER =
			new RegistryObject<>(() -> new Item(RegistryUtilities.createItemProperties(AteItemGroups.TOOL_GROUP::get).stacksTo(1)));
	public static final RegistryObject<Item> MOD_LOGO =
			new RegistryObject<>(() -> new Item(RegistryUtilities.createItemProperties(AteItemGroups.TOOL_GROUP::get).stacksTo(1)));
	public static final RegistryObject<Item> LIFT_BUTTON_AUTO_CONNECTOR =
			new RegistryObject<>(ItemLiftAutoConnector::new);
	public static final RegistryObject<Item> LIFT_ARRIVAL_LIGHT =
			new RegistryObject<>(() -> new BlockItem(AteBlocks.LIFT_ARRIVAL_LIGHT.get(), RegistryUtilities.createItemProperties(AteItemGroups.BLOCK_GROUP::get)));
	public static final RegistryObject<Item> LIFT_ARRIVAL_SOUND_PLAYER =
			new RegistryObject<>(() -> new BlockItem(AteBlocks.LIFT_ARRIVAL_SOUND_PLAYER.get(), RegistryUtilities.createItemProperties(AteItemGroups.BLOCK_GROUP::get)));
	public static final RegistryObject<Item> ONBOARD_TOOL =
			new RegistryObject<>(() -> new Item(RegistryUtilities.createItemProperties(AteItemGroups.TOOL_GROUP::get).stacksTo(1)));
	public static final RegistryObject<Item> OPAQUE_LIFT_DOOR_1 =
			new RegistryObject<>(() -> new ItemOpaqueLiftDoor(RegistryUtilities.createItemProperties(AteItemGroups.BLOCK_GROUP::get)));
	public static final RegistryObject<Item> GLASS_LIFT_DOOR_1 =
			new RegistryObject<>(() -> new ItemGlassLiftDoor(RegistryUtilities.createItemProperties(AteItemGroups.BLOCK_GROUP::get)));
	public static final RegistryObject<Item> LIFT_PARTS_LINK_MODIFIER =
			new RegistryObject<>(() -> new ItemLiftPartsLinkModifier(true));

	// ===== 智能分配面板 v27（全新实现）=====
	public static final RegistryObject<Item> DISPATCH_PANEL_LINKER =
			new RegistryObject<>(ItemDispatchPanelLinker::new);
}
