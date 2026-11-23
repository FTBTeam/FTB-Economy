package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class FTBEconomyNet {
	private static final String PROTOCOL_VERSION = "1";

	public static void register(final RegisterPayloadHandlersEvent event) {
		final PayloadRegistrar registrar = event.registrar(FTBEconomy.MOD_ID)
				.versioned(PROTOCOL_VERSION);

		registrar.playToClient(SyncBasketMessage.TYPE, SyncBasketMessage.STREAM_CODEC, SyncBasketMessage::handle);
		registrar.playToClient(SyncTradeOffersMessage.TYPE, SyncTradeOffersMessage.STREAM_CODEC, SyncTradeOffersMessage::handle);
		registrar.playToClient(SyncResourcesMessage.TYPE, SyncResourcesMessage.STREAM_CODEC, SyncResourcesMessage::handle);
		registrar.playToClient(OpenShopSelectMessage.TYPE, OpenShopSelectMessage.STREAM_CODEC, OpenShopSelectMessage::handle);
		registrar.playToClient(SyncPlayerBalanceMessage.TYPE, SyncPlayerBalanceMessage.STREAM_CODEC, SyncPlayerBalanceMessage::handle);
		registrar.playToClient(SyncRestockRulesMessage.TYPE, SyncRestockRulesMessage.STREAM_CODEC, SyncRestockRulesMessage::handle);
		registrar.playToClient(SyncServerShopTradesMessage.TYPE, SyncServerShopTradesMessage.STREAM_CODEC, SyncServerShopTradesMessage::handle);
		registrar.playToClient(SyncServerShopNamesMessage.TYPE, SyncServerShopNamesMessage.STREAM_CODEC, SyncServerShopNamesMessage::handle);

		registrar.playToServer(RequestChangeShopMessage.TYPE, RequestChangeShopMessage.STREAM_CODEC, RequestChangeShopMessage::handle);
		registrar.playToServer(EjectStockMessage.TYPE, EjectStockMessage.STREAM_CODEC, EjectStockMessage::handle);
		registrar.playToServer(ExtractStockMessage.TYPE, ExtractStockMessage.STREAM_CODEC, ExtractStockMessage::handle);
		registrar.playToServer(RequestShopListMessage.TYPE, RequestShopListMessage.STREAM_CODEC, RequestShopListMessage::handle);
		registrar.playToServer(RequestWithdrawOfferMessage.TYPE, RequestWithdrawOfferMessage.STREAM_CODEC, RequestWithdrawOfferMessage::handle);
		registrar.playToServer(RequestUpdateBasketMessage.TYPE, RequestUpdateBasketMessage.STREAM_CODEC, RequestUpdateBasketMessage::handle);
		registrar.playToServer(RequestUpdateOfferMessage.TYPE, RequestUpdateOfferMessage.STREAM_CODEC, RequestUpdateOfferMessage::handle);
		registrar.playToServer(PlaceOrderMessage.TYPE, PlaceOrderMessage.STREAM_CODEC, PlaceOrderMessage::handle);
		registrar.playToServer(RequestUpdateRestockRulesMessage.TYPE, RequestUpdateRestockRulesMessage.STREAM_CODEC, RequestUpdateRestockRulesMessage::handle);
	}
}