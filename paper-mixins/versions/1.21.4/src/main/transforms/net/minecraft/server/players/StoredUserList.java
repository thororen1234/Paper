package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StoredUserList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StoredUserList/map", """
            private final Map<String, V> map = Maps.newConcurrentMap(); // Paper - Use ConcurrentHashMap in JsonList
        """);
        source.replace("head StoredUserList/get(K)/block", "tail StoredUserList/get(K)", """
                // Paper start - Use ConcurrentHashMap in JsonList
                return this.map.computeIfPresent(this.getKeyForUser(obj), (k, v) -> {
                    return v.hasExpired() ? null : v;
                });
                // Paper end - Use ConcurrentHashMap in JsonList
        """);
        source.replace("head StoredUserList/isEmpty()", "tail StoredUserList/isEmpty()", """
                return this.map.isEmpty(); // Paper - Use ConcurrentHashMap in JsonList
        """);
        source.insert("head StoredUserList/contains(K)", """
                this.removeExpired(); // CraftBukkit - SPIGOT-7589: Consistently remove expired entries to mirror .get(...)
        """);
        source.replace("head StoredUserList/removeExpired()", "tail StoredUserList/removeExpired()", """
                this.map.values().removeIf(StoredUserEntry::hasExpired); // Paper - Use ConcurrentHashMap in JsonList
        """);
        source.insert("head StoredUserList/save()", """
                this.removeExpired(); // Paper - remove expired values before saving
        """);
        source.insert("after StoredUserList/load()/enhanced_for_loop", """
                    // Spigot start
                    } catch (com.google.gson.JsonParseException | NullPointerException ex) {
                        File backup = new File(this.file + ".backup");
                        LOGGER.warn("Unable to read file {}, backing it up to {} and creating new copy.", this.file, backup, ex);
                        this.file.renameTo(backup);
                        this.file.delete();
        """);
        source.insert("after StoredUserList/load()/try", """
                    // Spigot end
        """);
    }
}
