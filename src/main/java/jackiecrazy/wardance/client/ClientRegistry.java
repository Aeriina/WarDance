package jackiecrazy.wardance.client;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.items.DummyItem;
import jackiecrazy.wardance.registries.WarItems;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(value = Dist.CLIENT, modid = WarDance.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ClientRegistry {

    @SubscribeEvent
    public static void keys(final RegisterKeyMappingsEvent event) {
        for(KeyMapping km: Keybinds.ALL){
            event.register(km);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void registerSpawnEggColors(RegisterColorHandlersEvent.Item event)
    {
        event.register((stack, layer) -> DummyItem.getColor(stack).getRGB(), WarItems.DUMMY.get());
    }

}
