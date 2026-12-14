package jackiecrazy.wardance.networking.combat;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.footwork.utils.GeneralUtils;
import jackiecrazy.wardance.capability.flyingweapon.FlyingWeaponData;
import jackiecrazy.wardance.config.QiCosts;
import jackiecrazy.wardance.utils.CombatUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class KickPacket implements CustomPacketPayload {
    public static final Type<KickPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "kick_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, KickPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    private int mob;

    public KickPacket(int id) {
        mob=id;
    }

    public static class Encoder implements BiConsumer<KickPacket, FriendlyByteBuf> {

        @Override
        public void accept(KickPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.mob);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, KickPacket> {

        @Override
        public KickPacket apply(FriendlyByteBuf packetBuffer) {
            return new KickPacket(packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<KickPacket> {

        @Override
        public void handle(KickPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();
                if (sender != null) {
                    Entity target=sender.level().getEntity(packet.mob);
                    if (FlyingWeaponData.getCap(sender).getHeldBlock() != null) {
                        HitResult destination = ProjectileUtil.getHitResultOnViewVector(sender, EntitySelector.LIVING_ENTITY_STILL_ALIVE, 32);
                        Vec3 loc = destination.getLocation();
                        if (destination.getType() == HitResult.Type.ENTITY) {
                            loc = GeneralUtils.getExactCollision(((EntityHitResult) destination).getEntity(), sender.getEyePosition(), sender.getEyePosition().add(sender.getLookAngle().scale(32)));
                        }
                        FlyingWeaponData.getCap(sender).yeet(null, loc, 2.0);
                    } else {
                        HitResult destination = ProjectileUtil.getHitResultOnViewVector(sender, EntitySelector.LIVING_ENTITY_STILL_ALIVE, 3);
                        if (destination instanceof EntityHitResult hit) {
                            CombatData.getCap(sender).addSpirit(QiCosts.KICK);
                            CombatUtils.kick(sender, hit.getEntity(), false);
                        }else if(target instanceof LivingEntity e&&GeneralUtils.getDistSqCompensated(e, sender)<9){
                            CombatData.getCap(sender).addSpirit(QiCosts.KICK);
                            CombatUtils.kick(sender, e, false);
                        }
                    }
                }
            });
        }
    }
}
