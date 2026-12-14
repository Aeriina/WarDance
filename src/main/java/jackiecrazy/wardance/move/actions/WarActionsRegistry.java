package jackiecrazy.wardance.move.actions;

import jackiecrazy.footwork.move.action.ActionRegistry;
import jackiecrazy.footwork.move.action.ActionType;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.config.weapon.interactions.WeaponInteractions;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WarActionsRegistry {
    public static final DeferredRegister<ActionType> ACTIONS = DeferredRegister.create(ActionRegistry.REGISTRY_KEY, WarDance.MODID);

    public static final DeferredHolder<ActionType, ActionType> LOAD_ITEM = ACTIONS.register("load_item", () -> (a) -> WeaponInteractions.GSON.fromJson(a, LoadItemAction.class));
    public static final DeferredHolder<ActionType, ActionType> PLAY_INTERACTION = ACTIONS.register("play_interaction", () -> (a) -> WeaponInteractions.GSON.fromJson(a, PlayInteractionAction.class));
    public static final DeferredHolder<ActionType, ActionType> KICK = ACTIONS.register("kick", () -> (a) -> WeaponInteractions.GSON.fromJson(a, KickAction.class));
    public static final DeferredHolder<ActionType, ActionType> ATTACK = ACTIONS.register("attack", () -> (a) -> WeaponInteractions.GSON.fromJson(a, AttackAction.class));
    public static final DeferredHolder<ActionType, ActionType> AERIAL = ACTIONS.register("modify_aerial_mode", () -> (a) -> WeaponInteractions.GSON.fromJson(a, AerialModeAction.class));

}
