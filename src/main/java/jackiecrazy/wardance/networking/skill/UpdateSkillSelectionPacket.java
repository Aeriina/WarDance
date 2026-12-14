package jackiecrazy.wardance.networking.skill;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.permission.PermissionData;
import jackiecrazy.wardance.capability.skill.CasterData;
import jackiecrazy.wardance.capability.skill.ISkillCapability;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.styles.SkillStyle;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UpdateSkillSelectionPacket implements CustomPacketPayload {
    public static final Type<UpdateSkillSelectionPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_skill_selection_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateSkillSelectionPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    private static final ResourceLocation DUMMY = ResourceLocation.parse("wardance:thisisadummy");
    private static final Comparator<Skill> comparator = (o1, o2) -> {
        if (o1 == o2 && o2 == null) return 0;
        if (o1 == null || o1.getRegistryName() == null) return -1;
        if (o2 == null || o2.getRegistryName() == null) return 1;
        return o1 == o2 ? 0 : o1.getRegistryName().compareTo(o2.getRegistryName());
    };
    private List<Skill> l;
    private SkillStyle style;

    public UpdateSkillSelectionPacket(SkillStyle style, List<Skill> list) {
        l = list;
        this.style = style;
    }

    public static class Encoder implements BiConsumer<UpdateSkillSelectionPacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateSkillSelectionPacket updateSkillPacket, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeResourceLocation(updateSkillPacket.style == null ? DUMMY : updateSkillPacket.style.getRegistryName());
            packetBuffer.writeInt(updateSkillPacket.l.size());
            for (Skill s : updateSkillPacket.l)
                if (s != null)
                    packetBuffer.writeResourceLocation(s.getRegistryName());
                else packetBuffer.writeResourceLocation(DUMMY);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateSkillSelectionPacket> {

        @Override
        public UpdateSkillSelectionPacket apply(FriendlyByteBuf packetBuffer) {
            SkillStyle ss = SkillStyle.getStyle(packetBuffer.readResourceLocation());
            int size = packetBuffer.readInt();
            List<Skill> read = new ArrayList<>(size);
            for (int a = 0; a < size; a++) {
                read.add(a, Skill.getSkill(packetBuffer.readResourceLocation()));
            }
            return new UpdateSkillSelectionPacket(ss, read);
        }
    }

    public static class Handler implements IPayloadHandler<UpdateSkillSelectionPacket> {

        @Override
        public void handle(UpdateSkillSelectionPacket updateSkillPacket, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();

                //hard no go
                if(!PermissionData.getCap(sender).canSelectSkills()) {
                    return;
                }
                if (sender != null) {
                    final ISkillCapability cap = CasterData.getCap(sender);
                    List<Skill> prev = cap.getEquippedSkills();
                    List<Skill> now = new ArrayList<>(updateSkillPacket.l);
                    prev.sort(comparator);
                    now.sort(comparator);
                    if (!prev.equals(now) || updateSkillPacket.style != cap.getStyle()) {
                        cap.setEquippedSkillsAndUpdate(updateSkillPacket.style, updateSkillPacket.l);
                    } else {
                        cap.setStyle(updateSkillPacket.style);
                        cap.setEquippedSkills(updateSkillPacket.l);
                    }
                }
            });
        }
    }
}
