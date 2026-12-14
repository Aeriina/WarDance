package jackiecrazy.wardance.registries;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.capability.quiver.QuiverMenu;
import jackiecrazy.wardance.client.screen.ponder.StudyTheBlade;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WarContainers {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, WarDance.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<QuiverMenu>> QUIVER_MENU = MENUS.register("quiver_menu", () -> IMenuTypeExtension.create(QuiverMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<StudyTheBlade>> WEEB_MENU = MENUS.register("weeb_menu", () -> IMenuTypeExtension.create(StudyTheBlade::new));
}
