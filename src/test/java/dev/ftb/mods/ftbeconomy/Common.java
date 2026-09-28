package dev.ftb.mods.ftbeconomy;

import com.google.common.base.Suppliers;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.Account;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKeys;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import dev.ftb.mods.ftbeconomy.shop.AbstractShop;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

public class Common {
    static final UUID PLAYER1_ID = UUID.fromString("e5d2d00a-c77e-40b2-abb9-95ea6cc5a717");
    static final UUID PLAYER2_ID = UUID.fromString("3b6f5557-b5f9-4265-8c6f-923073b48088");
    static final UUID PLAYER3_ID = UUID.fromString("b11910fb-3562-4907-becd-f71f181f6d38");

    static final List<UUID> PLAYER_IDS = List.of(PLAYER1_ID, PLAYER2_ID, PLAYER3_ID);

    static final Supplier<ItemTradeResourceKey> STONE
            = Suppliers.memoize(() -> new ItemTradeResourceKey(Items.STONE));
    static final Supplier<ItemTradeResourceKey> DIAMOND
            = Suppliers.memoize(() -> new ItemTradeResourceKey(Items.DIAMOND));
    static final Supplier<ItemTradeResourceKey> SWORD
            = Suppliers.memoize(() -> new ItemTradeResourceKey(Items.IRON_SWORD));
    static final Supplier<ItemTradeResourceKey> ENCH_SWORD
            = Suppliers.memoize(() -> new ItemTradeResourceKey(sharpness1Sword()));

//    private static boolean inited = false;

    private static ItemStack sharpness1Sword() {
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            FTBEconomy.LOGGER.error("can't create a sharpness 1 test enchantment, server not running?");
            return sword;
        }
        var e = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        e.set(server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 1);
        EnchantmentHelper.setEnchantments(sword, e.toImmutable());
        return sword;
    }

    static FTBEconomyAPI.API basicInit() {
//        if (!inited) {
//            FTBEconomyAPI._init(FTBEconomyAPIImpl.INSTANCE);
//
//            TradeResourceTypeRegistry reg = FTBEconomyAPI.api().getTradeResourceTypeRegistry();
//
//            reg.registerTradeResourceKey(FakeItemResourceKey.ID, FakeItemResourceKey.SERIALIZER);
//            reg.registerTradeResourceKey(FTBCoinResourceKey.ID, FTBCoinResourceKey.SERIALIZER, PlayerCoinTransferHandler.INSTANCE);
//
//            TradeOfferEvent.TRADE_OFFER_WITHDRAWN.register(ShopManagerImpl.INSTANCE::onOfferWithdrawn);
//
//            inited = true;
//        }
        return FTBEconomyAPI.api();
    }

    static void setupTestEnvironment() {
        // reset everything to a known state
        PLAYER_IDS.forEach(p -> clearAccount(PlayerAccount.forPlayer(p)));
        PLAYER_IDS.forEach(p -> {
            clearAccount(PlayerAccount.forPlayer(p));
            ((AbstractShop) Shop.forPlayer(p)).clearAll();
            PurchasingAgent.forPlayer(p).clearBasket();
        });

        addTestStock1(Shop.forPlayer(PLAYER1_ID).getStock());
        addTestStock2(Shop.forPlayer(PLAYER2_ID).getStock());

        PlayerAccount.forPlayer(PLAYER2_ID).depositFunds(20_000L);
        PlayerAccount.forPlayer(PLAYER3_ID).depositFunds(300L);

        addTestOffer1(Shop.forPlayer(PLAYER1_ID));
        addTestOffer2(Shop.forPlayer(PLAYER1_ID));
    }

    private static void clearAccount(Account account) {
        if (account.getBalance() > 0L) {
            account.withdrawFunds(account.getBalance());
        }
    }

    static void addTestStock1(ResourceStore stock) {
        assertTrue(stock.adjustStock(FTBCoinResourceKey.INSTANCE, 500L));
        assertTrue(stock.adjustStock(STONE.get(), 123456L));
        assertTrue(stock.adjustStock(DIAMOND.get(), 10L));
        assertTrue(stock.adjustStock(SWORD.get(), 5L));
        assertTrue(stock.adjustStock(ENCH_SWORD.get(), 1L));

        assertEquals(500L, stock.getStoredAmount(TradeResourceKeys.ftbCoin()));
        assertEquals(123456L, stock.getStoredAmount(STONE.get()));
        assertEquals(10L, stock.getStoredAmount(DIAMOND.get()));
        assertEquals(5L, stock.getStoredAmount(SWORD.get()));
        assertEquals(1L, stock.getStoredAmount(ENCH_SWORD.get()));
    }

    private static void addTestStock2(ResourceStore stock) {
        stock.adjustStock(FTBCoinResourceKey.INSTANCE, 100_000L);
        stock.adjustStock(Common.DIAMOND.get(), 10L);
        stock.adjustStock(Common.SWORD.get(), 1L);

        assertEquals(100_000L, stock.getStoredAmount(TradeResourceKeys.ftbCoin()));
        assertEquals(10L, stock.getStoredAmount(DIAMOND.get()));
        assertEquals(1L, stock.getStoredAmount(SWORD.get()));
    }

    static void addTestOffer1(Shop shop) {
        TradeResourceBundle offering = TradeResourceBundle.of(List.of(
                Shipment.of(Common.STONE.get(), 500L)
        ));
        TradeResourceBundle asking = TradeResourceBundle.of(List.of(
                Shipment.of(Common.DIAMOND.get(), 1L),
                Shipment.of(FTBCoinResourceKey.INSTANCE, 500L)
        ));
        Optional<TradeOffer> offer = shop.addOffer(offering, asking);
        assertTrue(offer.isPresent());
    }

    static void addTestOffer2(Shop shop) {
        TradeResourceBundle offering = TradeResourceBundle.of(List.of(
                Shipment.of(Common.ENCH_SWORD.get(), 1L)
        ));
        TradeResourceBundle asking = TradeResourceBundle.of(List.of(
                Shipment.of(Common.SWORD.get(), 1L),
                Shipment.of(FTBCoinResourceKey.INSTANCE, 100_000L)
        ));
        Optional<TradeOffer> offer = shop.addOffer(offering, asking);
        assertTrue(offer.isPresent());
    }
}
