package jackiecrazy.wardance.handlers;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.footwork.capability.resources.ICombatCapability;
import jackiecrazy.footwork.capability.stylish.StylishData;
import jackiecrazy.footwork.capability.timeslow.ITimeChange;
import jackiecrazy.footwork.capability.timeslow.TimeSlowData;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.capability.permission.PermissionData;
import jackiecrazy.wardance.capability.aerial.AerialModeData;
import jackiecrazy.wardance.capability.charging.ChargingData;
import jackiecrazy.wardance.capability.flyingweapon.FlyingWeaponData;
import jackiecrazy.wardance.capability.quiver.QuiverData;
import jackiecrazy.wardance.capability.quiver.QuiverMenu;
import jackiecrazy.wardance.capability.resources.CombatDataOverride;
import jackiecrazy.wardance.capability.skill.CasterData;
import jackiecrazy.wardance.capability.skill.ISkillCapability;
import jackiecrazy.wardance.capability.skill.SkillCapability;
import jackiecrazy.wardance.capability.status.Mark;
import jackiecrazy.wardance.capability.status.Marks;
import jackiecrazy.wardance.capability.stylish.StyleDataOverride;
import jackiecrazy.wardance.client.ClientEvents;
import jackiecrazy.wardance.compat.ElenaiCompat;
import jackiecrazy.wardance.compat.WarCompat;
import jackiecrazy.wardance.config.GeneralConfig;
import jackiecrazy.wardance.config.weapon.TwohandingStats;
import jackiecrazy.wardance.config.weapon.WeaponStats;
import jackiecrazy.wardance.entity.ai.ExposeGoal;
import jackiecrazy.wardance.networking.CombatChannel;
import jackiecrazy.wardance.networking.sync.SyncSkillPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.Objects;

@EventBusSubscriber(modid = WarDance.MODID)
public class EntityHandler {
    public static final HashMap<Player, Entity> mustUpdate = new HashMap<>();
    public static final HashMap<Player, Double> fasterUse = new HashMap<>();

    public static Level getWorld() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return ClientEvents.getClientWorld();
        } else {
            return server.getLevel(Level.OVERWORLD);
        }
    }

    // DANGER REMEMBER TO REMOVE
//    @SubscribeEvent
//    public static void lagMachine(TickEvent.ServerTickEvent event) {
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException ignored) {}
//    }

    public static final HashMap<ResourceLocation, Integer> LAST_TICK_SPAWN_FAIL=new HashMap<>();
    public static final HashMap<ResourceLocation, Integer> LAST_TICK_DESPAWN=new HashMap<>();
    public static final HashMap<ResourceLocation, Integer> HISTORICAL_SPAWN_SUCCESS=new HashMap<>();
//    @SubscribeEvent
//    public static void trackSpawns(TickEvent.ServerTickEvent event) {
//        if(!LAST_TICK_SPAWN_FAIL.isEmpty()) {
//            WarDance.LOGGER.debug("in the last tick, the following mobs attempted and failed to spawn:");
//            WarDance.LOGGER.debug(LAST_TICK_SPAWN_FAIL.entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getValue)).toList());
//            AtomicReference<Integer> fails= new AtomicReference<>(0);
//            AtomicReference<Integer> success= new AtomicReference<>(0);
//            LAST_TICK_SPAWN_FAIL.forEach((k,v)-> fails.updateAndGet(v1 -> v1 + v));
//            HISTORICAL_SPAWN_SUCCESS.forEach((k,v)-> success.updateAndGet(v1 -> v1 + v));
//            WarDance.LOGGER.debug("spawn fail rate: "+fails.get()+"/"+(fails.get()+success.get()));
//            WarDance.LOGGER.debug("in addition the following mobs despawned:");
//            WarDance.LOGGER.debug(LAST_TICK_DESPAWN.entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getValue)).toList());
//            LAST_TICK_SPAWN_FAIL.clear();
//            HISTORICAL_SPAWN_SUCCESS.clear();
//            LAST_TICK_DESPAWN.clear();
//        }
//    }

    @SubscribeEvent
    public static void start(ServerStartingEvent e) {
        mustUpdate.clear();
        fasterUse.clear();
        WeaponStats.DESPERATION = BuiltInRegistries.ITEM.stream()
                .filter(item -> item.builtInRegistryHolder().is(WeaponStats.DESPERATE_THROW))
                .toList();
        WeaponStats.GUARDIANS = BuiltInRegistries.ITEM.stream()
                .filter(item -> item.builtInRegistryHolder().is(WeaponStats.GUARDIAN_WEAPONS))
                .toList();
    }

    @SubscribeEvent
    public static void stop(ServerStoppingEvent e) {
        mustUpdate.clear();
        fasterUse.clear();
    }

    @SubscribeEvent
    public static void sonic(LivingEntityUseItemEvent.Start e) {
        if (e.getEntity() instanceof Player p) {
            if (CombatData.getCap(p).alreadyProc("speedItemUseTimer")) {
                double spd = CombatData.getCap(p).getProc("speedItemUseTick");
                fasterUse.put(p, spd);
            }
        }
    }

    @SubscribeEvent
    public static void sonic(LivingEntityUseItemEvent.Tick e) {
        if (e.getEntity() instanceof Player p) {
            int ticked = ChargingData.getCap(p).tick(e.getItem());
            if (ticked != 1)
                e.setDuration(e.getDuration() + 1 - ticked);
        }
    }


    @SubscribeEvent
    public static void fall(LivingFallEvent e) {
        if (e.getEntity() instanceof Player p && TimeSlowData.getCap(p).getEffectiveSpeed() < 1)
            e.setCanceled(true);
    }


    @SubscribeEvent
    public static void death(LivingEvent.LivingJumpEvent e) {
        if (CombatData.getCap(e.getEntity()).isStunned()) {
            if (!(e.getEntity() instanceof Player))
                e.getEntity().setDeltaMovement(0, 0, 0);
        }
    }

    @SubscribeEvent
    public static void login(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide && e.getEntity() instanceof ServerPlayer sp) {
            WeaponStats.sendItemData(sp);
            TwohandingStats.sendItemData(sp);
            QuiverData.getData(sp).sync(sp);
        }
        //steve time extensions
        if (e.getEntity() instanceof OwnableEntity o && o.getOwner() != null) {
            ITimeChange itc = TimeSlowData.getCap(o.getOwner());
            if (itc.getEffectiveSpeed() != 1)
                TimeSlowData.getCap(e.getEntity()).alterSpeed(itc.getTimeRemaining(), itc.getEffectiveSpeed());
        }
        if (e.getEntity() instanceof TraceableEntity o && o.getOwner() != null) {
            ITimeChange itc = TimeSlowData.getCap(o.getOwner());
            if (itc.getEffectiveSpeed() != 1)
                TimeSlowData.getCap(e.getEntity()).alterSpeed(itc.getTimeRemaining(), itc.getEffectiveSpeed());

        }
    }



    @SubscribeEvent
    public static void takeThis(EntityJoinLevelEvent e) {
        if(e.getEntity() instanceof Projectile p && p.getOwner() instanceof LivingEntity le){
            if(CombatData.getCap(le).getHandBind(InteractionHand.MAIN_HAND)>0)
                e.setCanceled(true);
        }
        if (e.getEntity() instanceof ServerPlayer sp) {
            PacketDistributor.sendToPlayer(sp, new SyncSkillPacket(CasterData.getCap(sp).write()));
        }
        if (e.getEntity() instanceof Mob mob) {
            mob.goalSelector.addGoal(-1, new ExposeGoal(mob));
            mob.targetSelector.addGoal(-1, new ExposeGoal(mob));
        }
    }

    @SubscribeEvent
    public static void inventory(PlayerContainerEvent.Close e) {
        if (e.getContainer() instanceof QuiverMenu menu) {
            QuiverData.getData(e.getEntity()).sync(e.getEntity());
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.Clone e) {
        final Player orig = e.getOriginal();
        final Player p = e.getEntity();
        if (!e.isWasDeath()) {
            final ICombatCapability icc = CombatData.getCap(p);
            icc.read(CombatData.getCap(orig).write());
        }
        ISkillCapability cap = CasterData.getCap(p);
        ISkillCapability ocap = CasterData.getCap(orig);
        cap.read(ocap.write());
        cap.setStyle(ocap.getStyle());
        cap.setEquippedSkills(ocap.getEquippedSkills());
        cap.getEquippedSkillsAndStyle().stream().filter(Objects::nonNull).forEach(a -> cap.replaceSkill(a, a));
        QuiverData.getData(p).deserializeNBT(p.registryAccess(), QuiverData.getData(orig).serializeNBT(orig.registryAccess()));
    }

    @SubscribeEvent
    public static void tickPre(PlayerTickEvent.Pre e) {
        Player player = e.getEntity();
        if (!player.isAlive() || player.isSpectator()) return;
        if (player.level().isClientSide) {
            CombatData.getCap(player).clientTick();
            AerialModeData.getCap(player).tick();
            return;
        } else CombatData.getCap(player).serverTick();
        CasterData.getCap(player).update();
        StylishData.getCap(player).tick();
        FlyingWeaponData.getCap(player).tick();
        AerialModeData.getCap(player).tick();
        if (WarCompat.elenaiDodge) {
            ElenaiCompat.syncIFrames(player);
        }
    }

    @SubscribeEvent
    public static void tickPost(PlayerTickEvent.Post e) {
        Player player = e.getEntity();
        if (!player.isAlive() || player.isSpectator()) return;
        if (TimeSlowData.getCap(player).getEffectiveSpeed() < 1) {
            player.resetFallDistance();
        }
    }

    @SubscribeEvent
    public static void tickMobs(EntityTickEvent.Pre e) {
        if (!(e.getEntity() instanceof LivingEntity elb)) return;
        if (!elb.level().isClientSide) {
            Marks.getCap(elb).update();
            if (!(elb instanceof Player)) {
                ICombatCapability cap = CombatData.getCap(elb);
                if (cap.isStunned() || mustUpdate.containsValue(elb))
                    cap.serverTick();
                AerialModeData.getCap(elb).tick();
                MobEffectInstance nau = elb.getEffect(MobEffects.CONFUSION);
                float nausea = nau == null ? 0 : (nau.getAmplifier() + 1) * GeneralConfig.nausea;
                if (nausea > 0) cap.consumePosture(null, nausea, 0, false);
            }
        }
    }
}
