package cn.aike.ate.render;

import cn.aike.ate.Main;
import cn.aike.ate.block.GroupDispatchPanelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import mtr.client.ClientData;
import mtr.data.Lift;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * 电梯智能分配面板（群控派梯）渲染器 —— v27 全新实现。
 *
 * 连接线直接读实体自己同步的轨道列表（原版标准同步，客户端必有数据），
 * 不再依赖 MTR 外呼实体的任何客户端数据。按键 12 个常显。
 *
 * 坐标约定与 MTR RenderLiftButtons 完全一致：
 * applyBaseTransform 后局部 +z 指向面板朝向（玩家一侧），
 * 贴图四边形正面朝局部 -z，文字用 rotateZ(180) 翻转后方向正确。
 */
public class RenderGroupDispatchPanel implements BlockEntityRenderer<GroupDispatchPanelEntity> {

	/** 底图（用户自备） */
	private static final ResourceLocation BASE_TEXTURE = new ResourceLocation(Main.MOD_ID, "texture/block/zhinengfenpei.png");
	/** 按键贴图（用户自备）：1~9、首层、0、负号 */
	private static final ResourceLocation[] BUTTON_TEXTURES = {
			new ResourceLocation(Main.MOD_ID, "texture/button/1.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/2.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/3.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/4.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/5.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/6.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/7.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/8.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/9.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/first_floor.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/0.png"),
			new ResourceLocation(Main.MOD_ID, "texture/button/minutes.png"),
	};

	// ===== 按键布局（视觉坐标：u 0=玩家左手边，y 为方块内高度）=====
	private static final float[] COL_U = {0.22f, 0.50f, 0.78f};
	private static final float[] ROW_Y = {0.55f, 0.41f, 0.27f, 0.13f};
	private static final float BUTTON_WIDTH = 0.24f;
	private static final float BUTTON_HEIGHT = 0.12f;

	// ===== 显示屏 =====
	private static final float SCREEN_LEFT_U = 0.28f;
	private static final float SCREEN_RIGHT_U = 0.72f;
	private static final float SCREEN_Y = 0.80f;
	private static final float TEXT_SCALE = 0.008f;

	// ===== 深度（局部 z，越小越靠近玩家）=====
	private static final float Z_BASE = 0.4375f - 0.002f;
	private static final float Z_BUTTON = Z_BASE - 0.002f;
	private static final float Z_TEXT = Z_BUTTON - 0.002f;

	@Override
	public void render(GroupDispatchPanelEntity entity, float tickDelta, PoseStack matrices,
	                   MultiBufferSource vertexConsumers, int light, int overlay) {
		if (entity == null || entity.getLevel() == null) return;

		final Level world = entity.getLevel();
		final BlockState state = entity.getBlockState();
		if (!state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) return;
		final Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);

		// 手持面板连接器时画连接线（数据来自实体自己的同步列表）
		final boolean holdingLinker = net.minecraft.client.Minecraft.getInstance().player != null
				&& net.minecraft.client.Minecraft.getInstance().player.getMainHandItem()
						.getItem() instanceof cn.aike.ate.item.ItemDispatchPanelLinker;

		if (holdingLinker) {
			final BlockPos pos = entity.getBlockPos();
			matrices.pushPose();
			matrices.translate(0.5, 0, 0.5);
			for (final BlockPos trackPos : entity.getTrackPositions()) {
				RendererAbstractLiftButtons.renderLiftObjectColorfulLink(
						matrices, vertexConsumers, world, pos, trackPos, facing, true, 255, 255, 255);
			}
			matrices.popPose();
		}

		applyBaseTransform(matrices, facing);

		// 底图整面常显
		drawQuad(matrices, vertexConsumers, BASE_TEXTURE, -0.5f, 0f, 1f, 1f, Z_BASE, light, overlay);

		// 12 个按键常显
		for (int row = 0; row < 4; row++) {
			for (int col = 0; col < 3; col++) {
				final int index = row * 3 + col;
				final float u0 = COL_U[col] - BUTTON_WIDTH / 2;
				final float u1 = COL_U[col] + BUTTON_WIDTH / 2;
				final float y0 = ROW_Y[row] - BUTTON_HEIGHT / 2;
				final float y1 = ROW_Y[row] + BUTTON_HEIGHT / 2;
				// 视觉 u → 局部 x：minX = 0.5 - u1，maxX = 0.5 - u0
				drawQuad(matrices, vertexConsumers, BUTTON_TEXTURES[index],
						0.5f - u1, y0, u1 - u0, y1 - y0, Z_BUTTON, light, overlay);
			}
		}

		// 左屏：输入楼层；右屏：派梯编号（无内容时不画）
		drawScreenText(matrices, vertexConsumers, entity.getDisplayFloor(), SCREEN_LEFT_U, SCREEN_Y, light);
		drawScreenText(matrices, vertexConsumers, entity.getDisplayLift(), SCREEN_RIGHT_U, SCREEN_Y, light);

		// 临时诊断行：T=客户端同步到的轨道数 L=客户端电梯数 M=有该层轨的电梯数
		final int[] diag = new int[3];
		for (final BlockPos trackPos : entity.getTrackPositions()) {
			diag[0]++;
			for (final Lift lift : ClientData.LIFTS) {
				if (lift.hasFloor(trackPos)) {
					diag[2]++;
					break;
				}
			}
		}
		diag[1] = ClientData.LIFTS.size();
		drawScreenText(matrices, vertexConsumers, "T" + diag[0] + " L" + diag[1] + " M" + diag[2], 0.5f, 0.93f, light);

		matrices.popPose();
	}

	/** 统一变换：平移到方块中心后按朝向旋转，局部 +z 指向面板朝向（玩家一侧） */
	private static void applyBaseTransform(PoseStack matrices, Direction facing) {
		matrices.pushPose();
		matrices.translate(0.5, 0, 0.5);
		matrices.mulPose(Vector3f.YP.rotationDegrees(-facing.toYRot()));
	}

	/**
	 * 画一块贴图四边形（正面朝局部 -z，玩家看到正面，图像不镜像）。
	 * x 为局部 x 起点（方块中心为 0），y 为方块内高度，w/h 为宽高。
	 */
	private static void drawQuad(PoseStack matrices, MultiBufferSource vertexConsumers,
	                             ResourceLocation texture, float x, float y, float w, float h,
	                             float z, int light, int overlay) {
		final VertexConsumer vc = vertexConsumers.getBuffer(RenderType.entityCutout(texture));
		final var m = matrices.last().pose();
		final var n = matrices.last().normal();
		final float minX = x;
		final float maxX = x + w;
		final float minY = y;
		final float maxY = y + h;
		vc.vertex(m, minX, minY, z).color(255, 255, 255, 255).uv(1, 1).overlayCoords(overlay).uv2(light).normal(n, 0, 0, 1).endVertex();
		vc.vertex(m, minX, maxY, z).color(255, 255, 255, 255).uv(1, 0).overlayCoords(overlay).uv2(light).normal(n, 0, 0, 1).endVertex();
		vc.vertex(m, maxX, maxY, z).color(255, 255, 255, 255).uv(0, 0).overlayCoords(overlay).uv2(light).normal(n, 0, 0, 1).endVertex();
		vc.vertex(m, maxX, minY, z).color(255, 255, 255, 255).uv(0, 1).overlayCoords(overlay).uv2(light).normal(n, 0, 0, 1).endVertex();
	}

	/** 屏幕文字：MC 默认字体、白色、无底色，水平居中于 u，垂直居中于 y */
	private static void drawScreenText(PoseStack matrices, MultiBufferSource vertexConsumers,
	                                   String text, float u, float y, int light) {
		if (text == null || text.isEmpty()) return;
		final Font font = Minecraft.getInstance().font;
		final float textHeight = 9f * TEXT_SCALE;

		matrices.pushPose();
		matrices.translate(u - 0.5f, y + textHeight / 2, Z_TEXT);
		// rotateZ(180)：把字体 GUI 坐标（x 右 y 下）转成世界坐标，方向正确且不被背面剔除
		matrices.mulPose(Vector3f.ZP.rotationDegrees(180));
		matrices.scale(TEXT_SCALE, TEXT_SCALE, TEXT_SCALE);

		font.drawInBatch(text, -font.width(text) / 2f, 0, 0xFFFFFFFF, false,
				matrices.last().pose(), vertexConsumers, false, 0, light);
		matrices.popPose();
	}
}
