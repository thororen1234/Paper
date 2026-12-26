package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UserCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.insert("after use javax", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("after UserCache/b", "after UserCache/c", """
            private final Map<String, UserCache.UserCacheEntry> c = Maps.newConcurrentMap();private final Map<String, UserCache.UserCacheEntry> nameCache = c; // Paper - OBFHELPER // Paper
        """);
        source.replace("head UserCache/a(GameProfileRepository, String)/anonymous/onProfileLookupFailed(GameProfile, Exception)", "tail UserCache/a(GameProfileRepository, String)/anonymous/onProfileLookupFailed(GameProfile, Exception)", """
                        atomicreference.set(null); // CraftBukkit - decompile error
        """);
        source.insert("before UserCache/a(GameProfileRepository, String)/new_array", """
                if (com.destroystokyo.paper.PaperConfig.isProxyOnlineMode()) // Paper - only run in online mode - 100 COL
        """);
        source.replace("before UserCache/a(GameProfileRepository, String)/if", "before UserCache/a(GameProfileRepository, String)/uuid", """
                if (!c() && gameprofile == null && !org.apache.commons.lang3.StringUtils.isBlank(s)) { // Paper - Don't lookup a profile with a blank name
        """);
        source.replace("head UserCache/c()", "tail UserCache/c()", """
                return com.destroystokyo.paper.PaperConfig.isProxyOnlineMode(); // Paper
        """);
        source.replace("before UserCache/a(GameProfile)", "head UserCache/a(GameProfile)", """
            public void saveProfile(GameProfile gameprofile) { a(gameprofile); } // Paper - OBFHELPER
            public synchronized void a(GameProfile gameprofile) { // Paper - synchronize
        """);
        source.replace("after UserCache/a(GameProfile)/call a", "tail UserCache/a(GameProfile)", """
                if( !org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly ) this.b(true); // Spigot - skip saving if disabled // Paper - async
        """);
        source.replace("head UserCache/getProfile(String)", "after UserCache/getProfile(String)/s", """
            public synchronized GameProfile getProfile(String s) { // Paper - synchronize
        """);
        source.replace("UserCache/getProfile(String)/use a", """
                    gameprofile = a(this.e, s); // Spigot - use correct case for offline players
        """);
        source.replace("before UserCache/getProfile(String)/if [4/4]", "after UserCache/getProfile(String)/call b", """
                if (flag && !org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) { // Spigot - skip saving if disabled
                    this.b(true); // Paper
        """);
        source.insert("after UserCache/getProfile(String)", """

            // Paper start
            @Nullable public GameProfile getProfileIfCached(String name) {
                UserCache.UserCacheEntry entry = this.nameCache.get(name.toLowerCase(Locale.ROOT));
                return entry == null ? null : entry.getProfile();
            }
            // Paper end
        """);
        source.insert("before UserCache/a()/union_type", """
                // Spigot Start
                } catch (com.google.gson.JsonSyntaxException | NullPointerException ex) {
                    JsonList.LOGGER.warn( "Usercache.json is corrupted or has bad formatting. Deleting it to prevent further issues." );
                    this.g.delete();
                // Spigot End
        """);
        source.replace("before UserCache/b()", "head UserCache/b()", """
            public void save(boolean asyncSave) { b(asyncSave); } // Paper - OBFHELPER
            public void b(boolean asyncSave) { // Paper
        """);
        source.replace("before UserCache/b()/int_literal", "before UserCache/b()/call add", """
                this.a(org.spigotmc.SpigotConfig.userCacheCap).forEach((usercache_usercacheentry) -> { // Spigot
        """);
        source.insert("after UserCache/b()/s", """
                Runnable save = () -> { // Paper
        """);
        source.insert("after UserCache/b()/try [1/3]", """
                // Paper start
                };
                if (asyncSave) {
                    MCUtil.scheduleAsyncTask(save);
                } else {
                    save.run();
                }
                // Paper end
        """);
        source.replace("UserCache/UserCacheEntry/a", """
                private final GameProfile a;public GameProfile getProfile() { return a; } // Paper - OBFHELPER
        """);
    }
}
