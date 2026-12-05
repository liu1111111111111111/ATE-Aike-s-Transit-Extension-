package cn.aike.ate.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mtr.client.IDrawing;
import mtr.mappings.Utilities;
import mtr.render.MoreRenderLayers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.font.FontRenderContext;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class AteTextRenderer {

	private static Font font;
	private static final Map<String, CachedText> TEXTURE_CACHE = new HashMap<>();
	private static final int CANVAS_WIDTH = 512;
	private static final int CANVAS_HEIGHT = 128;

	public static void drawText(PoseStack matrices, MultiBufferSource vertexConsumers, String text, float x, float y, float width, float height, int color, int light) {
		if (text == null || text.isEmpty()) {
			return;
		}
		final CachedText cachedText = getTexture(text);
		if (cachedText == null) {
			return;
		}

		// 保持文字比例，居中放进给定区域
		final float scale = Math.min(width / cachedText.width, height / cachedText.height);
		final float drawWidth = cachedText.width * scale;
		final float drawHeight = cachedText.height * scale;
		final float drawX = x + (width - drawWidth) / 2;
		final float drawY = y + (height - drawHeight) / 2;

		final VertexConsumer vertexConsumer = vertexConsumers.getBuffer(MoreRenderLayers.getLight(cachedText.resourceLocation, true));
		IDrawing.drawTexture(matrices, vertexConsumer, drawX, drawY, drawWidth, drawHeight, cachedText.u1, cachedText.v1, cachedText.u2, cachedText.v2, Direction.UP, color, light);
	}

	private static CachedText getTexture(String text) {
		final CachedText cached = TEXTURE_CACHE.get(text);
		if (cached != null) {
			return cached;
		}

		try {
			final FontRenderContext context = new FontRenderContext(new AffineTransform(), true, true);

			// 从 100 号字开始，太大就自动缩小，直到能放进画布
			Font sizedFont = getFont().deriveFont(Font.PLAIN, 100F);
			while (sizedFont.getStringBounds(text, context).getWidth() > CANVAS_WIDTH * 0.9F && sizedFont.getSize() > 8) {
				sizedFont = getFont().deriveFont(Font.PLAIN, sizedFont.getSize() - 4F);
			}

			final BufferedImage image = new BufferedImage(CANVAS_WIDTH, CANVAS_HEIGHT, BufferedImage.TYPE_INT_ARGB);
			final Graphics2D graphics = image.createGraphics();
			graphics.setColor(Color.WHITE);
			graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			graphics.setFont(sizedFont);
			final FontMetrics metrics = graphics.getFontMetrics();
			final int textWidth = (int) Math.ceil(sizedFont.getStringBounds(text, context).getWidth());
			final int drawX = (CANVAS_WIDTH - textWidth) / 2;
			final int baseline = (CANVAS_HEIGHT + metrics.getAscent() - metrics.getDescent()) / 2;
			graphics.drawString(text, drawX, baseline);
			graphics.dispose();

			final int textTop = baseline - metrics.getAscent();
			final int textBottom = baseline + metrics.getDescent();

			final NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, CANVAS_WIDTH, CANVAS_HEIGHT, false);
			for (int pixelY = 0; pixelY < CANVAS_HEIGHT; pixelY++) {
				for (int pixelX = 0; pixelX < CANVAS_WIDTH; pixelX++) {
					final int argb = image.getRGB(pixelX, pixelY);
					final int a = (argb >> 24) & 0xFF;
					final int r = (argb >> 16) & 0xFF;
					final int g = (argb >> 8) & 0xFF;
					final int b = argb & 0xFF;
					nativeImage.setPixelRGBA(pixelX, pixelY, (a << 24) + (b << 16) + (g << 8) + r);
				}
			}

			final ResourceLocation resourceLocation = new ResourceLocation("ate", "dynamic_text_" + TEXTURE_CACHE.size());
			Minecraft.getInstance().getTextureManager().register(resourceLocation, new DynamicTexture(nativeImage));

			final CachedText cachedText = new CachedText(resourceLocation, textWidth, textBottom - textTop,
					(float) drawX / CANVAS_WIDTH, (float) textTop / CANVAS_HEIGHT,
					(float) (drawX + textWidth) / CANVAS_WIDTH, (float) textBottom / CANVAS_HEIGHT);
			TEXTURE_CACHE.put(text, cachedText);
			return cachedText;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	private static Font getFont() {
		if (font == null) {
			try {
				font = Font.createFont(Font.TRUETYPE_FONT, Utilities.getInputStream(Minecraft.getInstance().getResourceManager().getResource(new ResourceLocation("ate", "font/fujitec_font.ttf"))));
			} catch (Exception e) {
				e.printStackTrace();
			}
			if (font == null) {
				font = new Font(Font.SANS_SERIF, Font.PLAIN, 100);
			}
		}
		return font;
	}

	private static class CachedText {

		private final ResourceLocation resourceLocation;
		private final float width;
		private final float height;
		private final float u1;
		private final float v1;
		private final float u2;
		private final float v2;

		private CachedText(ResourceLocation resourceLocation, float width, float height, float u1, float v1, float u2, float v2) {
			this.resourceLocation = resourceLocation;
			this.width = width;
			this.height = height;
			this.u1 = u1;
			this.v1 = v1;
			this.u2 = u2;
			this.v2 = v2;
		}
	}
}
