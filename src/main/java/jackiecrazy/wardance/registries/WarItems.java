package jackiecrazy.wardance.registries;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.items.DummyItem;
import jackiecrazy.wardance.items.ManualItem;
import jackiecrazy.wardance.items.ProjectilePropItem;
import jackiecrazy.wardance.items.ScrollItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WarItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, WarDance.MODID);

    public static final DeferredHolder<Item, Item> SCROLL = ITEMS.register("scroll", ScrollItem::new);
    public static final DeferredHolder<Item, Item> DUMMY = ITEMS.register("dummy", DummyItem::new);
    public static final DeferredHolder<Item, Item> MANUAL = ITEMS.register("manual", ManualItem::new);
    public static final DeferredHolder<Item, Item> PROJECTILE = ITEMS.register("projectile_prop", ProjectilePropItem::new);

}
