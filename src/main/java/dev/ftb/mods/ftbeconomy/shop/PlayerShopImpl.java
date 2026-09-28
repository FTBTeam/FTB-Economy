package dev.ftb.mods.ftbeconomy.shop;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.shop.PlayerShop;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.impl.FTBEconomyAPIImpl;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.GameProfileCache;

import java.util.Map;
import java.util.UUID;

public class PlayerShopImpl extends AbstractShop implements PlayerShop {
    public static final String PLAYER_PATH = "player";

    public static final Codec<PlayerShopImpl> CODEC = RecordCodecBuilder.create(
            builder -> baseShopFields(builder).apply(builder, PlayerShopImpl::new)
    );

    private String displayName = null;

    public PlayerShopImpl(UUID ownerId) {
        super(ownerId);
    }

    private PlayerShopImpl(UUID ownerId, ResourceStore stock, ResourceStore paymentReceived, ResourceStore playerPending, Map<UUID, ResourceStore> reserved, Map<Long, TradeOfferImpl> offers) {
        super(ownerId, stock, paymentReceived, playerPending, reserved, offers);
    }

    public static PlayerShopImpl fromNBT(CompoundTag tag, HolderLookup.Provider registryAccess) {
        return CODEC.parse(registryAccess.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow();

//        PlayerShopImpl shop = AbstractShop.fromNBT(tag, PlayerShopImpl::new);
//
//        // TODO player shop specific fields
//
//        return shop;
    }

    public Tag toNBT(HolderLookup.Provider registryAccess) {
        return CODEC.encodeStart(registryAccess.createSerializationContext(NbtOps.INSTANCE), this).getOrThrow();

//        CompoundTag tag = super.toNBT(CODEC);
//
//        // TODO player shop specific fields
//
//        return tag;
    }

    @Override
    protected String getSaveSubPath() {
        return PLAYER_PATH;
    }

    @Override
    public String getDisplayName() {
        if (displayName == null) {
            FTBEconomyAPIImpl.INSTANCE.getServer()
                    .ifPresent(server -> {
                        GameProfileCache cache = server.getProfileCache();
                        if (cache != null) {
                            displayName = cache.get(getOwnerId())
                                    .map(GameProfile::getName).orElse("<?>");
                        } else {
                            displayName = "<?>";
                        }
                    });
        }
        return displayName;
    }

    @Override
    public void tryDeliverPendingResources(MinecraftServer server) {
        ServerPlayer sp = server.getPlayerList().getPlayer(getOwnerId());
        if (sp != null) {
            ResourceStore pending = getPlayerPendingStore();
            pending.getAllStored().forEach((key, amount) -> {
                key.createShipment(amount).deliverToPlayer(sp, false)
                        .onSuccess(transferContext -> {
                            pending.adjustStock(key, -transferContext.transferred());
                            transferContext.apply();
                            sp.getInventory().setChanged();
                        });
            });
        }
    }
}
