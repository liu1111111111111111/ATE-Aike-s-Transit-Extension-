package cn.aike.ate.render;

import cn.aike.ate.Main;
import cn.aike.ate.block.SmartDispatchPanelBlock;
import cn.aike.ate.block.SmartDispatchPanelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import mtr.block.BlockLiftPanelBase;
import mtr.client.ClientData;
import mtr.data.Lift;
import mtr.item.ItemLiftButtonsLinkModifier;
import mtr.mappings.Utilities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * 电梯智能分配面板渲染器。
 *
 * 底图（zhinengfenpei.png）整面画在面板薄板外表面上；
 * 连接电梯后叠画 3 列 4 行按键贴图和左右两块屏的文字
 * （MC 默认字体、白色、无底色）。未连接时只显示底图。
 *
 * 坐标约定与品牌外呼一致：applyBaseTransform 后局部 +z 指向方块外侧
 * （面板薄板一侧），玩家从局部 -z 一侧观看；贴图四边形正面朝局部 -z，
 * 顶点顺序保证图像不镜像；文字用 rotateZ(180) 翻转后方向正确。
 */
public class RendererSmartDispatchPanel implements BlockEntityRenderer<SmartDispatchPanelEntity> {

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
	/** 三列按键中心 u 坐标 */
	private static final float[] COL_U = {0.22f, 0.50f, 0.78f};
	/** 四行按键中心高度 */
	private static final float[] ROW_Y = {0.55f, 0.41f, 0.27f, 0.13f};
	/** 按键贴图尺寸 */
	private static final float BUTTON_WIDTH = 0.24f;
	private static final float BUTTON_HEIGHT = 0.12f;

	// ===== 显示屏 =====
	/** 左右两块屏的中心 u 坐标 */
	private static final float SCREEN_LEFT_U = 0.28f;
	private static final float SCREEN_RIGHT_U = 0.72f;
	/** 屏幕文字中心高度 */
	private static final float SCREEN_Y = 0.80f;
	/** 屏幕文字缩放（MC 默认字体行高 9 像素） */
	private static final float TEXT_SCALE = 0.008f;

	// ===== 深度（局部 z，越小越靠近玩家）=====
	/** 面板薄板厚 1/16，外表面在局部 z = 0.4375；底图叠在其外 0.002 */
	private static final float Z_BASE = 0.4375f - 0.002f;
	private static final float Z_BUTTON = Z_BASE - 0.002f;
	private static final float Z_TEXT = Z_BUTTON - 0.002f;

	@Override
	public void render(SmartDispatchPanelEntity entity, float tickDelta, PoseStack matrices,
	                   MultiBufferSource vertexConsumers, int light, int overlay) {
		if (entity == null || entity.getLevel() == null) return;

		final Level world = entity.getLevel();
		final BlockState state = entity.getBlockState();
		if (!state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) return;
		final Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);

		final Player player = Minecraft.getInstance().player;
		if (player == null) return;

		// 手持连接工具时画连接线
		final boolean holdingLinker = Utilities.isHolding(player, item ->
				item instanceof ItemLiftButtonsLinkModifier
						|| item instanceof cn.aike.ate.item.ItemLiftPartsLinkModifier
						|| net.minecraft.world.level.block.Block.byItem(item) instanceof SmartDispatchPanelBlock
						|| net.minecraft.world.level.block.Block.byItem(item) instanceof BlockLiftPanelBase);

		if (holdingLinker) {
			final BlockPos pos = entity.getBlockPos();
			matrices.pushPose();
			matrices.translate(0.5, 0, 0.5);
			entity.forEachTrackPosition(world, (trackPos, trackFloor) -> {
				RendererAbstractLiftButtons.renderLiftObjectColorfulLink(matrices, vertexConsumers, world, pos, trackPos, facing, true, 255, 255, 255);
			});
			matrices.popPose();
		}

		applyBaseTransform(matrices, facing);

		// 底图整面常显
		drawQuad(matrices, vertexConsumers, BASE_TEXTURE, -0.5f, 0f, 1f, 1f, Z_BASE, light, overlay);

		// 12 个按键常显：未连接也能看见、能按，按键后服务端会提示连接状态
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

		// 临时诊断行：T=客户端轨道数 L=客户端电梯数 M=有该层轨的电梯数
		final int[] diag = new int[3];
		entity.forEachTrackPosition(world, (trackPos, trackFloor) -> {
			diag[0]++;
			for (final Lift lift : ClientData.LIFTS) {
				if (lift.hasFloor(trackPos)) {
					diag[2]++;
					break;
				}
			}
		});
		diag[1] = ClientData.LIFTS.size();
		drawScreenText(matrices, vertexConsumers, "T" + diag[0] + " L" + diag[1] + " M" + diag[2], 0.5f, 0.93f, light);

		matrices.popPose();
	}

	/** 统一变换：平移到方块中心后按朝向旋转，局部 +z 指向面板薄板一侧 */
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
