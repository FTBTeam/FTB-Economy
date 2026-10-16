package dev.ftb.mods.ftbeconomy.api.event;

import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.shop.TradeOfferImpl;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class TradeOfferEvent extends Event {
    private final TradeOffer offer;

    protected TradeOfferEvent(TradeOffer offer) {
        this.offer = offer;
    }

    public TradeOffer getOffer() {
        return offer;
    }

    /**
     * Fired when a trade offer is about to be added. Can be canceled to prevent addition.
     */
    public static class BeforeAdd extends TradeOfferEvent implements ICancellableEvent {
        public BeforeAdd(TradeOffer offer) {
            super(offer);
        }
    }

    /**
     * Fired after a trade offer has been added. This event is not cancellable.
     */
    public static class AfterAdd extends TradeOfferEvent {
        public AfterAdd(TradeOffer offer) {
            super(offer);
        }
    }

    /**
     * Fired after an existing trade offer has been modifier. This event is not cancellable.
     */
    public static class AfterUpdate extends TradeOfferEvent {
        public AfterUpdate(TradeOffer offer) {
            super(offer);
        }
    }

    /**
     * Fired after a trade offer has been withdrawn. This event is not cancellable.
     */
    public static class Withdrawn extends TradeOfferEvent {
        public Withdrawn(TradeOffer offer) {
            super(offer);
        }
    }
}
