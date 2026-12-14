package jackiecrazy.wardance.registries;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.entity.*;
import jackiecrazy.wardance.entity.skill.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WarEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, WarDance.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<GrappleEntity>> GRAPPLE = ENTITIES.register("grapple", () -> EntityType.Builder
            .of(GrappleEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F)
            .build("grapple"));
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownWeaponEntity>> THROWN_WEAPON = ENTITIES.register("thrown_weapon", () -> EntityType.Builder
            .of(ThrownWeaponEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F)
            .build("thrown_weapon"));
    public static final DeferredHolder<EntityType<?>, EntityType<GhostBlockEntity>> FLYING_BLOCK = ENTITIES.register("flying_block", () -> EntityType.Builder
            .of(GhostBlockEntity::new, MobCategory.MISC)
            .sized(1F, 1F)
            .clientTrackingRange(128)
            .build("flying_block"));
    public static final DeferredHolder<EntityType<?>, EntityType<BaseballEntity>> BASEBALL = ENTITIES.register("physics_dummy", () -> EntityType.Builder
            .of(BaseballEntity::new, MobCategory.MISC)
            .sized(1F, 1F)
            .clientTrackingRange(128)
            .build("physics_dummy"));
    public static final DeferredHolder<EntityType<?>, EntityType<GrenadeEntity>> GRENADE = ENTITIES.register("unholy_hand_grenade", () -> EntityType.Builder
            .of(GrenadeEntity::new, MobCategory.MISC)
            .sized(1F, 1F)
            .clientTrackingRange(128)
            .build("unholy_hand_grenade"));

    public static final DeferredHolder<EntityType<?>, EntityType<FearEntity>> FEAR = ENTITIES.register("fear", () -> EntityType.Builder
            .of(FearEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .build("fear"));

    public static final DeferredHolder<EntityType<?>, EntityType<FlyingWeaponEntity>> WEAPON = ENTITIES.register("flying_weapon", () -> EntityType.Builder
            .of(FlyingWeaponEntity::new, MobCategory.MISC)
            .clientTrackingRange(64)
            .sized(0.8F, 0.8F)
            .updateInterval(1)
            .setShouldReceiveVelocityUpdates(true)
            .build("flying_weapon"));

    public static final DeferredHolder<EntityType<?>, EntityType<WindBladeEntity>> WIND_BLADE = ENTITIES.register("wind_blade", () -> EntityType.Builder
            .of(WindBladeEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F)
            .build("wind_blade"));
    public static final DeferredHolder<EntityType<?>, EntityType<TimberfallEntity>> TIMBER = ENTITIES.register("timber", () -> EntityType.Builder
            .of(TimberfallEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F)
            .build("timber"));
    public static final DeferredHolder<EntityType<?>, EntityType<AsuraWeaponEntity>> ASURA = ENTITIES.register("asura", () -> EntityType.Builder
            .of(AsuraWeaponEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F)
            .build("asura"));
    public static final DeferredHolder<EntityType<?>, EntityType<BabylonPortal>> BABYLON = ENTITIES.register("mirage_portal", () -> EntityType.Builder
            .of(BabylonPortal::new, MobCategory.MISC)
            .sized(0.4F, 0.4F)
            .build("mirage_portal"));
    public static final DeferredHolder<EntityType<?>, EntityType<ExcaliburEntity>> EXCALIBUR = ENTITIES.register("excalibur", () -> EntityType.Builder
            .of(ExcaliburEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F)
            .build("excalibur"));
    public static final DeferredHolder<EntityType<?>, EntityType<EchoWeapon>> ECHO = ENTITIES.register("echo", () -> EntityType.Builder
            .of(EchoWeapon::new, MobCategory.MISC)
            .sized(0.4F, 0.4F)
            .build("echo"));
    public static final DeferredHolder<EntityType<?>, EntityType<JackpotCoin>> COIN = ENTITIES.register("coin", () -> EntityType.Builder
            .of(JackpotCoin::new, MobCategory.MISC)
            .sized(0.4F, 0.4F)
            .build("coin"));
}
