package cn.aike.ate.render;

import cn.aike.ate.block.LiftArrivalSoundPlayerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;

public class RenderLiftArrivalSoundPlayer implements BlockEntityRenderer<LiftArrivalSoundPlayerEntity> {

	@Override
	public void render(LiftArrivalSoundPlayerEntity entity, float tickDelta, PoseStack matrices,
	                   MultiBufferSource vertexConsumers, int light, int overlay) {
		// 音效播放器目前只靠方块模型显示，不需要额外渲染
	}
}
