package jackiecrazy.wardance.networking.meta;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.capability.permission.PermissionData;
import jackiecrazy.wardance.client.RenderUtils;
import jackiecrazy.wardance.skill.Skill;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class OpenScrollScreenPacket implements CustomPacketPayload {
    private static final ResourceLocation DUMMY = ResourceLocation.parse("wardance:thisisadummy");
    public static final Type<OpenScrollScreenPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "open_scroll_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenScrollScreenPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> {
                buf.writeBoolean(pkt.off);
                buf.writeInt(pkt.l.length);
                for (Skill s : pkt.l)
                    if (s != null)
                        buf.writeResourceLocation(s.getRegistryName());
                    else buf.writeResourceLocation(DUMMY);
            },
            buf -> {
                boolean buffer = buf.readBoolean();
                int size = buf.readInt();
                Skill[] read = new Skill[size];
                for (int a = 0; a < size; a++) {
                    read[a] = Skill.getSkill(buf.readResourceLocation());
                }
                return new OpenScrollScreenPacket(buffer, read);
            }
    );
    private final Skill[] l;
    private final boolean off;

    public OpenScrollScreenPacket(boolean offhand, Skill... list) {
        l = list;
        off = offhand;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenScrollScreenPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!PermissionData.getCap(context.player()).canEnterCombatMode()) {
                return;
            }
            RenderUtils.openScrollScreen(packet.off, packet.l);
        });
    }
}
