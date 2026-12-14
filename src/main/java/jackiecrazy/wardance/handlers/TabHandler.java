package jackiecrazy.wardance.handlers;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.items.ManualItem;
import jackiecrazy.wardance.items.ScrollItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = WarDance.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class TabHandler {
    @SubscribeEvent()
    public static void tooltip(BuildCreativeModeTabContentsEvent e) {
        if(e.getTab() == WarDance.WARTAB.get()){
            ScrollItem.fillItemCategory(e.getTab()).forEach(e::accept);
            ManualItem.fillItemCategory(e.getTab()).forEach(e::accept);
        }
    }
}
