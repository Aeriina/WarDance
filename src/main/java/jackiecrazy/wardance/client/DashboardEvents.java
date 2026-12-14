package jackiecrazy.wardance.client;
import net.neoforged.neoforge.network.PacketDistributor;

import jackiecrazy.footwork.client.screen.dashboard.PonderingOrb;
import jackiecrazy.footwork.event.DashboardEvent;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.capability.permission.PermissionData;
import jackiecrazy.wardance.client.screen.skill.SkillSelectionScreen;
import jackiecrazy.wardance.networking.CombatChannel;
import jackiecrazy.wardance.networking.meta.ManualizePacket;
import jackiecrazy.wardance.networking.meta.OpenQuiverScreenPacket;
import jackiecrazy.wardance.networking.meta.OpenStudyScreenPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(value = Dist.CLIENT, modid = WarDance.MODID)
public class DashboardEvents {
    private static final ResourceLocation SKILL = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "textures/gui/skill.png");
    private static final ResourceLocation MANUALIZE = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "textures/gui/manualize.png");
    private static final ResourceLocation QUIVER = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "textures/gui/quiver.png");
    private static final ResourceLocation WEEB = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "textures/gui/weeb.png");

    @SubscribeEvent
    public static void add(DashboardEvent e) {
        Player player = e.getPlayer();
        if (player.getMainHandItem().getItem() == Items.WRITTEN_BOOK)
            e.addThought(new PonderingOrb(e.getScreen(), MANUALIZE, a -> {
                if (player.getMainHandItem().getItem() == Items.WRITTEN_BOOK) {
                    PacketDistributor.sendToServer(new ManualizePacket());
                    player.displayClientMessage(Component.translatable("wardance.manualized"), true);
                    Minecraft.getInstance().setScreen(null);
                }
            }, Component.translatable("wardance.dashboard.manualize")));
        if (PermissionData.getCap(player).canSelectSkills()) {
            e.addThought(new PonderingOrb(e.getScreen(), SKILL, a -> e.getScreen().getMinecraft().setScreen(new SkillSelectionScreen()), Component.translatable("wardance.dashboard.skills")));
        }
        e.addThought(new PonderingOrb(e.getScreen(), QUIVER, a-> {
            PacketDistributor.sendToServer(new OpenQuiverScreenPacket());
        }, Component.translatable("wardance.dashboard.quiver")));
        e.addThought(new PonderingOrb(e.getScreen(), WEEB, a-> {
            PacketDistributor.sendToServer(new OpenStudyScreenPacket());
        }, Component.translatable("wardance.dashboard.weeb")));
    }
}
