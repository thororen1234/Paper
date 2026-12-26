package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExpirableListEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ExpirableListEntry/<init>(T, JsonObject)", "after ExpirableListEntry/<init>(T, JsonObject)/call super", """
                super(checkExpiry(t0, jsonobject), jsonobject);
        """);
        source.insert("tail ExpirableListEntry", """

            // CraftBukkit start
            public String getSource() {
                return this.c;
            }

            public Date getCreated() {
                return this.b;
            }

            private static <T> T checkExpiry(T object, JsonObject jsonobject) {
                Date expires = null;

                try {
                    expires = jsonobject.has("expires") ? a.parse(jsonobject.get("expires").getAsString()) : null;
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
