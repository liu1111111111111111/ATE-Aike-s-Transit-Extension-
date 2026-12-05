package cn.aike.ate;

import cn.aike.ate.render.AteRenderLiftButtons;
import mtr.RegistryClient;
import mtr.render.RenderLiftPanel;

public class MainClient {

	public static void init() {
		RegistryClient.registerTileEntityRenderer(AteBlockEntityTypes.ATE_LIFT_CALL_BUTTON.get(), AteRenderLiftButtons::new);
		RegistryClient.registerTileEntityRenderer(AteBlockEntityTypes.ATE_LIFT_PANEL.get(), dispatcher -> new RenderLiftPanel<>(dispatcher, false, false));
	}
}
