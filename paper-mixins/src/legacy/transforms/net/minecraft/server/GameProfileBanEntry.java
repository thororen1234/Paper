package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameProfileBanEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.14.4 {
        /*source.replace("head GameProfileBanEntry/<init>(GameProfile, Date, String, Date, String)", "tail GameProfileBanEntry/<init>(GameProfile, Date, String, Date, String)", """
                super(gameprofile, date, s, date1, s1); // Spigot
        """);
        *///?}
        source.replace("head GameProfileBanEntry/b(JsonObject)", "before GameProfileBanEntry/b(JsonObject)/s", """
                // Spigot start
                // this whole method has to be reworked to account for the fact Bukkit only accepts UUID bans and gives no way for usernames to be stored!
                UUID uuid = null;
                String name = null;
                if (jsonobject.has("uuid")) {
        """);
        source.replace("after GameProfileBanEntry/b(JsonObject)/s", "after GameProfileBanEntry/b(JsonObject)/uuid", "");
        source.replace("after GameProfileBanEntry/b(JsonObject)/throwable", "tail GameProfileBanEntry/b(JsonObject)/block [4/5]", "");
        source.replace("GameProfileBanEntry/b(JsonObject)/new GameProfile", """
                }
                if ( jsonobject.has("name"))
                {
                    name = jsonobject.get("name").getAsString();
                }
                if ( uuid != null || name != null )
                {
                    return new GameProfile( uuid, name );
        """);
        source.insert("tail GameProfileBanEntry/b(JsonObject)", """
                // Spigot End
        """);
    }
}
