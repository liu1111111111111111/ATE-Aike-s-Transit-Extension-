package cn.aike.ate;

import mtr.CreativeModeTabs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class AteItemGroups {

	public static final CreativeModeTabs.Wrapper BLOCK_GROUP = new CreativeModeTabs.Wrapper(
			new ResourceLocation(Main.MOD_ID, "block_group"),
			() -> new ItemStack(AteItems.MOD_LOGO.get()));

	public static final CreativeModeTabs.Wrapper TOOL_GROUP = new CreativeModeTabs.Wrapper(
			new ResourceLocation(Main.MOD_ID, "tool_group"),
			() -> new ItemStack(AteItems.MOD_LOGO.get()));

	public static void register() {
	}
}
