package jackiecrazy.wardance.handlers;
import net.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent;

import jackiecrazy.footwork.event.*;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.capability.skill.CasterData;
import jackiecrazy.wardance.capability.skill.ISkillCapability;
import jackiecrazy.wardance.capability.status.Marks;
import jackiecrazy.wardance.config.ResourceConfig;
import jackiecrazy.wardance.event.*;
import jackiecrazy.wardance.skill.Skill;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = WarDance.MODID)
public class SkillEventHandler {

    private static void dispatchMobEffect(EventPriority phase, MobEffectEvent e) {
        Skill.currentPhase.set(phase);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
        if (e instanceof MobEffectEvent.Added a && a.getEffectSource() instanceof LivingEntity caster) {
            final ISkillCapability cast = CasterData.getCap(e.getEntity());
            for (Skill s : cast.getEquippedSkillsAndStyle()) {
                cast.getSkillData(s).ifPresent(d -> s.onProc(caster, e, d.getState(), d, e.getEntity()));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void effAddedL(MobEffectEvent.Added e) { dispatchMobEffect(EventPriority.LOWEST, e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void effAddedH(MobEffectEvent.Added e) { dispatchMobEffect(EventPriority.HIGHEST, e); }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void effApplicableL(MobEffectEvent.Applicable e) { dispatchMobEffect(EventPriority.LOWEST, e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void effApplicableH(MobEffectEvent.Applicable e) { dispatchMobEffect(EventPriority.HIGHEST, e); }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void effRemoveL(MobEffectEvent.Remove e) { dispatchMobEffect(EventPriority.LOWEST, e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void effRemoveH(MobEffectEvent.Remove e) { dispatchMobEffect(EventPriority.HIGHEST, e); }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void effExpiredL(MobEffectEvent.Expired e) { dispatchMobEffect(EventPriority.LOWEST, e); }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void effExpiredH(MobEffectEvent.Expired e) { dispatchMobEffect(EventPriority.HIGHEST, e); }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void grapL(GrappleEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void grapH(GrappleEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void kickL(KickEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi() || !(e.getTarget() instanceof LivingEntity)) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, (LivingEntity) e.getTarget()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void kickH(KickEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi() || !(e.getTarget() instanceof LivingEntity)) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, (LivingEntity) e.getTarget()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void attackEntitY(AttackEntityEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi() || !(e.getTarget() instanceof LivingEntity)) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, (LivingEntity) e.getTarget()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attackEntity(AttackEntityEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi() || !(e.getTarget() instanceof LivingEntity)) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, (LivingEntity) e.getTarget()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void attackFlagS(LivingIncomingDamageEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getSource().getEntity() instanceof final LivingEntity trueSource) {
            final ISkillCapability cap = CasterData.getCap(trueSource);
            for (Skill s : cap.getEquippedSkillsAndStyle()) {
                cap.getSkillData(s).ifPresent(d -> s.onProc(trueSource, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getSource().getEntity() instanceof LivingEntity attacker ? attacker : null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attackFlags(LivingIncomingDamageEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getSource().getEntity() instanceof final LivingEntity trueSource) {
            final ISkillCapability cap = CasterData.getCap(trueSource);
            for (Skill s : cap.getEquippedSkillsAndStyle()) {
                cap.getSkillData(s).ifPresent(d -> s.onProc(trueSource, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getSource().getEntity() instanceof LivingEntity attacker ? attacker : null));
        }
        //System.out.println("attack "+e.isCanceled());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void casting(SkillCastEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        if (!e.getEntity().isEffectiveAi()) return;
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getEntity()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void castingE(SkillCastEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        if (!e.getEntity().isEffectiveAi()) return;
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getTarget()));
        }
        ISkillCapability isc = CasterData.getCap(e.getTarget());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getTarget(), e, d.getState(), d, e.getEntity()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void consumePosture(MeleePostureEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        ISkillCapability isc = CasterData.getCap(e.getAttacker());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getAttacker(), e, d.getState(), d, e.getEntity()));
        }
        isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void consumePostureE(MeleePostureEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        ISkillCapability isc = CasterData.getCap(e.getAttacker());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getAttacker(), e, d.getState(), d, e.getEntity()));
        }
        isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damageFlagS(LivingDamageEvent.Post e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getSource().getEntity() instanceof LivingEntity attacker ? attacker : null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void damageFlags(LivingDamageEvent.Post e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getSource().getEntity() instanceof LivingEntity attacker ? attacker : null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void deathFlag(LivingDeathEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getSource().getEntity() instanceof LivingEntity attacker ? attacker : null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void deathFlagS(LivingDeathEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getSource().getEntity() instanceof LivingEntity attacker ? attacker : null));
        }
        Marks.getCap(e.getEntity()).clearMarks();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dodgE(DodgeEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void dodge(DodgeEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void drops(LivingDropsEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (e.getEntity() != null && !e.getEntity().isEffectiveAi()) return;
        if (e.getSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void drops(EnchantedEntityLootEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (e.getEntity() != null && !e.getEntity().isEffectiveAi()) return;
        if (e.getDamageSource() == null) return;
        if (e.getDamageSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dropse(LivingDropsEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (e.getEntity() != null && !e.getEntity().isEffectiveAi()) return;
        if (e.getSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dropse(EnchantedEntityLootEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (e.getEntity() != null && !e.getEntity().isEffectiveAi()) return;
        if (e.getDamageSource() == null) return;
        if (e.getDamageSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void exp(LivingExperienceDropEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (e.getEntity() == null || !e.getEntity().isEffectiveAi()) return;
        if (e.getAttackingPlayer() == null) return;
        ISkillCapability isc = CasterData.getCap(e.getAttackingPlayer());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getAttackingPlayer(), e, d.getState(), d, e.getEntity()));
        }
        isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttackingPlayer()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void exp(DamageRetconEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (e.getEntity() == null || !e.getEntity().isEffectiveAi()) return;
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getTarget()));
        }
        if (e.getTarget() == null) return;
        isc = CasterData.getCap(e.getTarget());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getTarget(), e, d.getState(), d, e.getEntity()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void expe(LivingExperienceDropEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (e.getEntity() == null || !e.getEntity().isEffectiveAi()) return;
        if (e.getAttackingPlayer() == null) return;
        ISkillCapability isc = CasterData.getCap(e.getAttackingPlayer());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getAttackingPlayer(), e, d.getState(), d, e.getEntity()));
        }
        isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttackingPlayer()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void expe(DamageRetconEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (e.getEntity() == null || !e.getEntity().isEffectiveAi()) return;
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getTarget()));
        }
        if (e.getTarget() == null) return;
        isc = CasterData.getCap(e.getTarget());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getTarget(), e, d.getState(), d, e.getEntity()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void expose(ExposeEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getAttacker() != null) {
            LivingEntity attacker = e.getAttacker();
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void exposeD(ExposeAttackEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getAttacker() != null) {
            LivingEntity attacker = e.getAttacker();
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void exposeDS(ExposeAttackEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getAttacker() != null) {
            LivingEntity attacker = e.getAttacker();
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void exposeS(ExposeEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getAttacker() != null) {
            LivingEntity attacker = e.getAttacker();
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void fall(LivingFallEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void falle(LivingFallEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void forceCriT(CriticalHitEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi() || !(e.getTarget() instanceof LivingEntity)) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, (LivingEntity) e.getTarget()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void forceCrit(CriticalHitEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi() || !(e.getTarget() instanceof LivingEntity)) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, (LivingEntity) e.getTarget()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void gainMightFlagS(GainAdrenalineEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        LivingEntity attacker = e.getEntity();
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
        //System.out.println("might "+e.isCanceled());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void gainMightFlags(GainAdrenalineEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        LivingEntity attacker = e.getEntity();
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
        //System.out.println("might "+e.isCanceled());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void healFlagS(LivingHealEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void healFlags(LivingHealEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hurtFlagS(LivingDamageEvent.Pre e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getSource().getEntity() instanceof LivingEntity attacker ? attacker : null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hurtFlags(LivingDamageEvent.Pre e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void jump(LivingEvent.LivingJumpEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void jumpe(LivingEvent.LivingJumpEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void kbFlags(DamageKnockbackEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getDamageSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getDamageSource().getEntity() instanceof LivingEntity attacker ? attacker : null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void kbFlagss(DamageKnockbackEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getDamageSource().getEntity() instanceof LivingEntity attacker) {
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getDamageSource().getEntity() instanceof LivingEntity attacker ? attacker : null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void knockbackFlagS(MeleeKnockbackEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getAttacker() != null) {
            LivingEntity attacker = e.getAttacker();
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void knockbackFlags(MeleeKnockbackEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getAttacker() != null) {
            LivingEntity attacker = e.getAttacker();
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void luckFlagH(LuckEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void luckFlagL(LuckEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void mightFlagS(AttackAdrenalineEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getAttacker());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getAttacker(), e, d.getState(), d, e.getEntity()));
        }
        //System.out.println("might "+e.isCanceled());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void mightFlags(AttackAdrenalineEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getAttacker());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getAttacker(), e, d.getState(), d, e.getEntity()));
        }
        //System.out.println("might "+e.isCanceled());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void parryFlagS(MeleePostureEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getAttacker() != null) {
            LivingEntity attacker = e.getAttacker();
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void parryFlagS(ProjectileDefendEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void parryFlags(MeleePostureEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getAttacker() != null) {
            LivingEntity attacker = e.getAttacker();
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void parryFlags(ProjectileDefendEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void postureFlagS(GainPostureEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void postureFlags(GainPostureEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void projectileImpacT(ProjectileImpactEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (e.getEntity().level().isClientSide) return;
        Projectile proj = e.getProjectile();
        LivingEntity theShooter;
        LivingEntity theTarget;

        //effectively final grab
        if (proj != null && proj.getOwner() instanceof LivingEntity shot) {
            theShooter = shot;
        } else {
            theShooter = null;
        }
        if (e.getRayTraceResult() instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity hit) {
            theTarget = hit;
        } else {
            theTarget = null;
        }

        if (theShooter != null) {
            ISkillCapability isc = CasterData.getCap(theShooter);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(theShooter, e, d.getState(), d, theTarget));
            }
        }
        if (theTarget != null) {
            ISkillCapability isc = CasterData.getCap(theTarget);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(theTarget, e, d.getState(), d, theShooter));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void projectileImpact(ProjectileImpactEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (e.getEntity().level().isClientSide) return;
        Projectile proj = e.getProjectile();
        LivingEntity theShooter;
        LivingEntity theTarget;

        //effectively final grab
        if (proj != null && proj.getOwner() instanceof LivingEntity shot) {
            theShooter = shot;
        } else {
            theShooter = null;
        }
        if (e.getRayTraceResult() instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity hit) {
            theTarget = hit;
        } else {
            theTarget = null;
        }

        if (theShooter != null) {
            ISkillCapability isc = CasterData.getCap(theShooter);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(theShooter, e, d.getState(), d, theTarget));
            }
        }
        if (theTarget != null) {
            ISkillCapability isc = CasterData.getCap(theTarget);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(theTarget, e, d.getState(), d, theShooter));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void resourcE(SkillResourceEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        if (!e.getEntity().isEffectiveAi()) return;
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getEntity()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void resource(SkillResourceEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        final ISkillCapability cap = CasterData.getCap(e.getEntity());
        if (!e.getEntity().isEffectiveAi()) return;
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getEntity()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void sleep(PlayerWakeUpEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        boolean flag = !e.wakeImmediately() && (!e.updateLevel() || e.getEntity().level().isDay());
        if ((flag || ResourceConfig.sleepingHealsDecay == ResourceConfig.ThirdOption.FORCED) && e.getEntity().isEffectiveAi()) {
//            if (ResourceConfig.sleepingHealsDecay != ResourceConfig.ThirdOption.FALSE) {
//                final ICombatCapability cap = CombatData.getCap(e.getPlayer());
//                float res = cap.getResolve() + 1;
//                cap.addFatigue(-res * cap.getTrueMaxPosture() / 10);
//                cap.addBurnout(-res * cap.getTrueMaxSpirit() / 10);
//                cap.addWounding(-res * GeneralUtils.getActualHealth(e.getPlayer()) / 10);
//                cap.setResolve(0);
//            }
            ISkillCapability isc = CasterData.getCap(e.getEntity());
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                if (s != null) {
                    isc.getSkillData(s).ifPresent(a -> a.setDuration(-1));
                    isc.changeSkillState(s, Skill.STATE.INACTIVE);
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void stabberY(EntityAwarenessEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (e.getAttacker() == null) return;
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getAttacker());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getAttacker(), e, d.getState(), d, e.getEntity()));
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void stabbery(EntityAwarenessEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (e.getAttacker() == null) return;
        if (!e.getEntity().isEffectiveAi()) return;
        final ISkillCapability cap = CasterData.getCap(e.getAttacker());
        for (Skill s : cap.getEquippedSkillsAndStyle()) {
            cap.getSkillData(s).ifPresent(d -> s.onProc(e.getAttacker(), e, d.getState(), d, e.getEntity()));
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void staggerFlagS(StunEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getAttacker() != null) {
            LivingEntity attacker = e.getAttacker();
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void staggerFlags(StunEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        if (!e.getEntity().isEffectiveAi()) return;
        if (e.getAttacker() != null) {
            LivingEntity attacker = e.getAttacker();
            ISkillCapability isc = CasterData.getCap(attacker);
            for (Skill s : isc.getEquippedSkillsAndStyle()) {
                isc.getSkillData(s).ifPresent(d -> s.onProc(attacker, e, d.getState(), d, e.getEntity()));
            }
        }
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, e.getAttacker()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sweep(BasicSweepEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void sweepe(BasicSweepEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void use(LivingEntityUseItemEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void uses(LivingEntityUseItemEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sweepPre(PlayInteractionEvent e) {
        Skill.currentPhase.set(EventPriority.HIGHEST);
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void sweepPost(PlayInteractionEvent e) {
        Skill.currentPhase.set(EventPriority.LOWEST);
        ISkillCapability isc = CasterData.getCap(e.getEntity());
        for (Skill s : isc.getEquippedSkillsAndStyle()) {
            isc.getSkillData(s).ifPresent(d -> s.onProc(e.getEntity(), e, d.getState(), d, null));
        }
    }
}
