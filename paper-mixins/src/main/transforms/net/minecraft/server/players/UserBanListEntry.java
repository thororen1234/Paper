package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UserBanListEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("UserBanListEntry/<init>(JsonObject)/call super", "        super(parseNameAndId(object), object);\n");
        source.insert("after UserBanListEntry/getDisplayName()", """

            // Spigot start
            // This is a modified version of NameAndId.fromJson specifically for UserBanListEntry
            @Nullable
            private static NameAndId parseNameAndId(JsonObject json) {
                // this whole method has to be reworked to account for the fact Bukkit only accepts UUID bans and gives no way for usernames to be stored!
                java.util.UUID uuid = null;
                String name = null;
                if (json.has("uuid")) {
                    String asString = json.get("uuid").getAsString();

                    try {
                        uuid = java.util.UUID.fromString(asString);
                    } catch (Throwable var4) {
                    }

                }
                if (json.has("name")) {
                    name = json.get("name").getAsString();
                }
                if (uuid != null || name != null) {
                    return new NameAndId(uuid, name);
                } else {
                    return null;
                }
            }
            // Spigot end
        """);
    }
}
