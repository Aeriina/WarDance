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
public class SkillConfig {
    public static final SkillConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;
    public static boolean sifu;
    private final ModConfigSpec.BooleanValue _wizmode;

    public SkillConfig(ModConfigSpec.Builder b) {
        this._wizmode = b.translation("wardance.config.wizmode").comment("When true, you unlock all skills by default. If toggled halfway through a world, your unlocked skills will become locked and vice versa. Recommended for experienced players only.").define("Grandmaster Mode", false);
    }

    private static void bake() {
        sifu = CONFIG._wizmode.get();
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
        Pair<SkillConfig, ModConfigSpec> specPair = (new ModConfigSpec.Builder()).configure(SkillConfig::new);
        CONFIG = (SkillConfig) specPair.getLeft();
        CONFIG_SPEC = (ModConfigSpec)specPair.getRight();
    }
}
