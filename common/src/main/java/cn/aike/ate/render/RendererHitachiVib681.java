package cn.aike.ate.render;

import cn.aike.ate.Main;
import cn.aike.ate.block.BrandLiftButtonsBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;

/**
 * 日立 VIB681 外呼渲染器。
 * 模型面板：x 6.75~9.25（宽 2.5），y 2.875~12.91（显示区 0.18~0.807），厚 0.45，贴 z=0 面。
 * 楼层号用 hitachi-bxsclc5-led 字体，箭头用 hitachi_arrow_dot 点阵贴图（白色，渲染时染橙色）。
 */
public class RendererHitachiVib681 extends RendererAbstractLiftButtons<BrandLiftButtonsBlockEntity> {

	private static final ResourceLocation BUTTON_NORMAL = new ResourceLocation(Main.MOD_ID, "textures/button/fl_pw.png");
	private static final ResourceLocation BUTTON_PRESSED = new ResourceLocation(Main.MOD_ID, "textures/button/fl_pw.png");
	private static final ResourceLocation ARROW_TEXTURE = new ResourceLocation(Main.MOD_ID, "textures/arrow/hitachi_arrow_dot.png");

	public RendererHitachiVib681() {
		super();

		this.buttonNormalTexture = BUTTON_NORMAL;
		this.buttonPressedTexture = BUTTON_PRESSED;
		this.arrowTexture = ARROW_TEXTURE;
		this.floorNumberColor = 0xffff8c00;
		this.arrowColor = 0xffff8c00;
		this.buttonTintColor = 0xFFFFFF;
		this.fontName = "hitachi-bxsclc5-led";
		this.defaultFloorText = "??";

		// 面板显示区 y 0.18~0.807：箭头 0.72（上，完全在显示区内）、楼层号 0.64、按钮 0.28
		this.floorNumberY = 0.64f;
		this.arrowY = 0.72f;
		this.buttonY = 0.365f;
		this.buttonGap = 0.07f;
		this.buttonSize = 0.05f;
		this.arrowWidth = 0.05f;
		this.arrowHeight = 0.05f;
		this.depthOffset = 0.002f;
		this.panelFaceDepth = 0.45f / 16f;

		this.floorScaleTwoChars = 0.0012f;
		this.floorScaleThreeChars = 0.0011f;
		this.floorScaleExtraReduction = 0.0001f;
		this.floorScaleMin = 0.0003f;
		this.arrowScale = 0.0008f;
		this.arrowRenderMode = ArrowRenderMode.TEXTURE;
		this.enableCustomSpacing = true;
		// 字距加大让两位数之间留一条小缝（数字步进为字宽的 0.8 倍，需补回约 20% 字宽）
		this.characterSpacing = 9.0f;
		this.letterSpacingFactor = 1.0f;

		this.dualDisplayOffset = 0.042f;
		this.dualFloorScaleTwoChars = 0.0008f;
		this.dualFloorScaleThreeChars = 0.0007f;
		this.dualFloorScaleExtraReduction = 0.00008f;
		this.dualFloorScaleMin = 0.0002f;
		this.dualArrowScale = 0.0006f;
		this.dualArrowWidth = 0.04f;
		this.dualArrowHeight = 0.04f;
	}

	@NotNull
	@Override
	protected String getFacingPropertyName() {
		return "facing";
	}

	@Override
	protected Direction getFacingFromState(BlockState state) {
		if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
			return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
		}
		return super.getFacingFromState(state);
	}

	@Override
	protected int linkR() { return 255; }
	@Override
	protected int linkG() { return 140; }
	@Override
	protected int linkB() { return 0; }
}
