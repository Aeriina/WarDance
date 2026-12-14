package jackiecrazy.wardance.networking;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.networking.combat.*;
import jackiecrazy.wardance.networking.meta.*;
import jackiecrazy.wardance.networking.movement.*;
import jackiecrazy.wardance.networking.skill.*;
import jackiecrazy.wardance.networking.sync.*;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class CombatChannel {
    private static final String PROTOCOL_VERSION = "1";

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(WarDance.MODID).versioned(PROTOCOL_VERSION);

        // S2C (server -> client)
        registrar.playToClient(UpdateClientResourcePacket.TYPE, UpdateClientResourcePacket.STREAM_CODEC, new UpdateClientResourcePacket.Handler());
        registrar.playToClient(UpdateClientStylePacket.TYPE, UpdateClientStylePacket.STREAM_CODEC, new UpdateClientStylePacket.Handler());
        registrar.playToClient(UpdateMarkPacket.TYPE, UpdateMarkPacket.STREAM_CODEC, new UpdateMarkPacket.Handler());
        registrar.playToClient(UpdateAttackCooldownPacket.TYPE, UpdateAttackCooldownPacket.STREAM_CODEC, new UpdateAttackCooldownPacket.Handler());
        registrar.playToClient(SyncSkillPacket.TYPE, SyncSkillPacket.STREAM_CODEC, new SyncSkillPacket.Handler());
        registrar.playToClient(UpdateTargetPacket.TYPE, UpdateTargetPacket.STREAM_CODEC, new UpdateTargetPacket.Handler());
        registrar.playToClient(SyncItemDataPacket.TYPE, SyncItemDataPacket.STREAM_CODEC, SyncItemDataPacket::handle);
        registrar.playToClient(SyncTagDataPacket.TYPE, SyncTagDataPacket.STREAM_CODEC, SyncTagDataPacket::handle);
        registrar.playToClient(UpdateClientPermissionPacket.TYPE, UpdateClientPermissionPacket.STREAM_CODEC, new UpdateClientPermissionPacket.Handler());
        registrar.playToClient(OpenScrollScreenPacket.TYPE, OpenScrollScreenPacket.STREAM_CODEC, OpenScrollScreenPacket::handle);
        registrar.playToClient(OpenManualScreenPacket.TYPE, OpenManualScreenPacket.STREAM_CODEC, OpenManualScreenPacket::handle);
        registrar.playToClient(TwoHandItemDataPacket.TYPE, TwoHandItemDataPacket.STREAM_CODEC, TwoHandItemDataPacket::handle);
        registrar.playToClient(TwoHandTagDataPacket.TYPE, TwoHandTagDataPacket.STREAM_CODEC, TwoHandTagDataPacket::handle);
        registrar.playToClient(SyncQuiverPacket.TYPE, SyncQuiverPacket.STREAM_CODEC, SyncQuiverPacket::handle);
        registrar.playToClient(ResetAirJumpPacket.TYPE, ResetAirJumpPacket.STREAM_CODEC, new ResetAirJumpPacket.Handler());
        registrar.playToClient(UpdateAerialGravityPacket.TYPE, UpdateAerialGravityPacket.STREAM_CODEC, new UpdateAerialGravityPacket.Handler());
        registrar.playToClient(UpdateAerialStallPacket.TYPE, UpdateAerialStallPacket.STREAM_CODEC, new UpdateAerialStallPacket.Handler());
        registrar.playToClient(UpdateFlyingWeaponPacket.TYPE, UpdateFlyingWeaponPacket.STREAM_CODEC, new UpdateFlyingWeaponPacket.Handler());
        registrar.playToClient(UpdateChargingPacket.TYPE, UpdateChargingPacket.STREAM_CODEC, UpdateChargingPacket::handle);

        // C2S (client -> server)
        registrar.playToServer(DodgePacket.TYPE, DodgePacket.STREAM_CODEC, new DodgePacket.Handler());
        registrar.playToServer(RequestUpdatePacket.TYPE, RequestUpdatePacket.STREAM_CODEC, new RequestUpdatePacket.Handler());
        registrar.playToServer(CombatModePacket.TYPE, CombatModePacket.STREAM_CODEC, new CombatModePacket.Handler());
        registrar.playToServer(RequestSweepPacket.TYPE, RequestSweepPacket.STREAM_CODEC, new RequestSweepPacket.Handler());
        registrar.playToServer(HeavyPacket.TYPE, HeavyPacket.STREAM_CODEC, new HeavyPacket.Handler());
        registrar.playToServer(UpdateWeaponRenderPacket.TYPE, UpdateWeaponRenderPacket.STREAM_CODEC, new UpdateWeaponRenderPacket.Handler());
        registrar.playToServer(RequestAttackPacket.TYPE, RequestAttackPacket.STREAM_CODEC, new RequestAttackPacket.Handler());
        registrar.playToServer(SelectSkillPacket.TYPE, SelectSkillPacket.STREAM_CODEC, new SelectSkillPacket.Handler());
        registrar.playToServer(EvokeSkillPacket.TYPE, EvokeSkillPacket.STREAM_CODEC, new EvokeSkillPacket.Handler());
        registrar.playToServer(UpdateSkillSelectionPacket.TYPE, UpdateSkillSelectionPacket.STREAM_CODEC, new UpdateSkillSelectionPacket.Handler());
        registrar.playToServer(LearnScrollPacket.TYPE, LearnScrollPacket.STREAM_CODEC, new LearnScrollPacket.Handler());
        registrar.playToServer(ManualizePacket.TYPE, ManualizePacket.STREAM_CODEC, new ManualizePacket.Handler());
        registrar.playToServer(LearnManualPacket.TYPE, LearnManualPacket.STREAM_CODEC, new LearnManualPacket.Handler());
        registrar.playToServer(ThrowPacket.TYPE, ThrowPacket.STREAM_CODEC, new ThrowPacket.Handler());
        registrar.playToServer(GrapplePacket.TYPE, GrapplePacket.STREAM_CODEC, new GrapplePacket.Handler());
        registrar.playToServer(UnhookPacket.TYPE, UnhookPacket.STREAM_CODEC, new UnhookPacket.Handler());
        registrar.playToServer(UpdateWeaponFramePacket.TYPE, UpdateWeaponFramePacket.STREAM_CODEC, new UpdateWeaponFramePacket.Handler());
        registrar.playToServer(KickPacket.TYPE, KickPacket.STREAM_CODEC, new KickPacket.Handler());
        registrar.playToServer(SwapAttackPacket.TYPE, SwapAttackPacket.STREAM_CODEC, new SwapAttackPacket.Handler());
        registrar.playToServer(UpdateWallPacket.TYPE, UpdateWallPacket.STREAM_CODEC, new UpdateWallPacket.Handler());
        registrar.playToServer(AerialModePacket.TYPE, AerialModePacket.STREAM_CODEC, new AerialModePacket.Handler());
        registrar.playToServer(OpenQuiverScreenPacket.TYPE, OpenQuiverScreenPacket.STREAM_CODEC, new OpenQuiverScreenPacket.Handler());
        registrar.playToServer(OpenStudyScreenPacket.TYPE, OpenStudyScreenPacket.STREAM_CODEC, new OpenStudyScreenPacket.Handler());
    }
}
