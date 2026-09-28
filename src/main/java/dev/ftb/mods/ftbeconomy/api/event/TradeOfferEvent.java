package dev.ftb.mods.ftbeconomy.api.event;

import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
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
    public static class Pre extends TradeOfferEvent implements ICancellableEvent {
        public Pre(TradeOffer offer) {
            super(offer);
        }
    }

    /**
     * Fired after a trade offer has been added. This event is not cancellable.
     */
    public static class Post extends TradeOfferEvent {
        public Post(TradeOffer offer) {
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
