package jackiecrazy.wardance.capability.aerial;

import jackiecrazy.wardance.WarDance;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

public class AerialModeData {
    private static final IAerialMode OHNO = new AerialCapability();

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IAerialMode>> ATTACHMENT =
            WarDance.ATTACHMENTS.register("aerial_mode", () ->
                    AttachmentType.<IAerialMode>builder(holder ->
                            holder instanceof Entity e ? new AerialCapability(e) : new AerialCapability()).build());

    public static IAerialMode getCap(Entity le) {
        if (le == null) return OHNO;
        return le.getData(ATTACHMENT);
    }
}
