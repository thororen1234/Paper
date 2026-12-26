package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StoredUserList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "StoredUserList/map",
            //?} else {
            /*"after StoredUserList/file", "after StoredUserList/map",
            *///?}
            """
            private final Map<String, V> map = Maps.newConcurrentMap(); // Paper - Use ConcurrentHashMap in JsonList
        """);
        source.replace(
            //? if >= 1.21.3 {
            "head StoredUserList/get(K)/block", "tail StoredUserList/get(K)",
            //?} else {
            /*"after StoredUserList/get(K)/key", "tail StoredUserList/get(K)",
            *///?}
            """
                // Paper start - Use ConcurrentHashMap in JsonList
                return (V) this.map.computeIfPresent(this.getKeyForUser(key), (k, v) -> {
                    return v.hasExpired() ? null : v;
                });
                // Paper end - Use ConcurrentHashMap in JsonList
        """);
        source.replace("head StoredUserList/isEmpty()", "tail StoredUserList/isEmpty()", """
                return this.map.isEmpty(); // Paper - Use ConcurrentHashMap in JsonList
        """);
        source.replace("head StoredUserList/removeExpired()", "tail StoredUserList/removeExpired()", """
                this.map.values().removeIf(StoredUserEntry::hasExpired); // Paper - Use ConcurrentHashMap in JsonList
        """);
        source.insert("head StoredUserList/save()", """
                this.removeExpired(); // Paper - remove expired values before saving
        """);
    }
}
