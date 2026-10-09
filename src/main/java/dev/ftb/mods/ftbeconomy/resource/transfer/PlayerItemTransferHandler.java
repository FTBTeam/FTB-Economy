package dev.ftb.mods.ftbeconomy.resource.transfer;

import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import dev.ftb.mods.ftbeconomy.util.PlatformUtil;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public enum PlayerItemTransferHandler implements PlayerTransferHandler {
    INSTANCE;

    @Override
    public TransferContext deliver(Shipment shipment, ServerPlayer player, UUID playerId, boolean requireExact) {
        if (player == null) {
            return TransferContext.FAILURE;
        }

        NonNullList<ItemStack> items = player.getInventory().items;

        ItemStack stack = shipment.resource().cast(ItemTradeResource.class).map(ItemTradeResource::getStack).orElse(ItemStack.EMPTY);
        if (stack.isEmpty()) {
            return TransferContext.FAILURE;
        }

        long toDeliver = shipment.amount();

        Int2IntMap slotsOfInterest = new Int2IntOpenHashMap();

        // try to stack items with existing items first
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack inSlot = items.get(slot);
            if (!inSlot.isEmpty() && PlatformUtil.canItemStacksStack(inSlot, stack) && inSlot.getCount() < inSlot.getMaxStackSize()) {
                int toGive = (int) Math.min(toDeliver, stack.getMaxStackSize() - inSlot.getCount());
                slotsOfInterest.put(slot, toGive);
                toDeliver -= toGive;
                if (toDeliver <= 0) {
                    break;
                }
            }
        }

        // then insert items to empty slots
        if (toDeliver > 0) {
            for (int slot = 0; slot < items.size(); slot++) {
                ItemStack inSlot = items.get(slot);
                if (inSlot.isEmpty() /*|| PlatformUtil.canItemStacksStack(inSlot, stack) && inSlot.getCount() < inSlot.getMaxStackSize()*/) {
                    int toGive = (int) Math.min(toDeliver, stack.getMaxStackSize() - inSlot.getCount());
                    slotsOfInterest.put(slot, toGive);
                    toDeliver -= toGive;
                    if (toDeliver <= 0) {
                        break;
                    }
                }
            }
        }

        boolean success = requireExact && toDeliver <= 0 || toDeliver < shipment.amount();
        return new ItemTransferContext(success, shipment.amount() - toDeliver, stack, items, slotsOfInterest, PlayerItemTransferHandler::applyDelivery);
    }

    @Override
    public TransferContext extract(Shipment shipment, @Nullable ServerPlayer player, UUID playerId, boolean requireExact) {
        if (player == null) {
            return TransferContext.FAILURE;
        }

        NonNullList<ItemStack> items = player.getInventory().items;

        ItemStack stack = shipment.resource().cast(ItemTradeResource.class).map(ItemTradeResource::getStack).orElse(ItemStack.EMPTY);
        if (stack.isEmpty()) {
            return TransferContext.FAILURE;
        }
        long toExtract = shipment.amount();

        Int2IntMap slotsOfInterest = new Int2IntOpenHashMap();

        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack inSlot = items.get(slot);
            if (ItemStack.isSameItemSameComponents(inSlot, stack)) {
                int toTake = (int) Math.min(toExtract, inSlot.getCount());
                toExtract -= toTake;
                slotsOfInterest.put(slot, toTake);
                if (toExtract <= 0) {
                    break;
                }
            }
        }

        boolean success = requireExact && toExtract <= 0 || toExtract < shipment.amount();
        return new ItemTransferContext(success, shipment.amount() - toExtract, stack, items, slotsOfInterest, PlayerItemTransferHandler::applyExtraction);
    }

    private static void applyDelivery(ItemStack stack, NonNullList<ItemStack> list, Int2IntMap slotsOfInterest) {
        slotsOfInterest.forEach((slot, amount) -> {
            if (list.get(slot).isEmpty()) {
                list.set(slot, stack.copyWithCount(amount));
            } else {
                list.get(slot).grow(amount);
            }
        });
    }

    private static void applyExtraction(ItemStack stack, NonNullList<ItemStack> list, Int2IntMap slotsOfInterest) {
        slotsOfInterest.forEach((slot, amount) -> {
            list.get(slot).shrink(amount);
            if (list.get(slot).isEmpty()) {
                list.set(slot, ItemStack.EMPTY);
            }
        });
    }

    @FunctionalInterface
    private interface Worker {
        void accept(ItemStack stack, NonNullList<ItemStack> list, Int2IntMap slotsOfInterest);
    }

    private record ItemTransferContext(boolean successful, long transferred, ItemStack stack, NonNullList<ItemStack> list,
                                       Int2IntMap slotsOfInterest, Worker worker)
            implements TransferContext {
        @Override
        public void apply() {
            if (!successful) {
                throw new IllegalStateException("can't apply a failed item transfer context!");
            }
            worker.accept(stack, list, slotsOfInterest);
        }
    }
}
