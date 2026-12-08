package dev.ftb.mods.ftbeconomy.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.ftb.mods.ftbeconomy.api.shop.ServerShop;

import java.util.concurrent.CompletableFuture;

public class ServerShopArgumentType implements ArgumentType<ServerShop> {
    @Override
    public ServerShop parse(StringReader reader) throws CommandSyntaxException {
        final int start = reader.getCursor();
        String s = reader.readString();
        return null;
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return ArgumentType.super.listSuggestions(context, builder);
    }
}
