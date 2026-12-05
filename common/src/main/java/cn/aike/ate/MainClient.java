package cn.aike.ate;

import mtr.render.RenderLiftButtons;
import mtr.render.RenderLiftPanel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class MainClient {

	public static void init() {
		BlockEntityRenderers.register(AteBlockEntityTypes.ATE_LIFT_CALL_BUTTON.get(), RenderLiftButtons::new);
		BlockEntityRenderers.register(AteBlockEntityTypes.ATE_LIFT_PANEL.get(), dispatcher -> new RenderLiftPanel<>(dispatcher, false, false));
	}
}
