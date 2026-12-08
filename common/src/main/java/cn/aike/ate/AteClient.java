package cn.aike.ate;

import cn.aike.ate.block.LiftArrivalSoundPlayerEntity;
import cn.aike.ate.render.RenderGlassLiftDoor;
import cn.aike.ate.render.RenderGroupDispatchPanel;
import cn.aike.ate.render.RenderLiftArrivalSoundPlayer;
import cn.aike.ate.render.RenderOpaqueLiftDoor;
import cn.aike.ate.render.RendererCustomFont;
import cn.aike.ate.render.RendererFujitecMic400;
import cn.aike.ate.render.RendererHitachiVib681;
import cn.aike.ate.render.RendererLiftArrivalLight;
import cn.aike.ate.render.RendererSchindlerLinea;
import cn.aike.ate.render.RendererSmartDispatchPanel;
import cn.aike.ate.screen.LiftArrivalSoundPlayerScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.entity.BlockEntity;

public class AteClient implements ClientModInitializer {

	private static BlockPos pendingASPScreenPos;

	public static void scheduleASPScreenOpen(BlockPos pos) {
		pendingASPScreenPos = pos;
	}

	@Override
	public void onInitializeClient() {
		// 透明渲染层
		BlockRenderLayerMap.INSTANCE.putBlock(AteBlocks.LIFT_ARRIVAL_LIGHT.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(AteBlocks.LIFT_ARRIVAL_SOUND_PLAYER.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(AteBlocks.HITACHI_VIB681_SINGLE.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(AteBlocks.SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(AteBlocks.FUJITEC_MIC400_1.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(AteBlocks.OPAQUE_LIFT_DOOR_1.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(AteBlocks.GLASS_LIFT_DOOR_1.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(AteBlocks.SMART_DISPATCH_PANEL.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(AteBlocks.GROUP_DISPATCH_PANEL.get(), RenderType.cutout());

		// 方块实体渲染器
		BlockEntityRendererRegistry.register(
				AteBlockEntityTypes.LIFT_ARRIVAL_SOUND_PLAYER_ENTITY.get(),
				context -> new RenderLiftArrivalSoundPlayer()
		);
		BlockEntityRendererRegistry.register(
				AteBlockEntityTypes.LIFT_ARRIVAL_LIGHT_BLOCK_ENTITY.get(),
				context -> new RendererLiftArrivalLight()
		);
		BlockEntityRendererRegistry.register(
				AteBlockEntityTypes.FUJITEC_MIC400_1_ENTITY.get(),
				context -> new RendererFujitecMic400()
		);
		BlockEntityRendererRegistry.register(
				AteBlockEntityTypes.HITACHI_VIB681_SINGLE_ENTITY.get(),
				context -> new RendererHitachiVib681()
		);
		BlockEntityRendererRegistry.register(
				AteBlockEntityTypes.SCHINDLER_LINEA_PANEL_1_BLACK_SINGLE_ENTITY.get(),
				context -> new RendererSchindlerLinea()
		);
		BlockEntityRendererRegistry.register(
				AteBlockEntityTypes.SMART_DISPATCH_PANEL_ENTITY.get(),
				context -> new RendererSmartDispatchPanel()
		);
		BlockEntityRendererRegistry.register(
				AteBlockEntityTypes.GROUP_DISPATCH_PANEL_ENTITY.get(),
				context -> new RenderGroupDispatchPanel()
		);
		BlockEntityRendererRegistry.register(
				AteBlockEntityTypes.OPAQUE_LIFT_DOOR_TILE_ENTITY.get(),
				context -> new RenderOpaqueLiftDoor(context)
		);
		BlockEntityRendererRegistry.register(
				AteBlockEntityTypes.GLASS_LIFT_DOOR_TILE_ENTITY.get(),
				context -> new RenderGlassLiftDoor(context)
		);

		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES)
				.registerReloadListener(new SimpleSynchronousResourceReloadListener() {
					@Override
					public void onResourceManagerReload(ResourceManager resourceManager) {
						RendererCustomFont.cleanupAll();
					}

					@Override
					public ResourceLocation getFabricId() {
						return new ResourceLocation(Main.MOD_ID, "font_reloader");
					}
				});

		AteItemProperties.register();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player != null && client.screen == null) {
				if (pendingASPScreenPos != null) {
					if (client.level != null) {
						BlockEntity entity = client.level.getBlockEntity(pendingASPScreenPos);
						if (entity instanceof LiftArrivalSoundPlayerEntity) {
							client.setScreen(new LiftArrivalSoundPlayerScreen(pendingASPScreenPos));
						}
					}
					pendingASPScreenPos = null;
				}
			}
		});
	}
}
