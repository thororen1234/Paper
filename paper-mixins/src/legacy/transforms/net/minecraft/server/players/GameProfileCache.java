package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameProfileCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GameProfileCache/<init>(GameProfileRepository, File)", """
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
        source.replace("before GameProfileCache/add(GameProfile)/if", "tail GameProfileCache/add(GameProfile)", """
                if( !org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly ) this.save(true); // Spigot - skip saving if disabled // Paper - Perf: Async GameProfileCache saving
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
        source.insert(
            //? if >= 1.21.3 {
            "before GameProfileCache/get(String)/use s1",
            //?} else {
            /*"after GameProfileCache/get(String)/s1",
            *///?}
            """
                boolean stateLocked = true; try { this.stateLock.lock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("after GameProfileCache/get(String)/call of", """
                    stateLocked = false; this.stateLock.unlock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("before GameProfileCache/get(String)/call lookupGameProfile", """
                    stateLocked = false; this.stateLock.unlock(); // Paper - Fix GameProfileCache concurrency
                    try { this.lookupLock.lock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("before GameProfileCache/get(String)/call isPresent", """
                    } finally { this.lookupLock.unlock(); } // Paper - Fix GameProfileCache concurrency
        """);
        source.replace("GameProfileCache/get(String)/call save", """
                    this.save(true); // Paper - Perf: Async GameProfileCache saving
        """);
        source.insert("tail GameProfileCache/get(String)", """
                } finally { if (stateLocked) {  this.stateLock.unlock(); } } // Paper - Fix GameProfileCache concurrency
        """);
        source.replace("GameProfileCache/getAsync(String)/optional", """
                        }, Util.PROFILE_EXECUTOR).whenCompleteAsync((optional, throwable) -> { // Paper - don't submit BLOCKING PROFILE LOOKUPS to the world gen thread
        """);
        source.insert("head GameProfileCache/get(UUID)", """
                try { this.stateLock.lock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("tail GameProfileCache/get(UUID)", """
                } finally { this.stateLock.unlock(); } // Paper - Fix GameProfileCache concurrency
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before GameProfileCache/save()", "after GameProfileCache/save()/modifiers",
            //?} else {
            /*"before GameProfileCache/save()", "head GameProfileCache/save()",
            *///?}
            """
            public void save(boolean asyncSave) { // Paper - Perf: Async GameProfileCache saving
        """);
        source.replace(
            //? if >= 1.21.3 {
            "GameProfileCache/save()/use org",
            //?} else {
            /*"before GameProfileCache/save()/call forEach", "before GameProfileCache/save()/call add",
            *///?}
            """
                this.listTopMRUProfiles(org.spigotmc.SpigotConfig.userCacheCap).forEach((usercache_usercacheentry) -> { // Spigot // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("after GameProfileCache/save()/s", """
                Runnable save = () -> { // Paper - Perf: Async GameProfileCache saving
        """);
        source.insert("after GameProfileCache/save()/try [1/3]", """
                // Paper start - Perf: Async GameProfileCache saving
                };
                if (asyncSave) {
                    io.papermc.paper.util.MCUtil.scheduleAsyncTask(save);
                } else {
                    save.run();
                }
                // Paper end - Perf: Async GameProfileCache saving
        """);
        source.replace("head GameProfileCache/getTopMRUProfiles(int)", "tail GameProfileCache/getTopMRUProfiles(int)",
        //? if >= 1.21.3 {
            """
                // Paper start - Fix GameProfileCache concurrency
                return this.listTopMRUProfiles(limit).stream();
            }

            private List<GameProfileCache.GameProfileInfo> listTopMRUProfiles(int limit) {
                try {
                    this.stateLock.lock();
                    return this.profilesByUUID.values().stream().sorted(Comparator.comparing(GameProfileCache.GameProfileInfo::getLastAccess).reversed()).limit(limit).toList();
                } finally {
                    this.stateLock.unlock();
                }
        """);
        //?} else {
        /*    """
                // Paper start - Fix GameProfileCache concurrency
                return this.listTopMRUProfiles(limit).stream();
        """);
        *///?}
        source.insert("after GameProfileCache/getTopMRUProfiles(int)",
        //? if >= 1.21.3 {
            """
            // Paper end - Fix GameProfileCache concurrency
        """);
        //?} else {
        /*    """

            private List<GameProfileCache.GameProfileInfo> listTopMRUProfiles(int limit) {
                try {
                    this.stateLock.lock();
                    return this.profilesByUUID.values().stream().sorted(Comparator.comparing(GameProfileCache.GameProfileInfo::getLastAccess).reversed()).limit(limit).toList();
                } finally {
                    this.stateLock.unlock();
                }
            }
            // Paper end - Fix GameProfileCache concurrency
        """);
        *///?}
    }
}
