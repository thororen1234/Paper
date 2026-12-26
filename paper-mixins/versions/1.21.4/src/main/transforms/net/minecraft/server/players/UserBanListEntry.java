package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UserBanListEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before UserBanListEntry/createGameProfile(JsonObject)/if", "after UserBanListEntry/createGameProfile(JsonObject)/call has", """
                // Spigot start
                // this whole method has to be reworked to account for the fact Bukkit only accepts UUID bans and gives no way for usernames to be stored!
                UUID uuid = null;
                String name = null;
                if (json.has("uuid")) {
        """);
        source.replace("UserBanListEntry/createGameProfile(JsonObject)/uuid", "");
        source.replace("after UserBanListEntry/createGameProfile(JsonObject)/var4", "tail UserBanListEntry/createGameProfile(JsonObject)/block [4/5]", "");
        source.replace("UserBanListEntry/createGameProfile(JsonObject)/new GameProfile", """
                }
                if (json.has("name")) {
                    name = json.get("name").getAsString();
                }
                if (uuid != null || name != null) {
                    return new GameProfile(uuid, name);
        """);
        source.insert("tail UserBanListEntry/createGameProfile(JsonObject)", """
                // Spigot end
        """);
    }
}
