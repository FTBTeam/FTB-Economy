package dev.ftb.mods.ftbeconomy.api.resource;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;

import java.util.UUID;

/**
 * Some convenience methods for obtaining source and sink objects for the various resource stores in a shop.
 */
public interface SourcesAndSinks {
    ResourceSource shopStockSource(Shop shop);

    ResourceSource shopPaymentReceivedSource(Shop shop);

    ResourceSource shopPlayerPendingSource(Shop shop);

    ResourceSource shopReservedSource(Shop shop, UUID reservedForId);

    ResourceSink shopStockSink(Shop shop);

    ResourceSink shopPaymentReceivedSink(Shop shop);

    ResourceSink shopPlayerPendingSink(Shop shop);

    ResourceSink shopReservedSink(Shop shop, UUID reservedForId);

}
