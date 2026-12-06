package cn.aike.ate.render;

import cn.aike.ate.Main;
import cn.aike.ate.block.BrandLiftButtonsBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;

/**
 * 迅达 LINEA 外呼渲染器。
 * 模型面板：x 7.125~8.875（宽 1.75），y 0~7（显示区 0~0.4375），厚 0.1，贴 z=0 面。
 * 面板最小，楼层号、箭头、按钮全部按 0.4375 高度等比下压。
 */
public class RendererSchindlerLinea extends RendererAbstractLiftButtons<BrandLiftButtonsBlockEntity> {

	private static final ResourceLocation BUTTON_NORMAL = new ResourceLocation(Main.MOD_ID, "textures/button/schindler_fi_gs_button_1.png");
	private static final ResourceLocation BUTTON_PRESSED = new ResourceLocation(Main.MOD_ID, "textures/button/schindler_fi_gs_button_1.png");
	private static final ResourceLocation ARROW_TEXTURE = new ResourceLocation(Main.MOD_ID, "textures/arrow/schindler_fi_gs_arrow_2.png");

	public RendererSchindlerLinea() {
		super();

		this.buttonNormalTexture = BUTTON_NORMAL;
		this.buttonPressedTexture = BUTTON_PRESSED;
		this.arrowTexture = ARROW_TEXTURE;
		this.floorNumberColor = 0xffff0000;
		this.arrowColor = 0xffff0000;
		this.buttonTintColor = 0xFFFFFF;
		this.fontName = "schindler-linea-large";
		this.defaultFloorText = "??";

		// 面板显示区 y 0~0.4375：箭头 0.375（上，完全在显示区内）、楼层号 0.30、按钮 0.09
		this.floorNumberY = 0.30f;
		this.arrowY = 0.375f;
		this.buttonY = 0.09f;
		this.buttonGap = 0.06f;
		this.buttonSize = 0.035f;
		this.arrowWidth = 0.035f;
		this.arrowHeight = 0.035f;
		this.depthOffset = 0.002f;
		this.panelFaceDepth = 0.1f / 16f;

		this.floorScaleTwoChars = 0.0008f;
		this.floorScaleThreeChars = 0.0007f;
		this.floorScaleExtraReduction = 0.00008f;
		this.floorScaleMin = 0.0002f;
		this.arrowScale = 0.0006f;
		this.arrowRenderMode = ArrowRenderMode.TEXTURE;
		this.enableCustomSpacing = true;
		// 字距加大让两位数之间留一条小缝（数字步进为字宽的 0.8 倍，需补回约 20% 字宽）
		this.characterSpacing = 8.0f;
		this.letterSpacingFactor = 1.0f;

		this.dualDisplayOffset = 0.03f;
		this.dualFloorScaleTwoChars = 0.0006f;
		this.dualFloorScaleThreeChars = 0.00055f;
		this.dualFloorScaleExtraReduction = 0.00006f;
		this.dualFloorScaleMin = 0.00015f;
		this.dualArrowScale = 0.0005f;
		this.dualArrowWidth = 0.03f;
		this.dualArrowHeight = 0.03f;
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
	protected int linkR() { return 46; }
	@Override
	protected int linkG() { return 204; }
	@Override
	protected int linkB() { return 64; }
}
