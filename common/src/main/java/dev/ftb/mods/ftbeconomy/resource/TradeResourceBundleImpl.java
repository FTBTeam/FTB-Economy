package dev.ftb.mods.ftbeconomy.resource;

import dev.ftb.mods.ftbeconomy.api.resource.ResourceSink;
import dev.ftb.mods.ftbeconomy.api.resource.ResourceSource;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class TradeResourceBundleImpl implements TradeResourceBundle {
    private final List<Shipment<?>> shipments;

    public TradeResourceBundleImpl(Collection<Shipment<?>> shipments) {
        this.shipments = List.copyOf(shipments);
    }

    @Override
    public Collection<Shipment<?>> getResources() {
        return shipments;
    }

    @Override
    public boolean isAffordable(ResourceSource source) {
        return shipments.stream().allMatch(source::canProvide);
    }

    @Override
    public boolean transfer(ResourceSource source, ResourceSink dest) {
        if (shipments.isEmpty()) {
            // degenerate case; an empty bundle can always be transferred
            return true;
        }

        if (source.hasTransaction() && dest.hasTransaction()) {
            // transactions have already been set up for these; just transfer resources if we can
            return transferNoTx(source, dest);
        } else if (!source.hasTransaction() && !dest.hasTransaction()) {
            // no transactions set up; we need to handle it here
            source.startTransaction();
            dest.startTransaction();

            for (Shipment<?> s : shipments) {
                if (!source.extractResources(s) || !dest.insertResources(s)) {
                    source.rollback();
                    dest.rollback();
                    return false;
                }
            }

            source.commit();
            dest.commit();
        } else {
            // either both must have a tx enabled, or neither have a tx enabled
            throw new IllegalStateException("inconsistent transaction setup");
        }

        return true;
    }

    @Override
    public List<? extends Component> getDisplayStrings() {
        return shipments.stream()
                .map(s -> Component.literal("• ").append(s.getDisplayString()))
                .toList();
    }

    private boolean transferNoTx(ResourceSource source, ResourceSink dest) {
        for (Shipment<?> s : shipments) {
            if (!source.extractResources(s)) {
                return false;
            }
            if (!dest.insertResources(s)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TradeResourceBundleImpl that = (TradeResourceBundleImpl) o;
        return Objects.equals(shipments, that.shipments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shipments);
    }

    public static class Serializer {
        public static CompoundTag toNBT(TradeResourceBundle bundle) {
            return Util.make(new CompoundTag(), tag ->
                    tag.put("shipments", Util.make(new ListTag(), list ->
                            bundle.getResources().forEach(shipment -> list.add(shipment.toNBT())))));
        }

        public static TradeResourceBundle fromNBT(CompoundTag tag) {
            ListTag list = tag.getList("shipments", Tag.TAG_COMPOUND);
            List<Shipment<?>> shipments = new ArrayList<>();
            list.forEach(el -> {
                if (el instanceof CompoundTag c) {
                    shipments.add(Shipment.fromNBT(c));
                }
            });
            return new TradeResourceBundleImpl(shipments);
        }
    }
}
