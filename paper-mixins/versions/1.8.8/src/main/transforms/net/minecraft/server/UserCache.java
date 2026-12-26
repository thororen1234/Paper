package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UserCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after UserCache/d", "after UserCache/e", """
            private final java.util.Deque<GameProfile> e = new java.util.concurrent.LinkedBlockingDeque<GameProfile>(); // CraftBukkit
        """);
        source.replace("before UserCache/a(GameProfile, Date)/call c", "tail UserCache/a(GameProfile, Date)", """
                if( !org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly ) this.c(); // Spigot - skip saving if disabled
        """);
        source.replace("UserCache/getProfile(String)/use a", """
                    gameprofile = a(this.f, s); // Spigot - use correct case for offline players
        """);
        source.replace("UserCache/getProfile(String)/call c", """
                if( !org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly ) this.c(); // Spigot - skip saving if disabled
        """);
        source.insert("before UserCache/b()/jsonparseexception", """
                // Spigot Start
                } catch (com.google.gson.JsonSyntaxException ex) {
                    JsonList.a.warn( "Usercache.json is corrupted or has bad formatting. Deleting it to prevent further issues." );
                    this.g.delete();
                // Spigot End
        """);
        source.replace("head UserCache/c()", "after UserCache/c()/s", """
                String s = this.b.toJson(this.a(org.spigotmc.SpigotConfig.userCacheCap));
        """);
        source.replace("before UserCache/BanEntrySerializer/serialize(Object, Type, JsonSerializationContext)", "head UserCache/BanEntrySerializer/serialize(Object, Type, JsonSerializationContext)", """
                public JsonElement serialize(UserCacheEntry object, Type type, JsonSerializationContext jsonserializationcontext) { // CraftBukkit - decompile error
        """);
        source.replace("before UserCache/BanEntrySerializer/deserialize(JsonElement, Type, JsonDeserializationContext)", "head UserCache/BanEntrySerializer/deserialize(JsonElement, Type, JsonDeserializationContext)", """
                public UserCacheEntry deserialize(JsonElement jsonelement, Type type, JsonDeserializationContext jsondeserializationcontext) throws JsonParseException { // CraftBukkit - decompile error
        """);
    }
}
