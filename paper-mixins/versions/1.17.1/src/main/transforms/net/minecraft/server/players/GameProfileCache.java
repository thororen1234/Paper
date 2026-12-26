package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameProfileCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GameProfileCache/<init>(GameProfileRepository, File)", """
            // Paper start
            protected final java.util.concurrent.locks.ReentrantLock stateLock = new java.util.concurrent.locks.ReentrantLock();
            protected final java.util.concurrent.locks.ReentrantLock lookupLock = new java.util.concurrent.locks.ReentrantLock();
            // Paper end

        """);
        source.insert("head GameProfileCache/safeAdd(GameProfileCache.GameProfileInfo)", """
                try { this.stateLock.lock(); // Paper - allow better concurrency
        """);
        source.insert("after GameProfileCache/safeAdd(GameProfileCache.GameProfileInfo)/if [2/2]", """
                } finally { this.stateLock.unlock(); } // Paper - allow better concurrency
        """);
        source.insert("before GameProfileCache/lookupGameProfile(GameProfileRepository, String)/new_array", """
                if (com.destroystokyo.paper.PaperConfig.isProxyOnlineMode()) // Paper - only run in online mode - 100 COL
        """);
        source.replace("before GameProfileCache/lookupGameProfile(GameProfileRepository, String)/if", "before GameProfileCache/lookupGameProfile(GameProfileRepository, String)/uuid", """
                if (!GameProfileCache.usesAuthentication() && gameprofile == null && !org.apache.commons.lang3.StringUtils.isBlank(name)) { // Paper - Don't lookup a profile with a blank name
        """);
        source.replace("head GameProfileCache/usesAuthentication()", "tail GameProfileCache/usesAuthentication()", """
                return com.destroystokyo.paper.PaperConfig.isProxyOnlineMode(); // Paper
        """);
        source.replace("before GameProfileCache/add(GameProfile)", "head GameProfileCache/add(GameProfile)", """
            public void add(GameProfile profile) { // Paper - synchronize // Paper - allow better concurrency
        """);
        source.replace("before GameProfileCache/add(GameProfile)/if", "tail GameProfileCache/add(GameProfile)", """
                if( !org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly ) this.save(true); // Spigot - skip saving if disabled // Paper - async
        """);
        source.replace("before GameProfileCache/get(String)", "head GameProfileCache/get(String)", """
            // Paper start
            @Nullable public GameProfile getProfileIfCached(String name) {
                GameProfileCache.GameProfileInfo entry = this.profilesByName.get(name.toLowerCase(Locale.ROOT));
                return entry == null ? null : entry.getProfile();
            }
            // Paper end

            public Optional<GameProfile> get(String name) { // Paper - synchronize // Paper start - allow better concurrency
        """);
        source.insert("after GameProfileCache/get(String)/s1", """
                boolean stateLocked = true; try { this.stateLock.lock(); // Paper - allow better concurrency
        """);
        source.insert("after GameProfileCache/get(String)/call of", """
                    stateLocked = false; this.stateLock.unlock(); // Paper - allow better concurrency
        """);
        source.insert("before GameProfileCache/get(String)/call lookupGameProfile", """
                    stateLocked = false; this.stateLock.unlock(); // Paper - allow better concurrency
                    try { this.lookupLock.lock(); // Paper - allow better concurrency
        """);
        source.insert("before GameProfileCache/get(String)/call isPresent", """
                    } finally { this.lookupLock.unlock(); } // Paper - allow better concurrency
        """);
        source.replace("GameProfileCache/get(String)/call save", """
                    this.save(true); // Paper
        """);
        source.insert("tail GameProfileCache/get(String)", """
                } finally { if (stateLocked) {  this.stateLock.unlock(); } } // Paper - allow better concurrency
        """);
        source.replace("after GameProfileCache/getAsync(String, Consumer<Optional<GameProfile>>)/return", "before GameProfileCache/getAsync(String, Consumer<Optional<GameProfile>>)/call remove", """
                        }, Util.PROFILE_EXECUTOR).whenCompleteAsync((optional, throwable) -> { // Paper - not a good idea to use BLOCKING OPERATIONS on the worldgen executor
        """);
        source.insert("head GameProfileCache/get(UUID)", """
                try { this.stateLock.lock(); // Paper - allow better concurrency
        """);
        source.insert("tail GameProfileCache/get(UUID)", """
                } finally { this.stateLock.unlock(); } // Paper - allow better concurrency
        """);
        source.replace("before GameProfileCache/save()", "head GameProfileCache/save()", """
            public void save(boolean asyncSave) { // Paper
        """);
        source.insert("after GameProfileCache/save()/s", """
                Runnable save = () -> { // Paper
        """);
        source.replace("after GameProfileCache/save()/try [1/3]", "tail GameProfileCache/save()", """
                // Paper start
                };
                if (asyncSave) {
                    net.minecraft.server.MCUtil.scheduleAsyncTask(save);
                } else {
                    save.run();
                }
                // Paper end
        """);
        source.insert("head GameProfileCache/getTopMRUProfiles(int)", """
                try { this.stateLock.lock(); // Paper - allow better concurrency
        """);
        source.insert("tail GameProfileCache/getTopMRUProfiles(int)", """
                } finally { this.stateLock.unlock(); } // Paper - allow better concurrency
        """);
    }
}
