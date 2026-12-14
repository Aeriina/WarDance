//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package jackiecrazy.wardance.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.config.ModConfigEvent;
import org.apache.commons.lang3.tuple.Pair;

@EventBusSubscriber(
        modid = "wardance",
        bus = Bus.MOD
)
public class StealthConfig {
    public static final StealthConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;
    public static boolean ignore;
    private final ModConfigSpec.BooleanValue _ignore;

    public StealthConfig(ModConfigSpec.Builder b) {
        this._ignore = b.translation("wardance.config.ignore").comment("if you have Cloak and Dagger installed, whether unaware stabs ignore parry and evasion.").define("unaware stab defense ignore", true);
    }

    private static void bake() {
        ignore = CONFIG._ignore.get();
    }

    @SubscribeEvent
    public static void onConfigLoad(ModConfigEvent.Loading e) { loadConfig(e); }

    @SubscribeEvent
    public static void onConfigReload(ModConfigEvent.Reloading e) { loadConfig(e); }

    private static void loadConfig(ModConfigEvent e) {
        if (e.getConfig().getSpec() == CONFIG_SPEC) {
            bake();
        }

    }

    static {
        Pair<StealthConfig, ModConfigSpec> specPair = (new ModConfigSpec.Builder()).configure(StealthConfig::new);
        CONFIG = (StealthConfig) specPair.getLeft();
        CONFIG_SPEC = (ModConfigSpec)specPair.getRight();
    }
}
