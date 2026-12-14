package jackiecrazy.wardance.capability.resources;

import jackiecrazy.footwork.capability.resources.DummyCombatCap;
import jackiecrazy.footwork.capability.resources.ICombatCapability;
import jackiecrazy.wardance.WarDance;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;

public class CombatDataOverride {
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ICombatCapability>> ATTACHMENT =
            WarDance.ATTACHMENTS.register("combat_data", () ->
                    AttachmentType.<ICombatCapability>builder(holder ->
                                    holder instanceof LivingEntity le ? new NewCombatCapability(le) : new DummyCombatCap())
                            .serialize(new IAttachmentSerializer<CompoundTag, ICombatCapability>() {
                                @Override
                                public ICombatCapability read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                                    ICombatCapability cap = holder instanceof LivingEntity le ? new NewCombatCapability(le) : new DummyCombatCap();
                                    cap.read(tag);
                                    return cap;
                                }

                                @Override
                                public @Nullable CompoundTag write(ICombatCapability attachment, HolderLookup.Provider provider) {
                                    return attachment.write();
                                }
                            })
                            .build());
}
