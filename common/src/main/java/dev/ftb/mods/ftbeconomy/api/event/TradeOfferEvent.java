package dev.ftb.mods.ftbeconomy.api.event;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;

import java.util.function.Consumer;

public interface TradeOfferEvent {
    /**
     * Fired when a trade offer is about to be added. Can be cancelled to prevent addition.
     */
    Event<Before> TRADE_OFFER_ADDED_PRE = EventFactory.createEventResult();
    /**
     * Fired after a trade offer has been added. This event is not cancellable.
     */
    Event<After> TRADE_OFFER_ADDED_POST = EventFactory.createLoop();
    /**
     * Fired after a trade offer has been withdrawn. This event is not cancellable.
     */
    Event<After> TRADE_OFFER_WITHDRAWN = EventFactory.createLoop();

    interface Before {
        /**
         * Invoked before a trade offer is added.
         *
         * @param offer the trade offer
         * @return an {@link EventResult} determining the outcome of the event
         */
        EventResult before(TradeOffer offer);
    }

    interface After {
        /**
         * Invoked after a trade offer was added or withdrawn.
         * @param offer the trade offer
         */
        void after(TradeOffer offer);
    }
}
