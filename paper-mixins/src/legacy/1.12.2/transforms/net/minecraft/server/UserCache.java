package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UserCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after UserCache/c", "after UserCache/d", """
            private final Map<String, UserCache.UserCacheEntry> d = Maps.newHashMap();private final Map<String, UserCache.UserCacheEntry> nameCache = d; // Paper - OBFHELPER
        """);
        source.replace("after UserCache/e", "after UserCache/f", """
            private final Deque<GameProfile> f = new java.util.concurrent.LinkedBlockingDeque<GameProfile>(); // CraftBukkit
        """);
        source.replace("before UserCache/a(GameProfileRepository, String)/if", "before UserCache/a(GameProfileRepository, String)/uuid", """
                if (!d() && agameprofile[0] == null && !org.apache.commons.lang3.StringUtils.isBlank(s)) { // Paper - Don't lookup a profile with a blank name
        """);
        source.replace("before UserCache/a(GameProfile, Date)", "head UserCache/a(GameProfile, Date)", """
            private synchronized void a(GameProfile gameprofile, Date date) { // Paper - synchronize
        """);
        source.replace("before UserCache/a(GameProfile, Date)/call containsKey", "before UserCache/a(GameProfile, Date)/call get", """
                //if (this.e.containsKey(uuid)) { // Paper
        """);
        source.insert("after UserCache/a(GameProfile, Date)/call get", """
                if (usercache_usercacheentry1 != null) { // Paper
        """);
        source.replace("before UserCache/a(GameProfile, Date)/call c", "tail UserCache/a(GameProfile, Date)", """
                if( !org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly ) this.c(); // Spigot - skip saving if disabled
        """);
        source.replace("head UserCache/getProfile(String)", "after UserCache/getProfile(String)/s", """
            public synchronized GameProfile getProfile(String s) { // Paper - synchronize
        """);
        source.replace("UserCache/getProfile(String)/use a", """
                    gameprofile = a(this.g, s); // Spigot - use correct case for offline players
        """);
        source.replace("UserCache/getProfile(String)/call c", """
                if( !org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly ) this.c(); // Spigot - skip saving if disabled
        """);
        //? if < 1.13.2 {
        /*source.replace("before UserCache/a()", "head UserCache/a()", """
            public synchronized String[] a() { // Paper - synchronize
        """);
        *///?}
        source.insert("before UserCache/a(UUID)", """
            // Paper start
            @Nullable public GameProfile getProfileIfCached(String name) {
                UserCache.UserCacheEntry entry = this.nameCache.get(name.toLowerCase(Locale.ROOT));
                return entry == null ? null : entry.getProfile();
            }
            // Paper end

            @Nullable public GameProfile getProfile(UUID uuid) { return a(uuid);  } // Paper - OBFHELPER
        """);
        source.replace("head UserCache/a(UUID)", "after UserCache/a(UUID)/uuid", """
            public synchronized GameProfile a(UUID uuid) { // Paper - synchronize
        """);
        source.insert("before UserCache/b()/jsonparseexception", """
                // Spigot Start
                } catch (com.google.gson.JsonSyntaxException ex) {
                    JsonList.a.warn( "Usercache.json is corrupted or has bad formatting. Deleting it to prevent further issues." );
                    this.h.delete();
                // Spigot End
        """);
        source.insert("before UserCache/c()", """
            // Paper start
        """);
        source.replace("head UserCache/c()", "after UserCache/c()/s", """
                c(true);
            }
            public void c(boolean asyncSave) {
                // Paper end
                String s = this.b.toJson(this.a(org.spigotmc.SpigotConfig.userCacheCap));
                Runnable save = () -> {

        """);
        source.insert("after UserCache/c()/try", """
                // Paper start
                };
                if (asyncSave) {
                    MCUtil.scheduleAsyncTask(save);
                } else {
                    save.run();
                }
                // Paper end
        """);
        source.replace("UserCache/UserCacheEntry/b", """
                private final GameProfile b;public GameProfile getProfile() { return b; } // Paper - OBFHELPER
        """);
        //? if < 1.13.2 {
        /*source.replace("before UserCache/BanEntrySerializer/serialize(Object, Type, JsonSerializationContext)", "head UserCache/BanEntrySerializer/serialize(Object, Type, JsonSerializationContext)", """
                public JsonElement serialize(UserCacheEntry object, Type type, JsonSerializationContext jsonserializationcontext) { // CraftBukkit - decompile error
        """);
        source.replace("before UserCache/BanEntrySerializer/deserialize(JsonElement, Type, JsonDeserializationContext)", "head UserCache/BanEntrySerializer/deserialize(JsonElement, Type, JsonDeserializationContext)", """
                public UserCacheEntry deserialize(JsonElement jsonelement, Type type, JsonDeserializationContext jsondeserializationcontext) throws JsonParseException { // CraftBukkit - decompile error
        """);
        *///?}
    }
}
