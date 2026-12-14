package jackiecrazy.wardance.capability.permission;

import jackiecrazy.wardance.WarDance;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;

public class PermissionData {
    private static final IPermission OHNO = new AmoPermissions();

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IPermission>> ATTACHMENT =
            WarDance.ATTACHMENTS.register("permissions", () ->
                    AttachmentType.<IPermission>builder(holder ->
                                    holder instanceof Player p ? new AmoPermissions(p) : new AmoPermissions())
                            .serialize(new IAttachmentSerializer<CompoundTag, IPermission>() {
                                @Override
                                public IPermission read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                                    IPermission cap = holder instanceof Player p ? new AmoPermissions(p) : new AmoPermissions();
                                    cap.read(tag);
                                    return cap;
                                }

                                @Override
                                public @Nullable CompoundTag write(IPermission attachment, HolderLookup.Provider provider) {
                                    return attachment.write();
                                }
                            })
                            .build());

    public static IPermission getCap(LivingEntity le) {
        if (le == null) return OHNO;
        return le.getData(ATTACHMENT);
    }
}
