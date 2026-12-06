package cn.aike.ate;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class AteItemProperties {

	public static void register() {
		registerLinkingProperty(AteItems.LIFT_PARTS_LINK_MODIFIER.get());
	}

	private static void registerLinkingProperty(Item item) {
		ItemProperties.register(
				item,
				new ResourceLocation("ate", "linking"),
				(stack, level, entity, seed) -> stack.getOrCreateTag().contains("pos") ? 1.0F : 0.0F
		);
	}
}
