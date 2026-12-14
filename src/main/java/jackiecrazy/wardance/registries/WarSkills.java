package jackiecrazy.wardance.registries;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.SkillColors;
import jackiecrazy.wardance.skill.bursts.*;
import jackiecrazy.wardance.skill.coupdegrace.BiteTheDust;
import jackiecrazy.wardance.skill.coupdegrace.CoupDeGrace;
import jackiecrazy.wardance.skill.coupdegrace.ShieldCrush;
import jackiecrazy.wardance.skill.crownchampion.CrownChampion;
import jackiecrazy.wardance.skill.descend.PhantomDive;
import jackiecrazy.wardance.skill.feint.Feint;
import jackiecrazy.wardance.skill.feint.Taunt;
import jackiecrazy.wardance.skill.fiveelementfist.*;
import jackiecrazy.wardance.skill.grapple.*;
import jackiecrazy.wardance.skill.heavyblow.HeavyBlow;
import jackiecrazy.wardance.skill.heavyblow.Momentum;
import jackiecrazy.wardance.skill.heavyblow.Silencer;
import jackiecrazy.wardance.skill.heavyblow.Stagger;
import jackiecrazy.wardance.skill.hex.Hex;
import jackiecrazy.wardance.skill.hex.ItchyCurse;
import jackiecrazy.wardance.skill.hex.Petrify;
import jackiecrazy.wardance.skill.ironguard.*;
import jackiecrazy.wardance.skill.judgment.ViralDecay;
import jackiecrazy.wardance.skill.kick.*;
import jackiecrazy.wardance.skill.mementomori.*;
import jackiecrazy.wardance.skill.misc.*;
import jackiecrazy.wardance.skill.projectile.Countershot;
import jackiecrazy.wardance.skill.projectile.Ripper;
import jackiecrazy.wardance.skill.regenspirit.*;
import jackiecrazy.wardance.skill.shieldbash.Pummel;
import jackiecrazy.wardance.skill.styles.five.Sifu;
import jackiecrazy.wardance.skill.styles.three.*;
import jackiecrazy.wardance.skill.styles.two.*;
import jackiecrazy.wardance.utils.WarColors;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.awt.*;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public class WarSkills {

    public static final ResourceLocation REGISTRY_NAME = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "skills");
    public static final ResourceKey<Registry<Skill>> REGISTRY_KEY = ResourceKey.createRegistryKey(REGISTRY_NAME);
    public static final DeferredRegister<Skill> SKILLS = DeferredRegister.create(REGISTRY_KEY, WarDance.MODID);
    public static final Registry<Skill> REGISTRY = SKILLS.makeRegistry(builder -> builder.sync(true));
    public static Supplier<Registry<Skill>> SUPPLIER = () -> REGISTRY;

    //===========================================================================================================//
    //                                                      Styles
    //===========================================================================================================//
    //public static final DeferredHolder<Skill, Skill> SURVIVOR = SKILLS.register("survivor", ()->new Survivor().setChallenge());
    //public static final DeferredHolder<Skill, Skill> REJUVENATE = SKILLS.register("rejuvenate", () -> new WarCry().setCategory(SkillColors.white));
    public static final DeferredHolder<Skill, Skill> DEMON_HUNTER = SKILLS.register("demon_hunter", () -> new DemonHunter().setColor(Color.CYAN).setChallenge());
    public static final DeferredHolder<Skill, Skill> TABULA_RASA = SKILLS.register("tabula_rasa", () -> new TabulaRasa().setColor(Color.WHITE));
    public static final DeferredHolder<Skill, Skill> BOULDER_BRACE = SKILLS.register("boulder_brace", () -> new BoulderBrace().setColor(WarColors.DARK_GREEN));
    public static final DeferredHolder<Skill, Skill> WIND_SCAR = SKILLS.register("wind_scar", () -> new WindScar().setColor(Color.CYAN));
    public static final DeferredHolder<Skill, Skill> FLAME_DANCE = SKILLS.register("flame_dance", () -> new FlameDance().setColor(Color.ORANGE).setChallenge());
    public static final DeferredHolder<Skill, Skill> FROST_FANG = SKILLS.register("frost_fang", () -> new FrostFang().setColor(Color.LIGHT_GRAY));
    public static final DeferredHolder<Skill, Skill> TIMBERFALL = SKILLS.register("timberfall", () -> new Timberfall().setColor(Color.RED));
    public static final DeferredHolder<Skill, Skill> PESTILENT_EDGE = SKILLS.register("pestilent_edge", () -> new PestilentEdge().setColor(WarColors.VIOLET));
    //public static final DeferredHolder<Skill, Skill> DOPPELSOLDNER = SKILLS.register("doppelsoldner", () -> new Doppelsoldner());
    //public static final DeferredHolder<Skill, Skill> GOLD_RUSH = SKILLS.register("gold_rush", () -> new GoldRush().setColor(WarColors.GOLD));
    //public static final DeferredHolder<Skill, Skill> UNYIELDING_SPIRIT = SKILLS.register("unyielding_spirit", () -> new UnyieldingSpirit().setColor(WarColors.DARK_GREEN));
    public static final DeferredHolder<Skill, Skill> DIONYSUS_WALK = SKILLS.register("walk_of_dionysus", () -> new WalkOfDionysus());
    //public static final DeferredHolder<Skill, Skill> BLOOD_TAX = SKILLS.register("blood_tax", () -> new BloodTax());
    //public static final DeferredHolder<Skill, Skill> UNSTABLE_SPIRIT = SKILLS.register("unstable_spirit", () -> new UnstableSpirit());
    //public static final DeferredHolder<Skill, Skill> GAMBLERS_WHIMSY = SKILLS.register("gamblers_whimsy", () -> new GamblersWhimsy().setChallenge());
    public static final DeferredHolder<Skill, Skill> SIFU = SKILLS.register("sifu", () -> new Sifu());


    //===========================================================================================================//
    //                                                      Skills
    //===========================================================================================================//
    //I tried many times, I really did, but healing is so far outside my hierarchy that I can't control it.
    //public static final DeferredHolder<Skill, Skill> AMPUTATION = SKILLS.register("amputation", ()-> new  Judgment().setCategory(SkillColors.));
    //public static final DeferredHolder<Skill, Skill> BACK_AND_FORTH = SKILLS.register("back_and_forth", () -> new Morale().setCategory(SkillColors.white));
    //public static final DeferredHolder<Skill, Skill> BLACK_MARK = SKILLS.register("black_mark", () -> new Hex().setCategory(SkillColors.purple));
    //public static final DeferredHolder<Skill, Skill> BRUTALIZE = SKILLS.register("brutalize", ()-> new  Brutalize().setCategory(SkillColors.));
    //public static final DeferredHolder<Skill, Skill> CAPRICIOUS_STRIKE = SKILLS.register("capricious_strike", () -> new Feint().setCategory(SkillColors.orange));
    //public static final DeferredHolder<Skill, Skill> CROWD_PLEASER = SKILLS.register("combo_breaker", ()-> new  ComboBreaker().setCategory(SkillColors.));
    //public static final DeferredHolder<Skill, Skill> ELEMENTAL_MIGHT = SKILLS.register("elemental_might", () -> new CrownChampion.ElementalMight().setCategory(SkillColors.purple));
    //public static final DeferredHolder<Skill, Skill> FEVER_DREAM = SKILLS.register("fever_dream", ()-> new  FeverDream().setCategory(SkillColors.));
    //public static final DeferredHolder<Skill, Skill> HEAL_SHOCK = SKILLS.register("heal_shock", () -> new MementoMori.HealShock().setCategory(SkillColors.cyan));
    //public static final DeferredHolder<Skill, Skill> HIDDEN_MIGHT = SKILLS.register("hidden_might", () -> new CrownChampion.HiddenMight().setCategory(SkillColors.gray));
    //public static final DeferredHolder<Skill, Skill> LICHTENBERG_SCAR = SKILLS.register("lichtenberg_scar", ()-> new  LichtenbergScar().setCategory(SkillColors.));
    //public static final DeferredHolder<Skill, Skill> POISE = SKILLS.register("poise", () -> new Poise().setCategory(SkillColors.green));
    //public static final DeferredHolder<Skill, Skill> RECOVERY = SKILLS.register("recovery", () -> new Recovery().setCategory(SkillColors.green));
    //public static final DeferredHolder<Skill, Skill> REVERSAL = SKILLS.register("reverse_grip", () -> new Grapple.ReverseGrip().setCategory(SkillColors.gray));
    //public static final DeferredHolder<Skill, Skill> RUPTURE = SKILLS.register("rupture", () -> new CoupDeGrace.Rupture().setCategory(SkillColors.cyan));
    //public static final DeferredHolder<Skill, Skill> SCORPION_STING = SKILLS.register("scorpion_sting", () -> new Feint.ScorpionSting().setCategory(SkillColors.purple));
    //public static final DeferredHolder<Skill, Skill> SPEED_DEMON = SKILLS.register("speed_demon", () -> new SpeedDemon().setCategory(SkillColors.gray));
    //public static final DeferredHolder<Skill, Skill> WEAPON_THROW = SKILLS.register("weapon_throw", ()-> new  HeavyBlow().setCategory(SkillColors.));


    public static final DeferredHolder<Skill, Skill> AFTERIMAGE = SKILLS.register("afterimage", () -> new Afterimage().setCategory(SkillColors.gray));
    //public static final DeferredHolder<Skill, Skill> APATHY = SKILLS.register("apathy", () -> new Apathy().setCategory(SkillColors.white).setChallenge());
    public static final DeferredHolder<Skill, Skill> ARCHERS_PARADOX = SKILLS.register("archers_paradox", () -> new ArchersParadox().setCategory(SkillColors.cyan));
    //public static final DeferredHolder<Skill, Skill> ARM_LOCK = SKILLS.register("lockdown", () -> new Lockdown().setCategory(SkillColors.green).setChallenge());
    public static final DeferredHolder<Skill, Skill> BACKFLIP = SKILLS.register("backflip", () -> new Kick.Backflip().setCategory(SkillColors.gray).setChallenge());
    public static final DeferredHolder<Skill, Skill> ACROBATICS = SKILLS.register("acrobatics", () -> new Acrobatics().setCategory(SkillColors.cyan));
    public static final DeferredHolder<Skill, Skill> ASURA = SKILLS.register("asuras_wrath", () -> new Asura().setCategory(SkillColors.red).setChallenge());
    public static final DeferredHolder<Skill, Skill> BABYLON = SKILLS.register("mirage_treasury", () -> new Babylon().setCategory(SkillColors.cyan));
    public static final DeferredHolder<Skill, Skill> RISING_VENGEANCE = SKILLS.register("rising_vengeance", () -> new RisingVengeance().setCategory(SkillColors.white));
    public static final DeferredHolder<Skill, Skill> BLOODLUST = SKILLS.register("bloodlust", () -> new MementoMori().setCategory(SkillColors.white));
    public static final DeferredHolder<Skill, Skill> CONFIDENCE = SKILLS.register("confidence", () -> new Confidence().setCategory(SkillColors.green));
    ///public static final DeferredHolder<Skill, Skill> CROWN_CHAMPION = SKILLS.register("crown_champion", () -> new CrownChampion().setCategory(SkillColors.white));
    public static final DeferredHolder<Skill, Skill> CURSED_PALMS = SKILLS.register("cursed_palms", () -> new Throw.CursedPalms().setCategory(SkillColors.purple).setChallenge());
    public static final DeferredHolder<Skill, Skill> CURSE_OF_ECHOES = SKILLS.register("curse_of_echoes", () -> new Hex.CurseOfEchoes().setCategory(SkillColors.purple));
    public static final DeferredHolder<Skill, Skill> CURSE_OF_MISFORTUNE = SKILLS.register("curse_of_misfortune", () -> new Hex().setCategory(SkillColors.purple));
    //public static final DeferredHolder<Skill, Skill> DANSE_MACABRE = SKILLS.register("danse_macabre", () -> new CoupDeGrace.DanseMacabre().setCategory(SkillColors.gray));
//    public static final DeferredHolder<Skill, Skill> DECAPITATE = SKILLS.register("decapitate", () -> new CoupDeGrace().setCategory(SkillColors.gold));
    public static final DeferredHolder<Skill, Skill> EARTHEN_SWEEP = SKILLS.register("earthen_sweep", () -> new EarthenSweep().setCategory(SkillColors.green));
    public static final DeferredHolder<Skill, Skill> FATAL_CADENCE = SKILLS.register("fatal_cadence", () -> new FatalCadence().setCategory(SkillColors.white));
    public static final DeferredHolder<Skill, Skill> FIERY_LUNGE = SKILLS.register("fiery_lunge", () -> new FieryLunge().setCategory(SkillColors.red));
    //public static final DeferredHolder<Skill, Skill> FLURRY = SKILLS.register("flurry", () -> new Flurry().setCategory(SkillColors.azure));
    public static final DeferredHolder<Skill, Skill> JACKPOT = SKILLS.register("jackpot_marksman", () -> new JackpotMarksman().setCategory(SkillColors.gold));
    public static final DeferredHolder<Skill, Skill> IRON_WALTZ = SKILLS.register("iron_pirouette", () -> new IronWaltz().setCategory(SkillColors.azure));
    public static final DeferredHolder<Skill, Skill> TIME_STOP = SKILLS.register("time_stop", () -> new TimeStop().setCategory(SkillColors.gray));
    public static final DeferredHolder<Skill, Skill> FOLLOWUP = SKILLS.register("followup", () -> new Feint().setCategory(SkillColors.white));
    //public static final DeferredHolder<Skill, Skill> FOOT_SLAM = SKILLS.register("foot_slam", () -> new ShieldBash.FootSlam().setCategory(SkillColors.gray));
    ///public static final DeferredHolder<Skill, Skill> FRENZY = SKILLS.register("frenzy", () -> new CoupDeGrace.Frenzy().setCategory(SkillColors.azure));
    public static final DeferredHolder<Skill, Skill> SALT_THE_WOUND = SKILLS.register("salt_the_wound", () -> new SaltTheWound().setCategory(SkillColors.purple));
    public static final DeferredHolder<Skill, Skill> GANGRENE = SKILLS.register("gangrene", () -> new Hex.Gangrene().flagConsumer().setCategory(SkillColors.purple));
    public static final DeferredHolder<Skill, Skill> IRON_CHOP = SKILLS.register("iron_chop", () -> new IronChop().setCategory(SkillColors.gray));
    public static final DeferredHolder<Skill, Skill> ITCHY_CURSE = SKILLS.register("itchy_curse", () -> new ItchyCurse().setCategory(SkillColors.purple));
    public static final DeferredHolder<Skill, Skill> LADY_LUCK = SKILLS.register("lady_luck", () -> new LadyLuck().setCategory(SkillColors.gold));
    public static final DeferredHolder<Skill, Skill> LEVERAGE = SKILLS.register("leverage", () -> new HeavyBlow.Leverage().setCategory(SkillColors.cyan).setChallenge());
    public static final DeferredHolder<Skill, Skill> MIKIRI = SKILLS.register("mikiri", () -> new Mikiri().setCategory(SkillColors.azure));
    public static final DeferredHolder<Skill, Skill> MOMENTUM = SKILLS.register("momentum", () -> new Momentum().setCategory(SkillColors.azure));
    public static final DeferredHolder<Skill, Skill> MONTANTE = SKILLS.register("montante", () -> new Montante().setCategory(SkillColors.green));
    public static final DeferredHolder<Skill, Skill> NATURAL_SPRINTER = SKILLS.register("natural_sprinter", () -> new NaturalSprinter().setCategory(SkillColors.red));
    public static final DeferredHolder<Skill, Skill> NECROSIS = SKILLS.register("necrosis", () -> new Necrosis().setCategory(SkillColors.purple).setChallenge());
//    public static final DeferredHolder<Skill, Skill> OVERBEAR = SKILLS.register("overbear", () -> new Overbear().setCategory(SkillColors.red));
    public static final DeferredHolder<Skill, Skill> OVERPOWER = SKILLS.register("overpower", () -> new Overpower().flagConsumer().setCategory(SkillColors.red));
    public static final DeferredHolder<Skill, Skill> PETRIFY = SKILLS.register("petrify", () -> new Petrify().flagConsumer().setCategory(SkillColors.purple));
    public static final DeferredHolder<Skill, Skill> PHANTOM_DIVE = SKILLS.register("phantom_dive", () -> new PhantomDive().setCategory(SkillColors.gray).setChallenge());
    public static final DeferredHolder<Skill, Skill> POUND_OF_FLESH = SKILLS.register("pound_of_flesh", () -> new PoundOfFlesh().setCategory(SkillColors.red));
    //public static final DeferredHolder<Skill, Skill> PRIDEFUL_MIGHT = SKILLS.register("prideful_might", () -> new CrownChampion.PridefulMight().setCategory(SkillColors.gold).setChallenge());
    public static final DeferredHolder<Skill, Skill> PUMMEL = SKILLS.register("pummel", () -> new Pummel().setCategory(SkillColors.white).setChallenge());
    public static final DeferredHolder<Skill, Skill> QUICKSWITCH = SKILLS.register("sleight_of_hand", () -> new Switchup().setCategory(SkillColors.azure));
    public static final DeferredHolder<Skill, Skill> RAPID_CLOTTING = SKILLS.register("rapid_clotting", () -> new MementoMori.RapidClotting().setCategory(SkillColors.green));
    public static final DeferredHolder<Skill, Skill> REAPING = SKILLS.register("reaping", () -> new CoupDeGrace.ReapersLaugh().setCategory(SkillColors.red));
    public static final DeferredHolder<Skill, Skill> REINVIGORATE = SKILLS.register("bite_the_dust", () -> new BiteTheDust().setCategory(SkillColors.green).setChallenge());
    //public static final DeferredHolder<Skill, Skill> RETURN_TO_SENDER = SKILLS.register("return_to_sender", () -> new ReturnToSender().setCategory(SkillColors.white));
    //public static final DeferredHolder<Skill, Skill> RIM_PUNCH = SKILLS.register("rim_punch", () -> new ShieldBash.RimPunch().setCategory(SkillColors.cyan));
    public static final DeferredHolder<Skill, Skill> SABATON_SMASH = SKILLS.register("sabaton_smash", () -> new SabatonSmash().setCategory(SkillColors.red).setChallenge());
    public static final DeferredHolder<Skill, Skill> SELFISH_MASCOT = SKILLS.register("selfish_mascot", () -> new SelfishMascot().setCategory(SkillColors.gold).setChallenge());
    public static final DeferredHolder<Skill, Skill> SHADOWLESS_KICK = SKILLS.register("shadowless_kick", () -> new ShadowlessKick().setCategory(SkillColors.azure).setChallenge());
    public static final DeferredHolder<Skill, Skill> SHADOW_DIVE = SKILLS.register("shadow_dive", () -> new ShadowDive().setCategory(SkillColors.gray));
    public static final DeferredHolder<Skill, Skill> SHIELD_CRUSH = SKILLS.register("shield_crush", () -> new ShieldCrush().setCategory(SkillColors.green));
    public static final DeferredHolder<Skill, Skill> SILENCER = SKILLS.register("silencer", () -> new Silencer().setCategory(SkillColors.gray));
    public static final DeferredHolder<Skill, Skill> SMIRKING_SHADOW = SKILLS.register("smirking_shadow", () -> new Feint.SmirkingShadow().setCategory(SkillColors.gray));
    public static final DeferredHolder<Skill, Skill> SPIRIT_RESONANCE = SKILLS.register("spirit_resonance", () -> new Feint.SpiritResonance().setCategory(SkillColors.azure));
    public static final DeferredHolder<Skill, Skill> STAGGER = SKILLS.register("stagger", () -> new Stagger().setCategory(SkillColors.red));
    public static final DeferredHolder<Skill, Skill> STATIC_DISCHARGE = SKILLS.register("static_discharge", () -> new MementoMori.StaticDischarge().flagConsumer().setCategory(SkillColors.cyan).setChallenge());
    //public static final DeferredHolder<Skill, Skill> SUBMISSION = SKILLS.register("submission", () -> new Submission().setCategory(SkillColors.green));
    public static final DeferredHolder<Skill, Skill> SUPLEX = SKILLS.register("suplex", () -> new Grapple.Suplex().setCategory(SkillColors.red));
    public static final DeferredHolder<Skill, Skill> PICKPOCKET = SKILLS.register("pickpocket", () -> new Pickpocket().setCategory(SkillColors.gold));
    public static final DeferredHolder<Skill, Skill> TACKLE = SKILLS.register("tackle", () -> new Tackle().setCategory(SkillColors.green));
    public static final DeferredHolder<Skill, Skill> THROW = SKILLS.register("throw", () -> new Throw().setCategory(SkillColors.cyan));
    public static final DeferredHolder<Skill, Skill> TORNADO = SKILLS.register("tornado", () -> new Tornado().setCategory(SkillColors.cyan).setChallenge());
    public static final DeferredHolder<Skill, Skill> TRAMPLE = SKILLS.register("trample", () -> new Trample().setCategory(SkillColors.white).setChallenge());
    public static final DeferredHolder<Skill, Skill> UNRAVEL = SKILLS.register("unravel", () -> new Hex.Unravel().flagConsumer().setCategory(SkillColors.purple));
    public static final DeferredHolder<Skill, Skill> TAUNT = SKILLS.register("taunt", () -> new Taunt().setCategory(SkillColors.green).setChallenge());
    public static final DeferredHolder<Skill, Skill> VENGEFUL_MIGHT = SKILLS.register("vengeful_might", () -> new CrownChampion.VengefulMight().setCategory(SkillColors.green));
    public static final DeferredHolder<Skill, Skill> VIRAL_DECAY = SKILLS.register("viral_decay", () -> new ViralDecay().setCategory(SkillColors.purple));
    public static final DeferredHolder<Skill, Skill> VITAL_STRIKE = SKILLS.register("vital_strike", () -> new HeavyBlow().setCategory(SkillColors.white));
    public static final DeferredHolder<Skill, Skill> WATER_UPPERCUT = SKILLS.register("water_uppercut", () -> new WaterUppercut().setCategory(SkillColors.cyan));
    public static final DeferredHolder<Skill, Skill> WOODEN_JAB = SKILLS.register("wooden_jab", () -> new WoodenJab().setCategory(SkillColors.azure));
    //public static final DeferredHolder<Skill, Skill> WRESTLE = SKILLS.register("wrestle", () -> new Wrestle().setCategory(SkillColors.azure).setChallenge());
    //public static final DeferredHolder<Skill, Skill> LUNGE = SKILLS.register("lunge", () -> new Lunge().setCategory(SkillColors.cyan));
    public static final DeferredHolder<Skill, Skill> POUNCE = SKILLS.register("pounce", () -> new Pounce().setCategory(SkillColors.gray));
    //public static final DeferredHolder<Skill, Skill> WIND_SHOT = SKILLS.register("wind_shot", () -> new WindShot().setCategory(SkillColors.cyan));
    public static final DeferredHolder<Skill, Skill> COUNTERSHOT = SKILLS.register("countershot", () -> new Countershot().setCategory(SkillColors.cyan));
    public static final DeferredHolder<Skill, Skill> RIPPER = SKILLS.register("ripper", () -> new Ripper().setCategory(SkillColors.cyan));
    public static final DeferredHolder<Skill, Skill> SPOILS = SKILLS.register("split_the_spoils", () -> new SplitTheSpoils().setCategory(SkillColors.gold));
    public static final DeferredHolder<Skill, Skill> PLUNDER = SKILLS.register("plunder", () -> new HeavyBlow.Plunder().setCategory(SkillColors.gold));

}
