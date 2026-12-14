package jackiecrazy.wardance.capability.status;

import jackiecrazy.wardance.WarDance;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;

public class Marks {
    private static final IMark OHNO = new DummyMarkCap();

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IMark>> ATTACHMENT =
            WarDance.ATTACHMENTS.register("marks", () ->
                    AttachmentType.<IMark>builder(holder ->
                                    holder instanceof LivingEntity le ? new Mark(le) : new DummyMarkCap())
                            .serialize(new IAttachmentSerializer<CompoundTag, IMark>() {
                                @Override
                                public IMark read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                                    IMark cap = holder instanceof LivingEntity le ? new Mark(le) : new DummyMarkCap();
                                    cap.read(tag);
                                    return cap;
                                }

                                @Override
                                public @Nullable CompoundTag write(IMark attachment, HolderLookup.Provider provider) {
                                    return attachment.write();
                                }
                            })
                            .build());

    public static IMark getCap(LivingEntity le) {
        if (le == null) return OHNO;
        return le.getData(ATTACHMENT);
    }
}
