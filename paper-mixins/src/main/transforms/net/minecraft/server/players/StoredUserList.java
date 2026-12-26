package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StoredUserList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("StoredUserList/call newHashMap", """
                private final Map<String, V> map = Maps.newConcurrentMap(); // Paper - Use ConcurrentHashMap in StoredUserList
            """);
        } else {
            source.replace("StoredUserList/map", """
                private final Map<String, V> map = new java.util.concurrent.ConcurrentHashMap<>(); // Paper - Use ConcurrentHashMap in StoredUserList
            """);
        }
        source.replace("before StoredUserList/get(K)/call removeExpired", "after StoredUserList/get(K)/call get", """
                // Paper start - Use ConcurrentHashMap in StoredUserList
                return this.map.computeIfPresent(this.getKeyForUser(user), (key, value) -> {
                    return value.hasExpired() ? null : value;
                });
                // Paper end - Use ConcurrentHashMap in StoredUserList
        """);
        source.insert("before StoredUserList/contains(K)/call containsKey", """
                this.removeExpired(); // CraftBukkit - SPIGOT-7589: Consistently remove expired entries to mirror .get(...)
        """);
        source.insert("before StoredUserList/removeExpired()", "    // Paper start - Use ConcurrentHashMap in StoredUserList\n");
        if (source.version().equals("26.3")) {
            source.replace("before StoredUserList/removeExpired()/call newArrayList", "tail StoredUserList/removeExpired()", """
                    this.map.values().removeIf(StoredUserEntry::hasExpired);
            """);
        } else {
            source.replace("before StoredUserList/removeExpired()/toRemove", "tail StoredUserList/removeExpired()", """
                    this.map.values().removeIf(StoredUserEntry::hasExpired);
            """);
        }
        source.insert("after StoredUserList/removeExpired()", "    // Paper end - Use ConcurrentHashMap in StoredUserList\n");
        source.insert("before StoredUserList/save()/result", "        this.removeExpired(); // Paper - remove expired values before saving\n");
        source.insert("after StoredUserList/load()/enhanced_for_loop", """
                    // Spigot start
                    } catch (com.google.gson.JsonParseException | NullPointerException ex) {
                        File backup = new File(this.file + ".backup");
                        LOGGER.warn("Unable to read file {}, backing it up to {} and creating new copy.", this.file, backup, ex);
                        this.file.renameTo(backup);
                        this.file.delete();
        """);
        source.insert("after StoredUserList/load()/try", "            // Spigot end\n");
    }
}
