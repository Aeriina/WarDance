package jackiecrazy.wardance.capability.stylish;

import jackiecrazy.footwork.capability.stylish.IStyleCapability;
import jackiecrazy.footwork.capability.stylish.NoStyleCap;
import jackiecrazy.wardance.WarDance;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;

public class StyleDataOverride {
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IStyleCapability>> ATTACHMENT =
            WarDance.ATTACHMENTS.register("stylish_data", () ->
                    AttachmentType.<IStyleCapability>builder(holder ->
                                    holder instanceof LivingEntity le ? new StylishCapability(le) : new NoStyleCap())
                            .serialize(new IAttachmentSerializer<CompoundTag, IStyleCapability>() {
                                @Override
                                public IStyleCapability read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                                    IStyleCapability cap = holder instanceof LivingEntity le ? new StylishCapability(le) : new NoStyleCap();
                                    cap.read(tag);
                                    return cap;
                                }

                                @Override
                                public @Nullable CompoundTag write(IStyleCapability attachment, HolderLookup.Provider provider) {
                                    return attachment.write();
                                }
                            })
                            .build());
}
