package dev.ftb.mods.ftbeconomy.resource;

import com.google.common.math.LongMath;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.*;
import java.util.stream.Collectors;

public class TradeResourceBundleImpl implements TradeResourceBundle {
    public static final Codec<TradeResourceBundle> CODEC = RecordCodecBuilder.create(builder -> builder.group(
        Shipment.CODEC.listOf().fieldOf("shipments").forGetter(TradeResourceBundle::getResources)
    ).apply(builder, TradeResourceBundleImpl::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TradeResourceBundle> STREAM_CODEC = StreamCodec.composite(
            Shipment.STREAM_CODEC.apply(ByteBufCodecs.collection(ArrayList::new)), TradeResourceBundle::getResources,
            TradeResourceBundleImpl::new
    );

    private final List<Shipment> shipments;

    public TradeResourceBundleImpl(Collection<Shipment> shipments) {
        // TODO coalesce shipments of duplicate trade resource?
        this.shipments = List.copyOf(shipments);
    }

    @Override
    public List<Shipment> getResources() {
        return shipments;
    }

    @Override
    public Map<TradeResource, Long> getResourcesAsMap(int units) {
        Map<TradeResource, Long> res = new Object2LongOpenHashMap<>();
        shipments.forEach(shipment -> res.put(shipment.resource(), LongMath.checkedMultiply(shipment.amount(), units)));
        return res;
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

            for (Shipment s : shipments) {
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
    public TradeResourceBundle multipleOf(int units) {
        return new TradeResourceBundleImpl(
            shipments.stream().map(s -> s.multipleOf(units)).collect(Collectors.toList())
        );
    }

    @Override
    public List<? extends Component> getDisplayStrings() {
        return shipments.stream()
                .map(s -> Component.literal("• ").append(s.getDisplayString()))
                .toList();
    }

    private boolean transferNoTx(ResourceSource source, ResourceSink dest) {
        for (Shipment s : shipments) {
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
}
