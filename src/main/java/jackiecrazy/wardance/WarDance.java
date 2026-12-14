package jackiecrazy.wardance;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.footwork.capability.stylish.StylishData;
import jackiecrazy.footwork.client.render.ItemEntityRenderer;
import jackiecrazy.footwork.move.motionframe.HitEffects;
import jackiecrazy.wardance.advancement.WarAdvancements;
import jackiecrazy.wardance.api.WarAttributes;
import jackiecrazy.wardance.capability.aerial.AerialModeData;
import jackiecrazy.wardance.capability.charging.ChargingData;
import jackiecrazy.wardance.capability.flyingweapon.FlyingWeaponData;
import jackiecrazy.wardance.capability.permission.PermissionData;
import jackiecrazy.wardance.capability.quiver.QuiverData;
import jackiecrazy.wardance.capability.resources.CombatDataOverride;
import jackiecrazy.wardance.capability.skill.CasterData;
import jackiecrazy.wardance.capability.status.Marks;
import jackiecrazy.wardance.capability.stylish.StyleDataOverride;
import jackiecrazy.wardance.client.WarCustomItemRender;
import jackiecrazy.wardance.client.hud.*;
import jackiecrazy.wardance.client.render.CoinEntityRenderer;
import jackiecrazy.wardance.client.render.GrappleRenderer;
import jackiecrazy.wardance.client.render.PortalRenderer;
import jackiecrazy.wardance.client.screen.ponder.QuiverScreen;
import jackiecrazy.wardance.client.screen.ponder.StudyTheBladeScreen;
import jackiecrazy.wardance.command.CategoryArgument;
import jackiecrazy.wardance.command.SkillArgument;
import jackiecrazy.wardance.command.WarDanceCommand;
import jackiecrazy.wardance.compat.ElenaiCompat;
import jackiecrazy.wardance.compat.WarCompat;
import jackiecrazy.wardance.config.*;
import jackiecrazy.wardance.config.weapon.BCBackupProvider;
import jackiecrazy.wardance.config.weapon.TwohandingStats;
import jackiecrazy.wardance.config.weapon.WeaponStats;
import jackiecrazy.wardance.loot.ScrollLootModifier;
import jackiecrazy.wardance.move.actions.WarActionsRegistry;
import jackiecrazy.wardance.move.conditions.WarConditionsRegistry;
import jackiecrazy.wardance.networking.CombatChannel;
import jackiecrazy.wardance.registries.*;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Random;

@Mod(WarDance.MODID)
public class WarDance {
    public static final String MODID = "wardance";
    public static final Random rand = new Random();
    public static final Logger LOGGER = LogManager.getLogger();

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);

    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WARTAB = TABS.register("scrolls", () -> CreativeModeTab.builder().icon(() -> new ItemStack(WarItems.SCROLL.get())).title(Component.translatable("itemGroup.wardance.scrolls")).build());
    private static final DeferredRegister<ArgumentTypeInfo<?, ?>> COMMAND_ARGUMENT_TYPES = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, MODID);
    private static final DeferredHolder<ArgumentTypeInfo<?, ?>, SingletonArgumentInfo<SkillArgument>> WARDANCE_COMMAND_SKI_ARGUMENT_TYPE = COMMAND_ARGUMENT_TYPES.register("war_skills", () -> ArgumentTypeInfos.registerByClass(SkillArgument.class, SingletonArgumentInfo.contextFree(SkillArgument::skill)));
    private static final DeferredHolder<ArgumentTypeInfo<?, ?>, SingletonArgumentInfo<CategoryArgument>> WARDANCE_COMMAND_CAT_ARGUMENT_TYPE = COMMAND_ARGUMENT_TYPES.register("war_categories", () -> ArgumentTypeInfos.registerByClass(CategoryArgument.class, SingletonArgumentInfo.contextFree(CategoryArgument::color)));
    public static int lastReport = 0;

    public WarDance(IEventBus bus, ModContainer modContainer) {
        //register extra hit effects
        HitEffects.HitEffectRegistry.register((effect, hitter, target, hand, stack) -> {
            int stall = 0;
            try {
                java.lang.reflect.Field f = HitEffects.class.getDeclaredField("stall");
                f.setAccessible(true);
                stall = f.getInt(effect);
            } catch (Exception ignored) {
            }
            if (stall != 0) {
                AerialModeData.getCap(target).setStallFrames(stall);
            }
        });

        bus.addListener(this::setup);
        bus.addListener(this::caps);
        bus.addListener(CombatChannel::register);
        bus.addListener(this::enqueueIMC);
        bus.addListener(this::processIMC);
        bus.addListener(this::doClientStuff);
        bus.addListener(this::gui);
        bus.addListener(this::registerMenuScreens);
        bus.addListener(this::registerClientExtensions);
        bus.addListener(this::attribute);
        bus.addListener(this::onEntityAttributeCreation);

        NeoForge.EVENT_BUS.register(this);
        FMLPaths.getOrCreateGameRelativePath(FMLPaths.CONFIGDIR.get().resolve(MODID));
        modContainer.registerConfig(ModConfig.Type.COMMON, GeneralConfig.CONFIG_SPEC, MODID + "/general.toml");
        modContainer.registerConfig(ModConfig.Type.COMMON, StealthConfig.CONFIG_SPEC, MODID + "/stealth.toml");
        modContainer.registerConfig(ModConfig.Type.COMMON, CombatConfig.CONFIG_SPEC, MODID + "/combat.toml");
        modContainer.registerConfig(ModConfig.Type.COMMON, LootConfig.CONFIG_SPEC, MODID + "/loot.toml");
        modContainer.registerConfig(ModConfig.Type.COMMON, SkillConfig.CONFIG_SPEC, MODID + "/skill.toml");
        modContainer.registerConfig(ModConfig.Type.COMMON, ResourceConfig.CONFIG_SPEC, MODID + "/resources.toml");
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.CONFIG_SPEC, MODID + "/client.toml");

        // Ensure all attachment holders are statically initialized before registering ATTACHMENTS
        CombatDataOverride.ATTACHMENT.getId();
        StyleDataOverride.ATTACHMENT.getId();
        AerialModeData.ATTACHMENT.getId();
        ChargingData.ATTACHMENT.getId();
        FlyingWeaponData.ATTACHMENT.getId();
        PermissionData.ATTACHMENT.getId();
        QuiverData.ATTACHMENT.getId();
        CasterData.ATTACHMENT.getId();
        Marks.ATTACHMENT.getId();
        ATTACHMENTS.register(bus);

        WarSerializers.DEF_REG.register(bus);
        WarAttributes.ATTRIBUTES.register(bus);
        WarSkills.SKILLS.register(bus);
        WarEntities.ENTITIES.register(bus);
        WarItems.ITEMS.register(bus);
        WarContainers.MENUS.register(bus);
        WarActionsRegistry.ACTIONS.register(bus);
        WarConditionsRegistry.CONDITIONS.register(bus);
        WarSounds.SOUND_EVENTS.register(bus);
        WarAdvancements.TRIGGERS.register(bus);
        ScrollLootModifier.LOOT_MODIFIERS.register(bus);
        TABS.register(bus);
        COMMAND_ARGUMENT_TYPES.register(bus);
        NeoForge.EVENT_BUS.addListener(this::commands);
    }

    private void setup(final FMLCommonSetupEvent event) {
    }

    private void doClientStuff(final FMLClientSetupEvent event) {
        ClientConfig.bake();
        EntityRenderers.register(WarEntities.WEAPON.get(), ItemEntityRenderer::new);
        EntityRenderers.register(WarEntities.GRAPPLE.get(), GrappleRenderer::new);
        EntityRenderers.register(WarEntities.FLYING_BLOCK.get(), ItemEntityRenderer::new);
        EntityRenderers.register(WarEntities.BASEBALL.get(), ItemEntityRenderer::new);
        EntityRenderers.register(WarEntities.GRENADE.get(), ItemEntityRenderer::new);
        EntityRenderers.register(WarEntities.THROWN_WEAPON.get(), ItemEntityRenderer::new);
        EntityRenderers.register(WarEntities.WIND_BLADE.get(), ItemEntityRenderer::new);
        EntityRenderers.register(WarEntities.TIMBER.get(), ItemEntityRenderer::new);
        EntityRenderers.register(WarEntities.ASURA.get(), ItemEntityRenderer::new);
        EntityRenderers.register(WarEntities.BABYLON.get(), PortalRenderer::new);
        EntityRenderers.register(WarEntities.EXCALIBUR.get(), ItemEntityRenderer::new);
        EntityRenderers.register(WarEntities.ECHO.get(), ItemEntityRenderer::new);
        EntityRenderers.register(WarEntities.COIN.get(), CoinEntityRenderer::new);
    }

    private void registerMenuScreens(final RegisterMenuScreensEvent event) {
        event.register(WarContainers.QUIVER_MENU.get(), QuiverScreen::new);
        event.register(WarContainers.WEEB_MENU.get(), StudyTheBladeScreen::new);
    }

    private void registerClientExtensions(final RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return WarCustomItemRender.INSTANCE;
            }
        }, WarItems.DUMMY.get());
    }

    private void attribute(EntityAttributeModificationEvent e) {
        List<DeferredHolder<Attribute, Attribute>> forEveryone = List.of(WarAttributes.MAX_POSTURE, WarAttributes.COMPOSURE, WarAttributes.KNOCK_TIME);
        for (EntityType<? extends LivingEntity> type : e.getTypes()) {
            for (DeferredHolder<Attribute, ? extends Attribute> a : WarAttributes.ATTRIBUTES.getEntries())
                e.add(type, a);
        }
        for (DeferredHolder<Attribute, ? extends Attribute> a : WarAttributes.ATTRIBUTES.getEntries())
            if (!forEveryone.contains(a))
                e.add(EntityType.PLAYER, a);
    }

    private void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
    }

    @SubscribeEvent
    public void onJsonListener(AddReloadListenerEvent event) {
        BCBackupProvider.register(event);
        WeaponStats.register(event);
        TwohandingStats.register(event);
        MobSpecs.register(event);
    }

    private void gui(final RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, ResourceLocation.fromNamespaceAndPath(MODID, "offhandcd"), new OffhandCooldownDisplay());
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(MODID, "pwdresources"), new ResourceDisplay());
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(MODID, "pwdskills"), new SkillCoolDisplay());
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(MODID, "pwdmarks"), new MarkDisplay());
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(MODID, "pwdthrowingquiver"), new QuiverDisplay());
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(MODID, "pwdeath"), new DeathDoorDisplay());
    }

    private void caps(final RegisterCapabilitiesEvent event) {
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            event.registerEntity(CombatData.CAP, type, (entity, ctx) -> {
                if (entity instanceof LivingEntity) {
                    return entity.getData(CombatDataOverride.ATTACHMENT);
                }
                return null;
            });
            event.registerEntity(StylishData.CAP, type, (entity, ctx) -> {
                if (entity instanceof LivingEntity) {
                    return entity.getData(StyleDataOverride.ATTACHMENT);
                }
                return null;
            });
        }
    }

    private void enqueueIMC(final InterModEnqueueEvent event) {
    }

    private void processIMC(final InterModProcessEvent event) {
        WarCompat.checkCompatStatus();
        if (WarCompat.elenaiDodge) NeoForge.EVENT_BUS.register(ElenaiCompat.class);
        BuiltInRegistries.ENTITY_TYPE.entrySet().stream().filter(ent -> ent.getValue().getCategory() != MobCategory.MISC).forEach(a -> System.out.println(a.getKey().location()));
    }

    private void commands(final RegisterCommandsEvent event) {
        WarDanceCommand.register(event.getDispatcher());
    }
}
