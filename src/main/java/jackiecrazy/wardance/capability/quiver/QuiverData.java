package jackiecrazy.wardance.capability.quiver;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.config.weapon.WeaponStats;
import jackiecrazy.wardance.networking.sync.SyncQuiverPacket;
import jackiecrazy.wardance.skill.SkillCategory;
import jackiecrazy.wardance.skill.SkillColors;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

public class QuiverData implements INBTSerializable<CompoundTag> {

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<QuiverData>> ATTACHMENT =
            WarDance.ATTACHMENTS.register("quiver", () ->
                    AttachmentType.serializable(QuiverData::new).build());

    // 8 colors: white, gold, purple, red, green, cyan, blue, gray
    public static final SkillCategory[] ORDER = {
            SkillColors.white, SkillColors.red, SkillColors.green, SkillColors.gray, SkillColors.azure,
            SkillColors.cyan, SkillColors.purple, SkillColors.gold
    };
    public static final int NUM_QUIVERS = 1;
    public static final int SLOTS_PER_QUIVER = 7;
    public static final int OVERFLOW_SIZE = 5;

    private final ItemStackHandler[] quivers = new ItemStackHandler[NUM_QUIVERS];
    private final ItemStackHandler overflow = new ItemStackHandler(OVERFLOW_SIZE);

    // Visual "unlocked" slots per quiver (starts at 1, increases as filled)
    private final int[] visibleSlots = new int[NUM_QUIVERS];
    private int selectedQuiver = 0; // Current active quiver index

    public QuiverData() {
        for (int i = 0; i < NUM_QUIVERS; i++) {
            quivers[i] = new ItemStackHandler(SLOTS_PER_QUIVER) {
                @Override
                protected void onContentsChanged(int slot) {
                    super.onContentsChanged(slot);
                    updateAvailableSlots();
                }
            };
            visibleSlots[i] = 1; // Start with 1 visible slot
        }
    }

    public static QuiverData getData(Player p) {
        return p.getData(ATTACHMENT);
    }

    public static int getPreferredColor(ItemStack stack) {
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        if (cd != null && cd.copyTag().contains("quiverColorIndex")) {
            return cd.copyTag().getInt("quiverColorIndex");
        }
        return -1;
    }

    public static int getPreferredSlot(ItemStack stack) {
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        if (cd != null && cd.copyTag().contains("quiverSlotIndex")) {
            return cd.copyTag().getInt("quiverSlotIndex");
        }
        return -1;
    }

    public void updateAvailableSlots() {
        for (int quiver = 0; quiver < NUM_QUIVERS; quiver++) {
            ItemStackHandler handler = quivers[quiver];
            int lastOccupied = -1;

            for (int s = 0; s < SLOTS_PER_QUIVER; s++) {
                if (!handler.getStackInSlot(s).isEmpty()) {
                    lastOccupied = s;
                }
            }

            if (lastOccupied == -1) {
                visibleSlots[quiver] = 1;
            } else {
                int needed = lastOccupied + 1;

                boolean hasEmptySlot = false;
                for (int s = 0; s < needed; s++) {
                    if (handler.getStackInSlot(s).isEmpty()) {
                        hasEmptySlot = true;
                        break;
                    }
                }

                if (!hasEmptySlot) {
                    needed = Math.min(SLOTS_PER_QUIVER, needed + 1);
                }

                visibleSlots[quiver] = Math.max(1, needed);
            }
        }
    }

    public List<ItemStack> getAllQuiveredItems(int index) {
        List<ItemStack> ret = new ArrayList<>();
        if (index < 0 || index >= NUM_QUIVERS) {
            for (int j = 0; j < NUM_QUIVERS; j++) {
                IItemHandler quiver = getQuiver(j);
                for (int i = 0; i < quiver.getSlots(); i++) {
                    if (!quiver.getStackInSlot(i).isEmpty())
                        ret.add(quiver.getStackInSlot(i));
                }
            }
        } else {
            IItemHandler quiver = getQuiver(index);
            for (int i = 0; i < quiver.getSlots(); i++) {
                if (!quiver.getStackInSlot(i).isEmpty())
                    ret.add(quiver.getStackInSlot(i));
            }
        }
        return ret;
    }

    public int getVisibleSlots(int quiverIndex) {
        return visibleSlots[quiverIndex];
    }

    public ItemStackHandler getSelectedQuiverInventory() {
        return quivers[getSelectedQuiver()];
    }

    public ItemStackHandler getQuiver(int index) {
        return quivers[index];
    }

    public ItemStackHandler getOverflow() {
        return overflow;
    }

    public int getSelectedQuiver() {
        return selectedQuiver;
    }

    public void setSelectedQuiver(int idx) {
        if (idx >= 0 && idx < NUM_QUIVERS) {
            selectedQuiver = idx;
        }
    }

    public void setSelectedQuiver(SkillCategory idx) {
        for (int i = 0; i < ORDER.length; i++) {
            if (ORDER[i] == idx) {
                setSelectedQuiver(i);
                break;
            }
        }
    }

    public void cycleQuiver(boolean forward) {
        selectedQuiver = (selectedQuiver + (forward ? 1 : -1) + NUM_QUIVERS) % NUM_QUIVERS;
    }

    public boolean swapWithHand(Player player, InteractionHand h, int selectedSlot) {
        ItemStack hand = player.getItemInHand(h).copy();
        ItemStackHandler quiver = quivers[selectedQuiver];
        if (selectedSlot >= quiver.getSlots()) return false;
        if (selectedSlot < 0) {
            if (sheathe(hand, true)) {
                player.setItemInHand(h, ItemStack.EMPTY);
                return true;
            } else return false;
        }
        ItemStack inQuiver = quiver.extractItem(selectedSlot, 999, false);
        boolean success = false;

        try {
            boolean isWeapon = isWeapon(hand);
            int preferredColor = getPreferredColor(hand);
            int preferredSlot = getPreferredSlot(hand);

            if (hand.isEmpty()) {
                player.setItemInHand(h, inQuiver);
                markDirty(player);
                success = true;
            } else if (!isWeapon) {
                if (tryInsertOverflow(hand)) {
                    player.setItemInHand(h, ItemStack.EMPTY);
                    if (!inQuiver.isEmpty()) {
                        player.setItemInHand(h, inQuiver);
                        markDirty(player);
                        success = true;
                    }
                }
            } else {
                if (preferredColor >= 0 && preferredSlot >= 0) {
                    if (quivers[preferredColor].insertItem(preferredSlot, hand, false).isEmpty()) {
                        player.setItemInHand(h, inQuiver);
                        markDirty(player);
                        success = true;
                    }
                } else {
                    preferredColor = getSelectedQuiver();
                    int emptySlot = -1;
                    for (int fuckmylife = 0; fuckmylife < quivers[preferredColor].getSlots(); fuckmylife++)
                        if (quivers[preferredColor].getStackInSlot(fuckmylife).isEmpty()) {
                            emptySlot = fuckmylife;
                            break;
                        }
                    if (quiver.insertItem(emptySlot, hand, false).isEmpty()) {
                        player.setItemInHand(h, inQuiver);
                        markDirty(player);
                        success = true;
                    }
                }
            }
        } catch (Exception e) {
            WarDance.LOGGER.error("failed to swap weapons! ", e.fillInStackTrace());
        } finally {
            if (!success)
                quiver.setStackInSlot(selectedSlot, inQuiver);
        }
        return success;
    }

    public boolean tryInsertOverflow(ItemStack stack) {
        for (int i = 0; i < OVERFLOW_SIZE; i++) {
            if (overflow.getStackInSlot(i).isEmpty()) {
                overflow.setStackInSlot(i, stack);
                return true;
            }
        }
        return false;
    }

    private boolean isWeapon(ItemStack stack) {
        return WeaponStats.isWeapon(null, stack);
    }

    public boolean sheathe(ItemStack stack, boolean assignNew) {
        if (!isWeapon(stack)) {
            return tryInsertOverflow(stack);
        }

        int quiver = getPreferredColor(stack) % NUM_QUIVERS;
        int slot = getPreferredSlot(stack) % SLOTS_PER_QUIVER;

        if (quiver == -1) {
            if (!assignNew) return false;
            List<Integer> available = new ArrayList<>();
            for (int i = 0; i < NUM_QUIVERS; i++) {
                if (hasEmptySlot(i)) available.add(i);
            }
            if (!available.isEmpty()) {
                if (available.contains(selectedQuiver))
                    quiver = selectedQuiver;
                else {
                    int numOfWeapons = 100;
                    for (Integer i : available) {
                        if (getVisibleSlots(i) < numOfWeapons) {
                            numOfWeapons = getVisibleSlots(i);
                            quiver = i;
                        }
                    }
                }
            }
        }
        if (quiver >= 0) {
            for (int fuckmylife = 0; fuckmylife < quivers[quiver].getSlots(); fuckmylife++) {
                if (quivers[quiver].getStackInSlot(fuckmylife).isEmpty()) {
                    slot = fuckmylife;
                    break;
                }
            }
        }
        if (slot < 0 || quiver < 0)
            return false;
        if (!quivers[quiver].getStackInSlot(slot).isEmpty())
            return false;

        if (stack.getMaxStackSize() == 1) {
            final int q = quiver;
            final int s = slot;
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                tag.putInt("quiverColorIndex", q);
                tag.putInt("quiverSlotIndex", s);
            });
        }
        quivers[quiver].setStackInSlot(slot, stack);
        return true;
    }

    private boolean hasEmptySlot(int quiverIdx) {
        for (int i = 0; i < SLOTS_PER_QUIVER; i++) {
            if (quivers[quiverIdx].getStackInSlot(i).isEmpty()) return true;
        }
        return false;
    }

    public void sync(Player player) {
        if (player instanceof ServerPlayer p)
            PacketDistributor.sendToPlayer(p, new SyncQuiverPacket(p));
    }

    void markDirty(Player player) {
        for (int j = 0; j < quivers.length; j++) {
            ItemStackHandler is = quivers[j];
            for (int i = 0; i < is.getSlots(); i++) {
                if (!is.getStackInSlot(i).isEmpty()) {
                    ItemStack stack = is.getStackInSlot(i);
                    final int q = j;
                    final int s = i;
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                        tag.putInt("quiverColorIndex", q);
                        tag.putInt("quiverSlotIndex", s);
                    });
                }
            }
        }
        player.inventoryMenu.broadcastChanges();
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        ListTag quiversTag = new ListTag();
        for (ItemStackHandler handler : quivers) {
            boolean empty = true;
            for (int n = 0; n < handler.getSlots(); n++)
                if (!handler.getStackInSlot(n).isEmpty()) {
                    empty = false;
                    break;
                }
            if (empty)
                handler.setSize(SLOTS_PER_QUIVER);
            quiversTag.add(handler.serializeNBT(provider));
        }
        tag.put("quivers", quiversTag);
        tag.put("overflow", overflow.serializeNBT(provider));
        tag.putInt("selectedQuiver", selectedQuiver);

        CompoundTag visibleTag = new CompoundTag();
        for (int i = 0; i < NUM_QUIVERS; i++) {
            visibleTag.putInt("v" + i, visibleSlots[i]);
        }
        tag.put("visible", visibleTag);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        ListTag quiversTag = nbt.getList("quivers", 10);
        for (int i = 0; i < Math.min(quiversTag.size(), NUM_QUIVERS); i++) {
            quivers[i].deserializeNBT(provider, quiversTag.getCompound(i));
        }
        overflow.deserializeNBT(provider, nbt.getCompound("overflow"));
        selectedQuiver = nbt.getInt("selectedQuiver");

        CompoundTag visibleTag = nbt.getCompound("visible");
        for (int i = 0; i < NUM_QUIVERS; i++) {
            visibleSlots[i] = visibleTag.getInt("v" + i);
            if (visibleSlots[i] == 0) visibleSlots[i] = 1;
        }
    }
}
