package cn.aike.ate;

import mtr.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class AteItemGroups {

	public static final CreativeModeTab BLOCK_GROUP = CreativeModeTabs.registerCreativeModeTab("ate:block_group",
			() -> new ItemStack(AteItems.MOD_LOGO.get()),
			stacks -> {
				stacks.add(new ItemStack(AteBlocks.ATE_LIFT_CALL_BUTTON.get()));
				stacks.add(new ItemStack(AteBlocks.ATE_LIFT_PANEL.get()));
				stacks.add(new ItemStack(AteBlocks.HITACHI_VIB681_SINGLE.get()));
				stacks.add(new ItemStack(AteBlocks.SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE.get()));
				stacks.add(new ItemStack(AteBlocks.SCHINDLER_FI_GS_BUTTON_1.get()));
				stacks.add(new ItemStack(AteBlocks.LIFT_ARRIVAL_LIGHT.get()));
				stacks.add(new ItemStack(AteBlocks.LIFT_ARRIVAL_SOUND_PLAYER.get()));
				stacks.add(new ItemStack(AteBlocks.OPAQUE_LIFT_DOOR_1.get()));
				stacks.add(new ItemStack(AteBlocks.GLASS_LIFT_DOOR_1.get()));
			});

	public static final CreativeModeTab TOOL_GROUP = CreativeModeTabs.registerCreativeModeTab("ate:tool_group",
			() -> new ItemStack(AteItems.MOD_LOGO.get()),
			stacks -> {
				stacks.add(new ItemStack(AteItems.LIFT_FLOOR_SETTER.get()));
				stacks.add(new ItemStack(AteItems.LIFT_BUTTON_AUTO_CONNECTOR.get()));
				stacks.add(new ItemStack(AteItems.LIFT_PARTS_LINK_MODIFIER.get()));
				stacks.add(new ItemStack(AteItems.ONBOARD_TOOL.get()));
			});

	public static void register() {
	}
}

