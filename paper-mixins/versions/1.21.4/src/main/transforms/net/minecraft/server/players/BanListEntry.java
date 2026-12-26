package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BanListEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BanListEntry/<init>(T, JsonObject)", "after BanListEntry/<init>(T, JsonObject)/use user", """
                super(BanListEntry.checkExpiry(user, entryData)); // CraftBukkit
        """);
        source.insert("tail BanListEntry", """

            // CraftBukkit start
            private static <T> T checkExpiry(T object, JsonObject jsonobject) {
                Date expires = null;

                try {
                    expires = jsonobject.has("expires") ? BanListEntry.DATE_FORMAT.parse(jsonobject.get("expires").getAsString()) : null;
                } catch (ParseException ex) {
                    // Guess we don't have a date
                }

                if (expires == null || expires.after(new Date())) {
                    return object;
                } else {
                    return null;
                }
            }
            // CraftBukkit end
        """);
    }
}
