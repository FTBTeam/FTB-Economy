package dev.ftb.mods.ftbeconomy.api.resource;

import java.util.UUID;

/**
 * Some convenience methods for obtaining source and sink objects for the various resource stores in a shop.
 */
public interface SourcesAndSinks {
    ResourceSource shopStockSource(UUID playerId);

    ResourceSource shopPaymentReceivedSource(UUID playerId);

    ResourceSource shopPlayerPendingSource(UUID playerId);

    ResourceSink shopStockSink(UUID playerId);

    ResourceSink shopPaymentReceivedSink(UUID playerId);

    ResourceSink shopPlayerPendingSink(UUID playerId);
}
