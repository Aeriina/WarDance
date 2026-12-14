package jackiecrazy.wardance.compat;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.footwork.event.DodgeEvent;
import jackiecrazy.wardance.config.GeneralConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

public class ElenaiCompat {
    public static void manipulateFeather(ServerPlayer e, int amount) {
        // Elenai Dodge 2 / Feathers is not available on NeoForge 1.21.1
    }

    public static void syncIFrames(Player player) {
        // Elenai Dodge 2 is not available on NeoForge 1.21.1
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void noDodge(DodgeEvent e) {
        if (GeneralConfig.elenai && CombatData.getCap(e.getEntity()).isStunned()) {
            e.setCanceled(true);
        }
    }
}
