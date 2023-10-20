package dev.ftb.mods.ftbeconomy.api.shop;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public interface TradeOffer {
    UUID getOfferId();

    TradeResourceBundle offering();

    TradeResourceBundle asking();

    default List<? extends Component> getDisplayStrings() {
        return Util.make(new ArrayList<>(), list -> {
            list.add(Component.literal("Offer ID: " + getOfferId()));
            list.add(Component.literal("Offering:"));
            list.addAll(offering().getDisplayStrings());
            list.add(Component.literal("Asking:"));
            list.addAll(asking().getDisplayStrings());
        });
    }
}
