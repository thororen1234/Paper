package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CachedUserNameToIdResolver implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CachedUserNameToIdResolver/operationCount", """
            // Paper start - Fix GameProfileCache concurrency
            protected final java.util.concurrent.locks.ReentrantLock stateLock = new java.util.concurrent.locks.ReentrantLock();
            protected final java.util.concurrent.locks.ReentrantLock lookupLock = new java.util.concurrent.locks.ReentrantLock();
            // Paper end - Fix GameProfileCache concurrency
        """);
        source.insert("before CachedUserNameToIdResolver/safeAdd(CachedUserNameToIdResolver.GameProfileInfo)/call nameAndId", """
                try { this.stateLock.lock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("after CachedUserNameToIdResolver/safeAdd(CachedUserNameToIdResolver.GameProfileInfo)/call id", """
                } finally { this.stateLock.unlock(); } // Paper - Fix GameProfileCache concurrency
        """);
        source.replace("CachedUserNameToIdResolver/lookupGameProfile(GameProfileRepository, String)/call map", """
                final boolean shouldLookup = !org.apache.commons.lang3.StringUtils.isBlank(name) // Paper - Don't lookup a profile with a blank name
                    && io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode(); // Paper - Add setting for proxy online mode status
                Optional<NameAndId> profile = shouldLookup ? profileRepository.findProfileByName(name).map(NameAndId::new) : Optional.empty(); // Paper - Don't lookup a profile with a blank name
        """);
        source.replace("CachedUserNameToIdResolver/createUnknownProfile(String)/call of", """
                return this.resolveOfflineUsers && !io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode() ? Optional.of(NameAndId.createOffline(name)) : Optional.empty(); // Paper - Add setting for proxy online mode status
        """);
        if (source.version().equals("26.3")) {
            source.replace("CachedUserNameToIdResolver/addInternal(NameAndId)/call save", """
                    if (!org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) this.save(true); // Spigot - skip saving if disabled // Paper - Perf: Async GameProfileCache saving
            """);
        } else {
            source.replace("CachedUserNameToIdResolver/addInternal(NameAndId)/call save", """
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().players.saveUserCacheOnStopOnly) this.save(true); // Spigot - skip saving if disabled // Paper - Perf: Async GameProfileCache saving
            """);
        }
        source.insert("before CachedUserNameToIdResolver/get(String)", """
            // Paper start
            @Override
            public @org.jspecify.annotations.Nullable NameAndId getIfCached(final String name) {
                try { this.stateLock.lock(); // Paper - Fix GameProfileCache concurrency
                CachedUserNameToIdResolver.GameProfileInfo entry = this.profilesByName.get(name.toLowerCase(Locale.ROOT));
                if (entry == null) {
                    return null;
                }
                entry.setLastAccess(this.getNextOperation());
                return entry.nameAndId();
                } finally { this.stateLock.unlock(); } // Paper - Fix GameProfileCache concurrency
            }
            // Paper end

        """);
        source.insert("before CachedUserNameToIdResolver/get(String)/profileInfo", """
                boolean stateLocked = true; try { this.stateLock.lock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("before CachedUserNameToIdResolver/get(String)/block [4/7]", """
                    stateLocked = false; this.stateLock.unlock(); // Paper - Fix GameProfileCache concurrency
        """);
        source.replace("CachedUserNameToIdResolver/get(String)/call lookupGameProfile", """
                    Optional<NameAndId> profile;
                    stateLocked = false; this.stateLock.unlock(); // Paper - Fix GameProfileCache concurrency
                    try { this.lookupLock.lock(); // Paper - Fix GameProfileCache concurrency
                        profile = this.lookupGameProfile(this.profileRepository, name); // CraftBukkit - use correct case for offline players
                    } finally { this.lookupLock.unlock(); } // Paper - Fix GameProfileCache concurrency
        """);
        if (source.version().equals("26.3")) {
            source.replace("before CachedUserNameToIdResolver/get(String)/use needsSave [3/3]", "after CachedUserNameToIdResolver/get(String)/call save", """
                    if (needsSave && !org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) { // Spigot - skip saving if disabled
                        this.save(true); // Paper - Perf: Async GameProfileCache saving
            """);
        } else {
            source.replace("before CachedUserNameToIdResolver/get(String)/use needsSave [3/3]", "after CachedUserNameToIdResolver/get(String)/call save", """
                    if (needsSave && !io.papermc.paper.configuration.GlobalConfiguration.get().players.saveUserCacheOnStopOnly) { // Spigot - skip saving if disabled
                        this.save(true); // Paper - Perf: Async GameProfileCache saving
            """);
        }
        source.insert("after CachedUserNameToIdResolver/get(String)/return", """
                } finally { if (stateLocked) { this.stateLock.unlock(); } } // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("before CachedUserNameToIdResolver/get(UUID)/call get", "        try { this.stateLock.lock(); // Paper - Fix GameProfileCache concurrency\n");
        source.insert("after CachedUserNameToIdResolver/get(UUID)/call of", """
                } finally { this.stateLock.unlock(); } // Paper - Fix GameProfileCache concurrency
        """);
        source.insert("before CachedUserNameToIdResolver/load()/e", """
                    // Spigot start
                } catch (com.google.gson.JsonSyntaxException | NullPointerException _) {
                    LOGGER.warn("Usercache.json is corrupted or has bad formatting. Deleting it to prevent further issues.");
                    this.file.delete();
                    // Spigot end
        """);
        source.insert("before CachedUserNameToIdResolver/save()/entryList", """
                // Paper start - Perf: Async GameProfileCache saving
                this.save(false);
            }

            @Override
            public void save(final boolean asyncSave) {
                // Paper end - Perf: Async GameProfileCache saving
        """);
        if (source.version().equals("26.3")) {
            source.replace("CachedUserNameToIdResolver/save()/call add", """
                    this.listTopMRUProfiles(org.spigotmc.SpigotConfig.userCacheCap).forEach(entry -> entryList.add(writeGameProfile(entry, dateFormat))); // Spigot // Paper - Fix GameProfileCache concurrency
            """);
        } else {
            source.replace("CachedUserNameToIdResolver/save()/call add", """
                    this.listTopMRUProfiles(io.papermc.paper.configuration.GlobalConfiguration.get().players.userCacheSize).forEach(entry -> entryList.add(writeGameProfile(entry, dateFormat))); // Spigot // Paper - Fix GameProfileCache concurrency
            """);
        }
        source.insert("before CachedUserNameToIdResolver/save()/call newWriter", "        Runnable save = () -> { // Paper - Perf: Async GameProfileCache saving\n");
        source.insert("after CachedUserNameToIdResolver/save()/try", """
                // Paper start - Perf: Async GameProfileCache saving
                };
                if (asyncSave) {
                    io.papermc.paper.util.MCUtil.scheduleAsyncTask(save);
                } else {
                    save.run();
                }
                // Paper end - Perf: Async GameProfileCache saving
        """);
        source.replace("CachedUserNameToIdResolver/getTopMRUProfiles(int)/call limit", """
                // Paper start - Fix GameProfileCache concurrency
                return this.listTopMRUProfiles(limit).stream();
            }

            private List<CachedUserNameToIdResolver.GameProfileInfo> listTopMRUProfiles(final int limit) {
                try {
                    this.stateLock.lock();
                    return this.profilesByUUID.values()
                        .stream()
                        .sorted(Comparator.comparing(CachedUserNameToIdResolver.GameProfileInfo::lastAccess).reversed())
                        .limit(limit)
                        .toList();
                } finally {
                    this.stateLock.unlock();
                }
        """);
        source.insert("after CachedUserNameToIdResolver/getTopMRUProfiles(int)", "    // Paper end - Fix GameProfileCache concurrency\n");
    }
}
