package jackiecrazy.wardance.networking.sync;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.footwork.entity.flyingweapon.FlyingWeaponEffect;
import jackiecrazy.wardance.capability.flyingweapon.FlyingWeaponData;
import jackiecrazy.wardance.config.weapon.WeaponStats;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UpdateWeaponRenderPacket implements CustomPacketPayload {
    public static final Type<UpdateWeaponRenderPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_weapon_render_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateWeaponRenderPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    boolean main;
    boolean weapon, shadow, after, trail;

    public UpdateWeaponRenderPacket(boolean isMainHand, FlyingWeaponEffect... fx) {
        main = isMainHand;
        weapon = Arrays.stream(fx).anyMatch(a -> a == FlyingWeaponEffect.WEAPON);
        shadow = Arrays.stream(fx).anyMatch(a -> a == FlyingWeaponEffect.BIG_SHADOW);
        after = Arrays.stream(fx).anyMatch(a -> a == FlyingWeaponEffect.AFTERIMAGE);
        trail = Arrays.stream(fx).anyMatch(a -> a == FlyingWeaponEffect.TRAIL);
    }

    public UpdateWeaponRenderPacket(boolean isMainHand,
                                    boolean showWeapon,
                                    boolean showShadow,
                                    boolean showAfter,
                                    boolean showTrail) {
        main = isMainHand;
        weapon = showWeapon;
        shadow = showShadow;
        after = showAfter;
        trail = showTrail;
    }

    public static class Encoder implements BiConsumer<UpdateWeaponRenderPacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateWeaponRenderPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeBoolean(packet.main);

            packetBuffer.writeBoolean(packet.weapon);
            packetBuffer.writeBoolean(packet.shadow);
            packetBuffer.writeBoolean(packet.after);
            packetBuffer.writeBoolean(packet.trail);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateWeaponRenderPacket> {

        @Override
        public UpdateWeaponRenderPacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateWeaponRenderPacket(packetBuffer.readBoolean(), packetBuffer.readBoolean(), packetBuffer.readBoolean(), packetBuffer.readBoolean(), packetBuffer.readBoolean());
        }
    }

    public static class Handler implements IPayloadHandler<UpdateWeaponRenderPacket> {

        @Override
        public void handle(UpdateWeaponRenderPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();
                if (sender != null) {
                    List<FlyingWeaponEffect> fx = new ArrayList<>();
                    if (packet.trail) fx.add(FlyingWeaponEffect.TRAIL);
                    if (packet.shadow) fx.add(FlyingWeaponEffect.BIG_SHADOW);
                    if (packet.weapon) fx.add(FlyingWeaponEffect.WEAPON);
                    if (packet.after) fx.add(FlyingWeaponEffect.AFTERIMAGE);
                    for (InteractionHand h : InteractionHand.values()) {
                        WeaponStats.WeaponInfo wi = WeaponStats.lookupStats(sender.getItemInHand(h));
                        if (wi != null && FlyingWeaponData.getCap(sender).getWeapon(h).isPresent()) {
                            FlyingWeaponData.getCap(sender).setRender(h, fx.toArray(new FlyingWeaponEffect[0]));
                        }
                    }
                }});
            }
        }
    }
