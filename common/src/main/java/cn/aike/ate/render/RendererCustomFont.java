package cn.aike.ate.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import cn.aike.ate.Main;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 自定义字体渲染：字体图集（PNG）和字符度量（JSON）预生成在
 * assets/ate/font/（图集）与 assets/ate/fontdata/（度量）下，
 * 由源 TTF 离线渲染而来，运行时不再依赖 AWT，手机上也能正常显示。
 */
public class RendererCustomFont {
    private static final Map<String, RendererCustomFont> INSTANCES = new HashMap<>();

    private final String fontName;
    private ResourceLocation fontAtlas;
    private final Map<Character, CharInfo> charMap = new HashMap<>();
    private boolean initialized = false;

    public RendererCustomFont(String fontName) {
        this.fontName = fontName;
    }

    public static RendererCustomFont getInstance(String fontName) {
        return INSTANCES.computeIfAbsent(fontName, RendererCustomFont::new);
    }

    public void initialize() {
        if (initialized) return;

        try {
            final ResourceLocation pngLoc = new ResourceLocation(Main.MOD_ID, "font/" + fontName + ".png");
            final ResourceLocation jsonLoc = new ResourceLocation(Main.MOD_ID, "fontdata/" + fontName + ".json");

            final Resource atlasResource = Minecraft.getInstance().getResourceManager().getResource(pngLoc);
            NativeImage atlasImage;
            try (InputStream is = atlasResource.getInputStream()) {
                atlasImage = NativeImage.read(is);
            }
            fontAtlas = Minecraft.getInstance().getTextureManager()
                    .register("ate_font_atlas_" + fontName, new DynamicTexture(atlasImage));

            String json;
            try (InputStream is = Minecraft.getInstance().getResourceManager().getResource(jsonLoc).getInputStream()) {
                byte[] bytes = is.readAllBytes();
                json = new String(bytes, StandardCharsets.UTF_8);
            }

            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("chars").entrySet()) {
                String key = entry.getKey();
                if (key.length() != 1) continue;
                var arr = entry.getValue().getAsJsonArray();
                charMap.put(key.charAt(0), new CharInfo(
                        arr.get(0).getAsFloat(), arr.get(1).getAsFloat(),
                        arr.get(2).getAsFloat(), arr.get(3).getAsFloat(),
                        arr.get(4).getAsInt(), arr.get(5).getAsInt()));
            }

            initialized = true;
            Main.LOGGER.debug("Font atlas for '{}' initialized with {} characters", fontName, charMap.size());
        } catch (Exception e) {
            Main.LOGGER.error("Failed to initialize font atlas for '{}': {}", fontName, e.getMessage());
        }
    }

    // 保持向后兼容的重载方法
    public static void renderText(
            PoseStack poseStack,
            MultiBufferSource buffer,
            String text,
            int color,
            float x, float y, float z,
            float scale,
            int light,
            boolean centered,
            String fontName
    ) {
        renderText(poseStack, buffer, text, color, x, y, z, scale, light, centered, fontName, 0.0f, 1.0f);
    }

    public static void renderText(
            PoseStack poseStack,
            MultiBufferSource buffer,
            String text,
            int color,
            float x, float y, float z,
            float scale,
            int light,
            boolean centered,
            String fontName,
            float characterSpacing,
            float letterSpacingFactor
    ) {
        if (text == null || text.isEmpty()) return;

        RendererCustomFont renderer = getInstance(fontName);
        if (!renderer.initialized) {
            renderer.initialize();
        }

        if (renderer.fontAtlas == null) {
            Main.LOGGER.error("Font atlas not initialized for '{}'", fontName);
            return;
        }

        int alpha = (color >>> 24) & 0xFF;
        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        if (alpha == 0) alpha = 255;

        // 空格按数字"0"的宽度占位（字体图集里空格字形只有 1px 宽），
        // 这样 " 1" 与 "01" 布局一致，单位数补位时前一位是完整空位
        CharInfo zeroInfo = renderer.charMap.get('0');
        float spaceRefWidth = zeroInfo != null ? zeroInfo.width : 5f;

        // 计算文本总宽度（考虑字符间距）
        float totalWidth = 0;
        float spacingFactor = 0.8f;

        // 如果启用了自定义间距，使用letterSpacingFactor
        if (letterSpacingFactor != 1.0f) {
            spacingFactor *= letterSpacingFactor;
        }

        // 计算总宽度时考虑字符间距
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            CharInfo info = renderer.charMap.get(c);
            if (info == null) continue;
            float advWidth = (c == ' ') ? spaceRefWidth : info.width;
            totalWidth += advWidth * scale * spacingFactor;

            // 除了最后一个字符，添加字符间距
            if (i < text.length() - 1) {
                totalWidth += characterSpacing * scale;
            }
        }

        // 调整起始位置
        float currentX = centered ? x - totalWidth / 2 : x;

        // 设置渲染状态
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, renderer.fontAtlas);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();

        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.text(renderer.fontAtlas));

        // 渲染每个字符（应用字符间距）
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            CharInfo info = renderer.charMap.get(c);
            if (info == null) {
                // 跳过不支持的字符，并添加默认间距
                currentX += 5 * scale * spacingFactor;
                // 如果不是最后一个字符，添加字符间距
                if (i < text.length() - 1) {
                    currentX += characterSpacing * scale;
                }
                continue;
            }

            float charWidth = info.width * scale;
            float charHeight = info.height * scale;

            // 渲染字符四边形（正面朝局部 -z，配合外侧 rotateZ(180) 后朝向玩家且方向正确）
            vertexConsumer.vertex(matrix, currentX, y + charHeight, z)
                    .color(red, green, blue, alpha)
                    .uv(info.u1, info.v2)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light)
                    .endVertex();

            vertexConsumer.vertex(matrix, currentX + charWidth, y + charHeight, z)
                    .color(red, green, blue, alpha)
                    .uv(info.u2, info.v2)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light)
                    .endVertex();

            vertexConsumer.vertex(matrix, currentX + charWidth, y, z)
                    .color(red, green, blue, alpha)
                    .uv(info.u2, info.v1)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light)
                    .endVertex();

            vertexConsumer.vertex(matrix, currentX, y, z)
                    .color(red, green, blue, alpha)
                    .uv(info.u1, info.v1)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light)
                    .endVertex();

            // 移动到下一个字符位置（空格按数字宽度占位）
            currentX += (c == ' ' ? spaceRefWidth : info.width) * scale * spacingFactor;

            // 如果不是最后一个字符，添加字符间距
            if (i < text.length() - 1) {
                currentX += characterSpacing * scale;
            }
        }
    }

    private static class CharInfo {
        final float u1, v1, u2, v2;
        final int width, height;

        CharInfo(float u1, float v1, float u2, float v2, int width, int height) {
            this.u1 = u1;
            this.v1 = v1;
            this.u2 = u2;
            this.v2 = v2;
            this.width = width;
            this.height = height;
        }
    }

    public void cleanup() {
        if (fontAtlas != null) {
            Minecraft.getInstance().getTextureManager().release(fontAtlas);
            fontAtlas = null;
        }
        charMap.clear();
        initialized = false;
    }

    public static void cleanupAll() {
        for (RendererCustomFont renderer : INSTANCES.values()) {
            renderer.cleanup();
        }
        INSTANCES.clear();
    }
}
