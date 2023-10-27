package dev.ftb.mods.ftbeconomy.resource.transfer;

import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import dev.ftb.mods.ftbeconomy.util.PlatformUtil;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public enum PlayerItemTransferHandler implements PlayerTransferHandler<ItemTradeResourceKey> {
    INSTANCE;

    @Override
    public TransferContext deliver(Shipment<ItemTradeResourceKey> shipment, ServerPlayer player, UUID playerId, boolean requireExact) {
        if (player == null) {
            return TransferContext.FAILURE;
        }

        NonNullList<ItemStack> items = player.getInventory().items;

        ItemStack stack = shipment.key().getStack();
        long toDeliver = shipment.amount();

        Int2IntMap slotsOfInterest = new Int2IntOpenHashMap();

        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack inSlot = items.get(slot);
            //noinspection ConstantValue
            if (inSlot.isEmpty() || PlatformUtil.canItemStacksStack(inSlot, stack)) {
                int toGive = (int) Math.min(toDeliver, stack.getMaxStackSize() - inSlot.getCount());
                if (inSlot.isEmpty()) {
                    slotsOfInterest.put(slot, toGive);
                } else {
                    slotsOfInterest.put(slot, toGive - inSlot.getCount());
                }
                toDeliver -= toGive;
                if (toDeliver <= 0) {
                    break;
                }
            }
        }

        boolean success = requireExact && toDeliver <= 0 || toDeliver < shipment.amount();
        return new ItemTransferContext(success, shipment.amount() - toDeliver, shipment.key().getStack(), items, slotsOfInterest, PlayerItemTransferHandler::applyDelivery);
    }

    @Override
    public TransferContext extract(Shipment<ItemTradeResourceKey> shipment, @Nullable ServerPlayer player, UUID playerId, boolean requireExact) {
        if (player == null) {
            return TransferContext.FAILURE;
        }

        NonNullList<ItemStack> items = player.getInventory().items;

        ItemStack stack = shipment.key().getStack();
        long toExtract = shipment.amount();

        Int2IntMap slotsOfInterest = new Int2IntOpenHashMap();

        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack inSlot = items.get(slot);
            if (ItemStack.isSameItemSameTags(inSlot, stack)) {
                int toTake = (int) Math.min(toExtract, inSlot.getCount());
                toExtract -= toTake;
                slotsOfInterest.put(slot, toTake);
                if (toExtract <= 0) {
                    break;
                }
            }
        }

        boolean success = requireExact && toExtract <= 0 || toExtract < shipment.amount();
        return new ItemTransferContext(success, shipment.amount() - toExtract, shipment.key().getStack(), items, slotsOfInterest, PlayerItemTransferHandler::applyExtraction);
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
