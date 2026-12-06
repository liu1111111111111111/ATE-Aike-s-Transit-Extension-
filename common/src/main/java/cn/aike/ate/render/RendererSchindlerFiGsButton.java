package cn.aike.ate.render;

import cn.aike.ate.Main;
import cn.aike.ate.block.BrandLiftButtonsBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import mtr.data.Lift;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;

public class RendererSchindlerFiGsButton extends RendererAbstractLiftButtons<BrandLiftButtonsBlockEntity> {

	private static final ResourceLocation BUTTON_NORMAL = new ResourceLocation(Main.MOD_ID, "textures/button/schindler_fi_gs_button_1.png");
	private static final ResourceLocation BUTTON_PRESSED = new ResourceLocation(Main.MOD_ID, "textures/button/schindler_fi_gs_button_1.png");

	public RendererSchindlerFiGsButton() {
		super();

		this.buttonNormalTexture = BUTTON_NORMAL;
		this.buttonPressedTexture = BUTTON_PRESSED;
		this.floorNumberColor = 0xff2ecc40;
		this.arrowColor = 0xff2ecc40;
		this.buttonTintColor = 0xFFFFFF;
		this.fontName = "schindler-linea-large";
		this.defaultFloorText = "??";
		this.baseYOffset = -0.135f;
		this.floorNumberY = 0.78f;
		this.floorNumberXOffset = 0.5f;
		this.arrowY = 0.88f;
		this.buttonUpY = 0.48f;
		this.buttonDownY = 0.35f;
		this.buttonSize = 0.068f;
		this.arrowWidth = 0.125f;
		this.arrowHeight = 0.125f;
		this.depthOffset = 0.002f;
		this.floorScaleTwoChars = 0.0009f;
		this.floorScaleThreeChars = 0.00085f;
		this.floorScaleExtraReduction = 0.0001f;
		this.floorScaleMin = 0.0001f;
		this.arrowScale = 0.0008f;
		this.arrowRenderMode = ArrowRenderMode.TEXTURE;
		this.singleButtonOffset = 0.06f;
		this.enableCustomSpacing = true;
		this.characterSpacing = 2.0f;
		this.letterSpacingFactor = 1.0f;

		this.linkR = 46;
		this.linkG = 204;
		this.linkB = 64;

		// 双电梯参数
		this.dualDisplayOffset = 0.095f;
		this.dualFloorScaleTwoChars = 0.0009f;
		this.dualFloorScaleThreeChars = 0.00085f;
		this.dualFloorScaleExtraReduction = 0.0001f;
		this.dualFloorScaleMin = 0.0001f;
		this.dualArrowScale = 0.0008f;
		this.dualArrowWidth = 0.125f;
		this.dualArrowHeight = 0.125f;
	}

	@Override
	protected void renderDirectionArrowAt(PoseStack matrices, MultiBufferSource vertexConsumers,
	                                      Lift.LiftDirection direction, int light, int overlay,
	                                      float x, float y, boolean dual) {
		// 按钮不画方向箭头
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
