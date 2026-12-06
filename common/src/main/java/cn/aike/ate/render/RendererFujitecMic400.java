package cn.aike.ate.render;

import cn.aike.ate.Main;
import cn.aike.ate.block.BrandLiftButtonsBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;

/**
 * 富士达 MIC400 外呼渲染器。
 * 模型面板：x 6.95~9.05（宽 2.1），y 0.6~12.4，厚 0.05，贴 z=0 面。
 * 显示区按面板实际尺寸布置：楼层号在上、箭头居中、按钮在下。
 */
public class RendererFujitecMic400 extends RendererAbstractLiftButtons<BrandLiftButtonsBlockEntity> {

	private static final ResourceLocation BUTTON_NORMAL = new ResourceLocation(Main.MOD_ID, "textures/button/fujitec_mic400_1_button.png");
	private static final ResourceLocation BUTTON_PRESSED = new ResourceLocation(Main.MOD_ID, "textures/button/fujitec_mic400_1_button.png");
	private static final ResourceLocation ARROW_TEXTURE = new ResourceLocation(Main.MOD_ID, "textures/arrow/fujitec_mic400_round_arrow_0.png");

	public RendererFujitecMic400() {
		super();

		this.buttonNormalTexture = BUTTON_NORMAL;
		this.buttonPressedTexture = BUTTON_PRESSED;
		this.arrowTexture = ARROW_TEXTURE;
		this.floorNumberColor = 0xffff0000;
		this.arrowColor = 0xffff0000;
		this.buttonTintColor = 0xFFFFFF;
		this.fontName = "fujitec_computer_control";
		this.defaultFloorText = "??";

		// 面板 y 0.0375~0.775：箭头 0.67（上，完全在显示区内）、楼层号 0.61、按钮 0.24
		this.floorNumberY = 0.61f;
		this.arrowY = 0.67f;
		this.buttonY = 0.24f;
		this.buttonSize = 0.045f;
		this.arrowWidth = 0.045f;
		this.arrowHeight = 0.045f;
		this.depthOffset = 0.002f;
		this.panelFaceDepth = 0.05f / 16f;

		this.floorScaleTwoChars = 0.0009f;
		this.floorScaleThreeChars = 0.00085f;
		this.floorScaleExtraReduction = 0.00009f;
		this.floorScaleMin = 0.00025f;
		this.arrowScale = 0.0008f;
		this.arrowRenderMode = ArrowRenderMode.TEXTURE;
		this.enableCustomSpacing = true;
		// 字距加大让两位数之间留一条小缝（数字步进为字宽的 0.8 倍，需补回约 20% 字宽）
		this.characterSpacing = 11.0f;
		this.letterSpacingFactor = 1.0f;

		// 双梯并排：面板窄（0.131），两列楼层号靠拢
		this.dualDisplayOffset = 0.038f;
		this.dualFloorScaleTwoChars = 0.0007f;
		this.dualFloorScaleThreeChars = 0.0006f;
		this.dualFloorScaleExtraReduction = 0.00008f;
		this.dualFloorScaleMin = 0.0002f;
		this.dualArrowScale = 0.0006f;
		this.dualArrowWidth = 0.035f;
		this.dualArrowHeight = 0.035f;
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
}
