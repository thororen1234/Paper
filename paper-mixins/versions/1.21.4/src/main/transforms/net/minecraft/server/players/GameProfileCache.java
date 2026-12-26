package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameProfileCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after GameProfileCache/executor", """
            // Paper start - Fix GameProfileCache concurrency
            protected final java.util.concurrent.locks.ReentrantLock stateLock = new java.util.concurrent.locks.ReentrantLock();
            protected final java.util.concurrent.locks.ReentrantLock lookupLock = new java.util.concurrent.locks.ReentrantLock();
            // Paper end - Fix GameProfileCache concurrency
        """);
        source.insert("head GameProfileCache/safeAdd(GameProfileCache.GameProfileInfo)", """
                try { this.stateLock.lock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("tail GameProfileCache/safeAdd(GameProfileCache.GameProfileInfo)", """
                } finally { this.stateLock.unlock(); } // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("before GameProfileCache/lookupGameProfile(GameProfileRepository, String)/new_array", """
                    if (!org.apache.commons.lang3.StringUtils.isBlank(name) // Paper - Don't lookup a profile with a blank name
                        && io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode()) // Paper - Add setting for proxy online mode status
        """);
        source.replace("head GameProfileCache/usesAuthentication()", "tail GameProfileCache/usesAuthentication()", """
                return io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode(); // Paper - Add setting for proxy online mode status
        """);
        source.replace("before GameProfileCache/add(GameProfile)/call save", "tail GameProfileCache/add(GameProfile)", """
                if (!org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) this.save(true); // Spigot - skip saving if disabled // Paper - Perf: Async GameProfileCache saving
        """);
        source.insert("before GameProfileCache/get(String)", """
            // Paper start
            public @Nullable GameProfile getProfileIfCached(String name) {
                try { this.stateLock.lock(); // Paper - Fix GameProfileCache concurrency
                GameProfileCache.GameProfileInfo entry = this.profilesByName.get(name.toLowerCase(Locale.ROOT));
                if (entry == null) {
                    return null;
                }
                entry.setLastAccess(this.getNextOperation());
                return entry.getProfile();
                } finally { this.stateLock.unlock(); } // Paper - Fix GameProfileCache concurrency
            }
            // Paper end

        """);
        source.insert("before GameProfileCache/get(String)/gameProfileInfo", """
                boolean stateLocked = true; try { this.stateLock.lock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("after GameProfileCache/get(String)/call of", """
                    stateLocked = false; this.stateLock.unlock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.replace("GameProfileCache/get(String)/use lookupGameProfile", """
                    stateLocked = false; this.stateLock.unlock(); // Paper - Fix GameProfileCache concurrency
                    try { this.lookupLock.lock(); // Paper - Fix GameProfileCache concurrency
                    optional = lookupGameProfile(this.profileRepository, name); // CraftBukkit - use correct case for offline players
                    } finally { this.lookupLock.unlock(); } // Paper - Fix GameProfileCache concurrency
        """);
        source.replace("before GameProfileCache/get(String)/if [4/4]", "after GameProfileCache/get(String)/call save", """
                if (flag && !org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) { // Spigot - skip saving if disabled
                    this.save(true); // Paper - Perf: Async GameProfileCache saving
        """);
        source.insert("tail GameProfileCache/get(String)", """
                } finally { if (stateLocked) {  this.stateLock.unlock(); } } // Paper - Fix GameProfileCache concurrency
        """);
        source.replace("GameProfileCache/getAsync(String)/use Util", """
                                () -> this.get(name), Util.PROFILE_EXECUTOR // Paper - don't submit BLOCKING PROFILE LOOKUPS to the world gen thread
        """);
        source.insert("head GameProfileCache/get(UUID)", """
                try { this.stateLock.lock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("tail GameProfileCache/get(UUID)", """
                } finally { this.stateLock.unlock(); } // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("before GameProfileCache/load()/var8", """
                // Spigot start
                } catch (com.google.gson.JsonSyntaxException | NullPointerException ex) {
                    LOGGER.warn( "Usercache.json is corrupted or has bad formatting. Deleting it to prevent further issues." );
                    this.file.delete();
                // Spigot end
        """);
        source.replace("before GameProfileCache/save()", "after GameProfileCache/save()/modifiers", """
            public void save(boolean asyncSave) { // Paper - Perf: Async GameProfileCache saving
        """);
        source.replace("GameProfileCache/save()/info", """
                this.listTopMRUProfiles(org.spigotmc.SpigotConfig.userCacheCap).forEach((info) -> jsonArray.add(writeGameProfile(info, dateFormat))); // Spigot // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("after GameProfileCache/save()/string", """
                Runnable save = () -> { // Paper - Perf: Async GameProfileCache saving
        """);
        source.insert("tail GameProfileCache/save()", """
                // Paper start - Perf: Async GameProfileCache saving
                };
                if (asyncSave) {
                    io.papermc.paper.util.MCUtil.scheduleAsyncTask(save);
                } else {
                    save.run();
                }
                // Paper end - Perf: Async GameProfileCache saving
        """);
        source.replace("head GameProfileCache/getTopMRUProfiles(int)", "tail GameProfileCache/getTopMRUProfiles(int)", """
               // Paper start - Fix GameProfileCache concurrency
               return this.listTopMRUProfiles(limit).stream();
            }

            private List<GameProfileCache.GameProfileInfo> listTopMRUProfiles(int limit) {
                try {
                    this.stateLock.lock();
                    return this.profilesByUUID.values()
                        .stream()
                        .sorted(Comparator.comparing(GameProfileCache.GameProfileInfo::getLastAccess).reversed())
                        .limit(limit)
                        .toList();
                } finally {
                    this.stateLock.unlock();
                }
        """);
        source.insert("after GameProfileCache/getTopMRUProfiles(int)", """
            // Paper end - Fix GameProfileCache concurrency
        """);
    }
}
