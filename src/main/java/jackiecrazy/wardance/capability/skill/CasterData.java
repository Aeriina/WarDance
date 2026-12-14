package jackiecrazy.wardance.capability.skill;

import jackiecrazy.wardance.WarDance;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;

public class CasterData {
    private static final ISkillCapability OHNO = new DummySkillCap();

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ISkillCapability>> ATTACHMENT =
            WarDance.ATTACHMENTS.register("caster_data", () ->
                    AttachmentType.<ISkillCapability>builder(holder ->
                                    holder instanceof LivingEntity le ? new SkillCapability(le) : new DummySkillCap())
                            .serialize(new IAttachmentSerializer<CompoundTag, ISkillCapability>() {
                                @Override
                                public ISkillCapability read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                                    ISkillCapability cap = holder instanceof LivingEntity le ? new SkillCapability(le) : new DummySkillCap();
                                    cap.read(tag);
                                    return cap;
                                }

                                @Override
                                public @Nullable CompoundTag write(ISkillCapability attachment, HolderLookup.Provider provider) {
                                    return attachment.write();
                                }
                            })
                            .build());

    public static ISkillCapability getCap(LivingEntity le) {
        if (le == null) return OHNO;
        return le.getData(ATTACHMENT);
    }
}
