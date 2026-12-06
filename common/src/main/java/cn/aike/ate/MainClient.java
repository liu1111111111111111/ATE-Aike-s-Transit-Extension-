package cn.aike.ate;

import mtr.RegistryClient;
import mtr.render.RenderLiftPanel;

public class MainClient {

	public static void init() {
		// 富士达外呼渲染器已由 AteClient 注册（RendererFujitecMic400），这里不再重复注册
		RegistryClient.registerTileEntityRenderer(AteBlockEntityTypes.ATE_LIFT_PANEL.get(), dispatcher -> new RenderLiftPanel<>(dispatcher, false, false));
	}
}
