package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.simple.MessageType;
import dev.architectury.networking.simple.SimpleNetworkManager;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftblibrary.util.NetworkHelper;

public class FTBEconomyNet {
	SimpleNetworkManager NET = SimpleNetworkManager.create(FTBEconomy.MOD_ID);

//	MessageType SYNC_STOCK = NET.registerS2C("sync_stock", SyncResourcesMessage::new);
	MessageType SYNC_BASKET = NET.registerS2C("sync_basket", SyncBasketMessage::new);
	MessageType SYNC_TRADE_OFFERS = NET.registerS2C("sync_trade_offers", SyncTradeOffersMessage::new);
	MessageType OPEN_SHOP_SELECT = NET.registerS2C("open_shop_select", OpenShopSelectMessage::new);
	MessageType OPEN_NON_MENU_SCREEN = NET.registerS2C("open_basket_manager", OpenNonMenuScreenMessage::new);

	MessageType EJECT_STOCK = NET.registerC2S("eject_stock", EjectStockMessage::new);
	MessageType EXTRACT_STOCK = NET.registerC2S("extract_stock", ExtractStockMessage::new);
	MessageType REQUEST_GUI_CHANGE = NET.registerC2S("request_shop_select", RequestGUIChangeMessage::new);
	//	MessageType CHANGE_SHOP = NET.registerC2S("change_shop", ChangeShopMessage::new);
	MessageType REQUEST_WITHDRAW_OFFER = NET.registerC2S("request_withdraw_offer", RequestWithdrawOfferMessage::new);
	MessageType REQUEST_UPDATE_BASKET = NET.registerC2S("request_update_basket", RequestUpdateBasket::new);
	MessageType PLACE_ORDER = NET.registerC2S("place_order", PlaceOrderMessage::new);

    public static void init() {
		NetworkHelper.registerC2S(ChangeShopMessage.TYPE, ChangeShopMessage.STREAM_CODEC, ChangeShopMessage::handle);
		NetworkHelper.registerC2S(SyncResourcesMessage.TYPE, SyncResourcesMessage.STREAM_CODEC, SyncResourcesMessage::handle);
	}
}