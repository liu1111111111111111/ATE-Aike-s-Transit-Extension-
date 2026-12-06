package cn.aike.ate.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import cn.aike.ate.Main;
import cn.aike.ate.block.AbstractLiftButtonsBlock;
import cn.aike.ate.block.AbstractLiftButtonsBlockEntity;
import cn.aike.ate.item.ItemLiftPartsLinkModifier;
import mtr.block.BlockLiftPanelBase;
import mtr.block.IBlock;
import mtr.client.ClientData;
import mtr.client.IDrawing;
import mtr.data.Lift;
import mtr.item.ItemLiftButtonsLinkModifier;
import mtr.mappings.Utilities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 品牌外呼渲染器基类（仿 YUM/YTE 的面板渲染方式）。
 *
 * 渲染平面贴在方块模型面板的外表面上（面板模型都从 z=0 边界面开始），
 * 楼层号（自定义字体）、方向箭头（贴图）、按钮（贴图）全部画在面板实际范围内。
 * 各品牌渲染器按自己的模型尺寸设置显示区坐标。
 */
public abstract class RendererAbstractLiftButtons<T extends BlockEntity> implements BlockEntityRenderer<T> {

    protected ResourceLocation buttonNormalTexture = new ResourceLocation(Main.MOD_ID, "textures/button/hitachi_vib681_normal.png");
    protected ResourceLocation buttonPressedTexture = new ResourceLocation(Main.MOD_ID, "textures/button/hitachi_vib681_pressed.png");
    protected ResourceLocation arrowTexture = new ResourceLocation(Main.MOD_ID, "textures/arrow/hitachi_arrow.png");

    protected int floorNumberColor = 0xFFFFFFFF;
    protected int arrowColor = 0xFFFFFFFF;
    protected int buttonTintColor = 0xFFFFFF;

    protected String fontName = "default";
    protected String defaultFloorText = "??";

    protected float characterSpacing = 0.0f;
    protected float letterSpacingFactor = 1.0f;
    protected boolean enableCustomSpacing = false;

    // ===== 显示区坐标（方块坐标 0~1，y 从地面往上，x 以 0.5 为面板中线）=====
    // 楼层号显示中心高度
    protected float floorNumberY = 0.62f;
    // 箭头中心高度（在楼层号下方）
    protected float arrowY = 0.42f;
    // 按钮中心高度（在面板下部）
    protected float buttonY = 0.22f;
    protected float buttonSize = 0.05f;
    // 上下两个按钮的中心间距（单按钮时居中画在 buttonY）
    protected float buttonGap = 0.06f;
    protected float arrowWidth = 0.08f;
    protected float arrowHeight = 0.08f;
    // 渲染平面相对面板表面的外推距离，避免被面板模型遮挡
    protected float depthOffset = 0.002f;
    // 面板显示面距朝向侧方块边界面的深度（方块单位）：
    // 面板模型从边界面向方块内凸出，显示面（完整贴图那面）在 depth 处，
    // 渲染内容画在显示面外侧一点点，才能"稳稳贴合外呼表面、没有缝隙"。
    protected float panelFaceDepth = 0f;

    // 楼层号缩放（按字符数递减）
    protected float floorScaleTwoChars = 0.0011f;
    protected float floorScaleThreeChars = 0.001f;
    protected float floorScaleExtraReduction = 0.0001f;
    protected float floorScaleMin = 0.0003f;
    protected float arrowScale = 0.0008f;

    protected ArrowRenderMode arrowRenderMode = ArrowRenderMode.TEXTURE;
    protected String arrowUpText = "<";
    protected String arrowDownText = ">";

    // 双梯并排显示：两列楼层号相对面板中线的偏移
    protected float dualDisplayOffset = 0.04f;
    protected float dualFloorScaleTwoChars = 0.0008f;
    protected float dualFloorScaleThreeChars = 0.0007f;
    protected float dualFloorScaleExtraReduction = 0.00008f;
    protected float dualFloorScaleMin = 0.0002f;
    protected float dualArrowScale = 0.0006f;
    protected float dualArrowWidth = 0.055f;
    protected float dualArrowHeight = 0.055f;

    public enum ArrowRenderMode { TEXTURE, FONT }

    protected static class LiftDisplayEntry {
        public final double x;
        public final double z;
        public final String floorNumber;
        public final Lift.LiftDirection direction;

        public LiftDisplayEntry(double x, double z, String floorNumber, Lift.LiftDirection direction) {
            this.x = x;
            this.z = z;
            this.floorNumber = floorNumber;
            this.direction = direction;
        }
    }

    public RendererAbstractLiftButtons() {}

    @NotNull
    protected abstract String getFacingPropertyName();

    protected Direction getFacingFromState(BlockState state) {
        try {
            return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        } catch (Exception e) {
            return Direction.NORTH;
        }
    }

    /**
     * 把渲染坐标系统一到面板正面（与 MTR RenderLiftButtons 相同的变换）：
     * 平移到方块中心后按 -facing.toYRot() 旋转，使局部 +z 指向面板朝向（玩家一侧）、
     * 局部 +x 指向玩家视角的右侧。面板模型的显示面贴在方块边界面（局部 z=0.5），
     * 渲染内容画在 z = 0.5 + depthOffset，浮在面板贴图之上、不被模型挡住。
     * 四个朝向共用同一套坐标，文字和箭头方向在任意朝向下都正确。
     */
    protected void applyBaseTransform(PoseStack matrices, Direction facing) {
        matrices.pushPose();
        matrices.translate(0.5, 0, 0.5);
        matrices.mulPose(Vector3f.YP.rotationDegrees(-facing.toYRot()));
    }

    /**
     * 楼层号统一显示为两位数：纯数字单位数用空格补位（如 "1"→" 1"，
     * 空格在渲染时占一个完整数字位，数字靠右显示），
     * 非纯数字（B1、G、?? 等）保持原样。
     */
    protected String processFloorNumber(String floorNumber) {
        if (floorNumber != null && floorNumber.length() == 1 && floorNumber.charAt(0) >= '0' && floorNumber.charAt(0) <= '9') {
            return " " + floorNumber;
        }
        return floorNumber;
    }

    @Override
    public void render(T entity, float tickDelta, PoseStack matrices,
                       MultiBufferSource vertexConsumers, int light, int overlay) {
        if (entity == null || entity.getLevel() == null) return;

        final Level world = entity.getLevel();
        final BlockState state = entity.getBlockState();
        final Direction facing = getFacingFromState(state);
        if (facing == null) return;

        final Player player = Minecraft.getInstance().player;
        if (player == null) return;

        final BlockPos pos = entity.getBlockPos();

        // 玩家手持连接工具时画连接线
        final boolean holdingLinker = Utilities.isHolding(player, item ->
                        item instanceof ItemLiftPartsLinkModifier
                        || item instanceof ItemLiftButtonsLinkModifier
                        || Block.byItem(item) instanceof AbstractLiftButtonsBlock
                        || Block.byItem(item) instanceof BlockLiftPanelBase);

        final List<LiftDisplayEntry> entries = new ArrayList<>();
        final boolean[] hasBtnOverall = {false, false};
        final boolean[] pressedOverall = {false, false};
        final boolean[] topOverall = {true};
        final boolean[] bottomOverall = {true};
        final String[] primaryFloor = {defaultFloorText};
        final Lift.LiftDirection[] primaryDir = {Lift.LiftDirection.NONE};

        if (entity instanceof AbstractLiftButtonsBlockEntity liftEntity) {
            if (holdingLinker) {
                matrices.pushPose();
                matrices.translate(0.5, 0, 0.5);
                liftEntity.forEachTrackPosition(world, (trackPos, trackFloor) -> {
                    renderLiftObjectColorfulLink(matrices, vertexConsumers,
                            world, pos, trackPos, facing, true, linkR(), linkG(), linkB());
                });
                matrices.popPose();
            }

            liftEntity.forEachTrackPosition(world, (trackPos, trackFloor) -> {
                for (final Lift lift : ClientData.LIFTS) {
                    if (lift.hasFloor(trackPos)) {
                        final BlockPos currentFloor = lift.getCurrentFloorBlockPos();
                        final BlockEntity be = world.getBlockEntity(currentFloor);
                        String floorNumber = defaultFloorText;
                        if (be instanceof mtr.block.BlockLiftTrackFloor.TileEntityLiftTrackFloor tile) {
                            floorNumber = tile.getFloorNumber();
                        }

                        final Lift.LiftDirection dir = lift.getLiftDirection();
                        entries.add(new LiftDisplayEntry(
                                lift.getPositionX(), lift.getPositionZ(),
                                floorNumber, dir));

                        boolean[] hasBtn = new boolean[2];
                        lift.hasUpDownButtonForFloor(trackPos.getY(), hasBtn);
                        if (hasBtn[0]) hasBtnOverall[0] = true;
                        if (hasBtn[1]) hasBtnOverall[1] = true;

                        if (lift.liftInstructions.containsInstruction(trackPos.getY(), true))
                            pressedOverall[0] = true;
                        if (lift.liftInstructions.containsInstruction(trackPos.getY(), false))
                            pressedOverall[1] = true;

                        if (hasBtn[0]) topOverall[0] = false;
                        if (hasBtn[1]) bottomOverall[0] = false;

                        if (primaryDir[0] == Lift.LiftDirection.NONE) {
                            primaryDir[0] = dir;
                            primaryFloor[0] = floorNumber;
                        }
                        break;
                    }
                }
            });
        }

        entries.sort(Comparator.comparingDouble(entry ->
                facing.getStepX() * (entry.z - pos.getZ())
                        - facing.getStepZ() * (entry.x - pos.getX())));

        applyBaseTransform(matrices, facing);

        if (entries.size() >= 2) {
            final boolean swap = facing.getAxis() == Direction.Axis.Z;
            final LiftDisplayEntry leftEntry = swap ? entries.get(1) : entries.get(0);
            final LiftDisplayEntry rightEntry = swap ? entries.get(0) : entries.get(1);
            renderDualLiftDisplays(matrices, vertexConsumers, light, overlay,
                    leftEntry, rightEntry, facing);
            renderButtons(matrices, vertexConsumers, light, overlay, facing,
                    hasBtnOverall[0], hasBtnOverall[1],
                    pressedOverall[0], pressedOverall[1],
                    topOverall[0], bottomOverall[0]);
        } else if (entries.size() == 1) {
            final LiftDisplayEntry entry = entries.get(0);
            renderAllElements(matrices, vertexConsumers, light, overlay,
                    processFloorNumber(entry.floorNumber), entry.direction,
                    pressedOverall[0], pressedOverall[1],
                    facing, topOverall[0], bottomOverall[0]);
        } else {
            renderAllElements(matrices, vertexConsumers, light, overlay,
                    defaultFloorText, Lift.LiftDirection.NONE,
                    false, false, facing, true, true);
        }

        matrices.popPose();
    }

    protected int linkR() { return 255; }
    protected int linkG() { return 255; }
    protected int linkB() { return 255; }

    protected void renderAllElements(PoseStack matrices, MultiBufferSource vertexConsumers,
                                     int light, int overlay, String floorNumber,
                                     Lift.LiftDirection liftDirection,
                                     boolean upPressed, boolean downPressed,
                                     Direction facing, boolean isTopFloor, boolean isBottomFloor) {
        renderFloorNumberAt(matrices, vertexConsumers, floorNumber, light,
                0.5f, floorNumberY,
                calculateFloorScale(floorNumber, false));

        if (liftDirection != Lift.LiftDirection.NONE) {
            renderDirectionArrowAt(matrices, vertexConsumers, liftDirection, light, overlay,
                    0.5f, arrowY, false);
        }

        // 按钮布局（对照实梯面板照片）：中间层上行+下行两个按钮，
        // 首层/顶层只有单个按钮，居中画在 buttonY
        if (!isTopFloor && !isBottomFloor) {
            renderButtonAt(matrices, vertexConsumers,
                    buttonY + buttonGap / 2 - buttonSize / 2, buttonY + buttonGap / 2 + buttonSize / 2,
                    upPressed, false, light, overlay, facing);
            renderButtonAt(matrices, vertexConsumers,
                    buttonY - buttonGap / 2 - buttonSize / 2, buttonY - buttonGap / 2 + buttonSize / 2,
                    downPressed, true, light, overlay, facing);
        } else if (!isTopFloor) {
            renderButtonAt(matrices, vertexConsumers,
                    buttonY - buttonSize / 2, buttonY + buttonSize / 2,
                    upPressed, false, light, overlay, facing);
        } else if (!isBottomFloor) {
            renderButtonAt(matrices, vertexConsumers,
                    buttonY - buttonSize / 2, buttonY + buttonSize / 2,
                    downPressed, true, light, overlay, facing);
        }
    }

    protected void renderDualLiftDisplays(PoseStack matrices, MultiBufferSource vertexConsumers,
                                          int light, int overlay,
                                          LiftDisplayEntry left, LiftDisplayEntry right,
                                          Direction facing) {
        float leftX = 0.5f - dualDisplayOffset;
        renderFloorNumberAt(matrices, vertexConsumers,
                processFloorNumber(left.floorNumber), light,
                leftX, floorNumberY,
                calculateFloorScale(left.floorNumber, true));
        if (left.direction != Lift.LiftDirection.NONE) {
            renderDirectionArrowAt(matrices, vertexConsumers, left.direction, light, overlay,
                    leftX, arrowY, true);
        }

        float rightX = 0.5f + dualDisplayOffset;
        renderFloorNumberAt(matrices, vertexConsumers,
                processFloorNumber(right.floorNumber), light,
                rightX, floorNumberY,
                calculateFloorScale(right.floorNumber, true));
        if (right.direction != Lift.LiftDirection.NONE) {
            renderDirectionArrowAt(matrices, vertexConsumers, right.direction, light, overlay,
                    rightX, arrowY, true);
        }
    }

    protected void renderButtons(PoseStack matrices, MultiBufferSource vertexConsumers,
                                 int light, int overlay, Direction facing,
                                 boolean hasUp, boolean hasDown,
                                 boolean upPressed, boolean downPressed,
                                 boolean isTopFloor, boolean isBottomFloor) {
        final boolean showUp = !isTopFloor && hasUp;
        final boolean showDown = !isBottomFloor && hasDown;
        // 只剩一个按钮时居中，两个按钮时按 buttonGap 上下分开
        final float upY = showUp && showDown ? buttonY + buttonGap / 2 : buttonY;
        final float downY = showUp && showDown ? buttonY - buttonGap / 2 : buttonY;
        if (showUp) {
            renderButtonAt(matrices, vertexConsumers,
                    upY - buttonSize / 2, upY + buttonSize / 2,
                    upPressed, false, light, overlay, facing);
        }
        if (showDown) {
            renderButtonAt(matrices, vertexConsumers,
                    downY - buttonSize / 2, downY + buttonSize / 2,
                    downPressed, true, light, overlay, facing);
        }
    }

    protected void renderFloorNumberAt(PoseStack matrices, MultiBufferSource vertexConsumers,
                                       String floor, int light, float x, float y, float scale) {
        if (floor == null || floor.isEmpty()) floor = defaultFloorText;
        matrices.pushPose();
        matrices.translate(x - 0.5f, y, 0.5f - panelFaceDepth - depthOffset);
        // 与 MTR RenderLiftPanel 一致：rotateZ(180) 做"面内 180° 翻转"，
        // 把字体 GUI 坐标（y 向下）转成世界坐标（y 向上），方向正确且不会被背面剔除
        matrices.mulPose(Vector3f.ZP.rotationDegrees(180));
        matrices.scale(scale, scale, scale);

        float spacing = shouldEnableCustomSpacing() ? getCharacterSpacing() : 0.0f;
        float spacingFactor = shouldEnableCustomSpacing() ? getLetterSpacingFactor() : 1.0f;

        RendererCustomFont.renderText(matrices, vertexConsumers, floor, floorNumberColor,
                0, 0, 0, 1.0f, light, true, fontName, spacing, spacingFactor);
        matrices.popPose();
    }

    protected boolean shouldEnableCustomSpacing() { return enableCustomSpacing; }
    protected float getCharacterSpacing() { return characterSpacing; }
    protected float getLetterSpacingFactor() { return letterSpacingFactor; }

    protected float calculateFloorScale(String floor, boolean dual) {
        int length = floor.length();
        float scaleTwo, scaleThree, scaleExtra, scaleMin;
        if (dual) {
            scaleTwo = dualFloorScaleTwoChars;
            scaleThree = dualFloorScaleThreeChars;
            scaleExtra = dualFloorScaleExtraReduction;
            scaleMin = dualFloorScaleMin;
        } else {
            scaleTwo = floorScaleTwoChars;
            scaleThree = floorScaleThreeChars;
            scaleExtra = floorScaleExtraReduction;
            scaleMin = floorScaleMin;
        }
        if (length <= 2) return scaleTwo;
        else if (length == 3) return scaleThree;
        else return Math.max(scaleThree - (length - 3) * scaleExtra, scaleMin);
    }

    protected void renderDirectionArrowAt(PoseStack matrices, MultiBufferSource vertexConsumers,
                                          Lift.LiftDirection direction, int light, int overlay,
                                          float x, float y, boolean dual) {
        if (arrowRenderMode == ArrowRenderMode.TEXTURE) {
            renderTextureArrowAt(matrices, vertexConsumers, direction, light, overlay, x, y, dual);
        } else {
            renderFontArrowAt(matrices, vertexConsumers, direction, light, x, y, dual);
        }
    }

    protected void renderTextureArrowAt(PoseStack matrices, MultiBufferSource vertexConsumers,
                                        Lift.LiftDirection direction, int light, int overlay,
                                        float centerX, float centerY, boolean dual) {
        boolean rotateArrow = direction == Lift.LiftDirection.DOWN;
        matrices.pushPose();

        float w = dual ? dualArrowWidth : arrowWidth;
        float h = dual ? dualArrowHeight : arrowHeight;
        float cx = centerX - 0.5f;
        float z = 0.5f - panelFaceDepth - depthOffset;
        float minX = cx - w / 2;
        float maxX = cx + w / 2;
        float minY = centerY - h / 2;
        float maxY = centerY + h / 2;

        VertexConsumer vc = vertexConsumers.getBuffer(RenderType.entityCutout(arrowTexture));
        // 箭头贴图按 arrowColor 染色：白色贴图（如迅达）显示为设定色，
        // 彩色贴图（如富士达红、日立橙）与同色系染色叠加后保持原色
        int ar = (arrowColor >> 16) & 0xFF;
        int ag = (arrowColor >> 8) & 0xFF;
        int ab = arrowColor & 0xFF;
        if (rotateArrow) {
            matrices.translate(cx, (minY + maxY) / 2f, 0);
            matrices.mulPose(Vector3f.ZP.rotationDegrees(180));
            matrices.translate(-cx, -(minY + maxY) / 2f, 0);
        }
        var m = matrices.last().pose();
        var n = matrices.last().normal();
        float nz = 1f;
        vc.vertex(m, minX, minY, z).color(ar,ag,ab,255).uv(1,1).overlayCoords(overlay).uv2(light).normal(n,0,0,nz).endVertex();
        vc.vertex(m, minX, maxY, z).color(ar,ag,ab,255).uv(1,0).overlayCoords(overlay).uv2(light).normal(n,0,0,nz).endVertex();
        vc.vertex(m, maxX, maxY, z).color(ar,ag,ab,255).uv(0,0).overlayCoords(overlay).uv2(light).normal(n,0,0,nz).endVertex();
        vc.vertex(m, maxX, minY, z).color(ar,ag,ab,255).uv(0,1).overlayCoords(overlay).uv2(light).normal(n,0,0,nz).endVertex();
        matrices.popPose();
    }

    protected void renderFontArrowAt(PoseStack matrices, MultiBufferSource vertexConsumers,
                                     Lift.LiftDirection direction, int light,
                                     float x, float y, boolean dual) {
        String text = direction == Lift.LiftDirection.UP ? arrowUpText : arrowDownText;
        matrices.pushPose();
        matrices.translate(x - 0.5f, y, 0.5f - panelFaceDepth - depthOffset);
        // 与楼层号一致：rotateZ(180) 面内翻转，箭头方向正确
        matrices.mulPose(Vector3f.ZP.rotationDegrees(180));
        float scale = dual ? dualArrowScale : arrowScale;
        matrices.scale(scale, scale, scale);
        float spacing = shouldEnableCustomSpacing() ? getCharacterSpacing() : 0f;
        float factor = shouldEnableCustomSpacing() ? getLetterSpacingFactor() : 1f;
        RendererCustomFont.renderText(matrices, vertexConsumers, text, arrowColor,
                0, 0, 0, 1f, light, true, fontName, spacing, factor);
        matrices.popPose();
    }

    protected void renderButtonAt(PoseStack matrices, MultiBufferSource vertexConsumers,
                                  float minY, float maxY, boolean isPressed, boolean rotate180,
                                  int light, int overlay, Direction facing) {
        ResourceLocation tex = isPressed ? buttonPressedTexture : buttonNormalTexture;
        VertexConsumer vc = vertexConsumers.getBuffer(RenderType.entityCutout(tex));

        float cx = 0f, hw = buttonSize / 2;
        float minX = cx - hw, maxX = cx + hw;
        float uStart = 1f, uEnd = 0f;
        float z = 0.5f - panelFaceDepth - depthOffset;

        matrices.pushPose();
        if (rotate180) {
            float cy = (minY + maxY) / 2f;
            matrices.translate(cx, cy, 0);
            matrices.mulPose(Vector3f.ZP.rotationDegrees(180));
            matrices.translate(-cx, -cy, 0);
        }
        var m = matrices.last().pose();
        var n = matrices.last().normal();
        float nz = 1f;
        int r = (buttonTintColor >> 16) & 0xFF;
        int g = (buttonTintColor >> 8) & 0xFF;
        int b = buttonTintColor & 0xFF;
        vc.vertex(m, minX, minY, z).color(r,g,b,255).uv(uStart,1).overlayCoords(overlay).uv2(light).normal(n,0,0,nz).endVertex();
        vc.vertex(m, minX, maxY, z).color(r,g,b,255).uv(uStart,0).overlayCoords(overlay).uv2(light).normal(n,0,0,nz).endVertex();
        vc.vertex(m, maxX, maxY, z).color(r,g,b,255).uv(uEnd,0).overlayCoords(overlay).uv2(light).normal(n,0,0,nz).endVertex();
        vc.vertex(m, maxX, minY, z).color(r,g,b,255).uv(uEnd,1).overlayCoords(overlay).uv2(light).normal(n,0,0,nz).endVertex();
        matrices.popPose();
    }

    public static void renderLiftObjectColorfulLink(PoseStack matrices, MultiBufferSource vertexConsumers, Level world, BlockPos pos, BlockPos trackPosition, Direction facing, boolean holdingLinker, int r, int g, int b) {
        if (holdingLinker) {
            Direction trackFacing = (Direction)IBlock.getStatePropertySafe(world, trackPosition, HorizontalDirectionalBlock.FACING);
            IDrawing.drawLine(matrices, vertexConsumers, (float)(trackPosition.getX() - pos.getX()) + (float)trackFacing.getStepX() / 2.0F, (float)(trackPosition.getY() - pos.getY()) + 0.5F, (float)(trackPosition.getZ() - pos.getZ()) + (float)trackFacing.getStepZ() / 2.0F, (float)facing.getStepX() / 2.0F, 0.25F, (float)facing.getStepZ() / 2.0F, r, g, b);
        }
    }
}
