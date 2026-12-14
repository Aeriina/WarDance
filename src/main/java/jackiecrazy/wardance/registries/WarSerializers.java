package jackiecrazy.wardance.registries;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.entity.GrappleAction;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class WarSerializers {
    public static final DeferredRegister<EntityDataSerializer<?>> DEF_REG = DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, WarDance.MODID);
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<GrappleAction>> ACTION = DEF_REG.register("grapple_action", () -> EntityDataSerializer.forValueType(NeoForgeStreamCodecs.enumCodec(GrappleAction.class)));
}
