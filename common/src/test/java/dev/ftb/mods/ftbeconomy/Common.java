package dev.ftb.mods.ftbeconomy;

import com.google.common.base.Suppliers;
import dev.ftb.mods.ftbeconomy.FakeItemResourceKey.FakeStack;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceTypeRegistry;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.impl.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;

import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

public class Common {
    static final UUID PLAYER1_ID = UUID.fromString("e5d2d00a-c77e-40b2-abb9-95ea6cc5a717");
    static final UUID PLAYER2_ID = UUID.fromString("3b6f5557-b5f9-4265-8c6f-923073b48088");
    static final UUID PLAYER3_ID = UUID.fromString("b11910fb-3562-4907-becd-f71f181f6d38");

    static final Supplier<FakeItemResourceKey> STONE
            = Suppliers.memoize(() -> new FakeItemResourceKey(FakeStack.of("stone")));
    static final Supplier<FakeItemResourceKey> DIAMOND
            = Suppliers.memoize(() -> new FakeItemResourceKey(FakeStack.of("diamond")));
    static final Supplier<FakeItemResourceKey> SWORD
            = Suppliers.memoize(() -> new FakeItemResourceKey(FakeStack.of("sword")));
    static final Supplier<FakeItemResourceKey> ENCH_SWORD
            = Suppliers.memoize(() -> new FakeItemResourceKey(new FakeStack(
                    "sword", Util.make(new CompoundTag(), tag -> tag.putInt("sharpness", 1)))));

    private static boolean inited = false;

    public static void basicInit() {
        if (!inited) {
            FTBEconomyAPI._init(FTBEconomyAPIImpl.INSTANCE);

            TradeResourceTypeRegistry reg = FTBEconomyAPI.api().getTradeResourceTypeRegistry();

            reg.registerTradeResourceKey(FakeItemResourceKey.ID, FakeItemResourceKey.SERIALIZER);
            reg.registerTradeResourceKey(FTBCoinResourceKey.ID, new FTBCoinResourceKey.FTBCoinResourceSerializer());

            inited = true;
        }
    }

    static void clearAndAddTestStock(ResourceStore stock) {
        stock.clear();

        assertTrue(stock.adjustStock(FTBCoinResourceKey.INSTANCE, 500L));
        assertTrue(stock.adjustStock(STONE.get(), 123456L));
        assertTrue(stock.adjustStock(DIAMOND.get(), 10L));
        assertTrue(stock.adjustStock(SWORD.get(), 5L));
        assertTrue(stock.adjustStock(ENCH_SWORD.get(), 1L));

        assertEquals(500L, stock.getStoredAmount(FTBCoinResourceKey.INSTANCE));
        assertEquals(123456L, stock.getStoredAmount(STONE.get()));
        assertEquals(10L, stock.getStoredAmount(DIAMOND.get()));
        assertEquals(5L, stock.getStoredAmount(SWORD.get()));
        assertEquals(1L, stock.getStoredAmount(ENCH_SWORD.get()));
    }
}
