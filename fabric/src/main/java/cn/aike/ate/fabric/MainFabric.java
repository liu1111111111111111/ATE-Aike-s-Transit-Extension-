package cn.aike.ate.fabric;

import cn.aike.ate.Main;
import cn.aike.ate.item.ItemLiftFloorSetter;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

public class MainFabric implements ModInitializer {

	@Override
	public void onInitialize() {
		Main.init(new RegistriesWrapperImpl());
		// 楼层设置器通过方块使用事件生效
		UseBlockCallback.EVENT.register(ItemLiftFloorSetter::onBlockUse);
	}

}
