package cn.aike.ate;

import mtr.CreativeModeTabs;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Main {

	public static final String MOD_ID = "ate";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	public static void init(RegistriesWrapper registries) {
		registries.registerBlockAndItem("fujitec_mic400_1", AteBlocks.ATE_LIFT_CALL_BUTTON, CreativeModeTabs.ESCALATORS_LIFTS);
	    registries.registerBlockEntityType("fujitec_mic400_1", AteBlockEntityTypes.ATE_LIFT_CALL_BUTTON);
		registries.registerBlockAndItem("fujitec_mic400_1_panel", AteBlocks.ATE_LIFT_PANEL, CreativeModeTabs.ESCALATORS_LIFTS);
        registries.registerBlockEntityType("fujitec_mic400_1_panel", AteBlockEntityTypes.ATE_LIFT_PANEL);
	}
}
