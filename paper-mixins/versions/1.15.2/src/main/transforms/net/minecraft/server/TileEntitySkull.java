package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntitySkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntitySkull", "head TileEntitySkull", """
        // Spigot start
        import com.google.common.base.Predicate;
        import com.google.common.cache.LoadingCache;
        import com.google.common.cache.CacheBuilder;
        import com.google.common.cache.CacheLoader;
        import com.google.common.util.concurrent.Futures;
        import java.util.concurrent.Executors;
        import java.util.concurrent.ExecutorService;
        import java.util.concurrent.Future;
        import java.util.concurrent.TimeUnit;

        import com.google.common.util.concurrent.ThreadFactoryBuilder;
        import com.mojang.authlib.Agent;
        import com.mojang.authlib.ProfileLookupCallback;
        import java.util.concurrent.Callable;
        // Spigot end

        public class TileEntitySkull extends TileEntity /*implements ITickable*/ { // Paper - remove tickable
        """);
        source.insert("after TileEntitySkull/sessionService", """
            // Spigot start
            public static final ExecutorService executor = Executors.newFixedThreadPool(3,
                    new ThreadFactoryBuilder()
                            .setNameFormat("Head Conversion Thread - %1$d")
                            .build()
            );
            public static final LoadingCache<String, GameProfile> skinCache = CacheBuilder.newBuilder()
                    .maximumSize( 5000 )
                    .expireAfterAccess( 60, TimeUnit.MINUTES )
                    .build( new CacheLoader<String, GameProfile>()
                    {
                        @Override
                        public GameProfile load(String key) throws Exception
                        {
                            final GameProfile[] profiles = new GameProfile[1];
                            ProfileLookupCallback gameProfileLookup = new ProfileLookupCallback() {

                                @Override
                                public void onProfileLookupSucceeded(GameProfile gp) {
                                    profiles[0] = gp;
                                }

                                @Override
                                public void onProfileLookupFailed(GameProfile gp, Exception excptn) {
                                    profiles[0] = gp;
                                }
                            };

                            MinecraftServer.getServer().getGameProfileRepository().findProfilesByNames(new String[] { key }, Agent.MINECRAFT, gameProfileLookup);

                            GameProfile profile = profiles[ 0 ];
                            if (profile == null) {
                                UUID uuid = EntityHuman.a(new GameProfile(null, key));
                                profile = new GameProfile(uuid, key);

                                gameProfileLookup.onProfileLookupSucceeded(profile);
                            } else
                            {

                                Property property = Iterables.getFirst( profile.getProperties().get( "textures" ), null );

                                if ( property == null )
                                {
                                    profile = TileEntitySkull.sessionService.fillProfileProperties( profile, true );
                                }
                            }


                            return profile;
                        }
                    } );
            // Spigot end
        """);
        source.replace("before TileEntitySkull/tick()", "head TileEntitySkull/tick()", """
            // Paper - remove override
        """);
        source.replace("head TileEntitySkull/getUpdatePacket()/block", "tail TileEntitySkull/getUpdatePacket()", """
                return new PacketPlayOutTileEntityData(this.position, 4, sanitizeTileEntityUUID(this.b())); // Paper
        """);
        source.insert("after TileEntitySkull/getUpdatePacket()", """

            // Paper start
            static NBTTagCompound sanitizeTileEntityUUID(NBTTagCompound cmp) {
                NBTTagCompound owner = cmp.getCompound("Owner");
                if (!owner.isEmpty()) {
                    sanitizeUUID(owner);
                }
                return cmp;
            }

            static void sanitizeUUID(NBTTagCompound owner) {
                NBTTagCompound properties = owner.getCompound("Properties");
                NBTTagList list = null;
                if (!properties.isEmpty()) {
                    list = properties.getList("textures", 10);
                }

                if (list != null && !list.isEmpty()) {
                    String textures = ((NBTTagCompound)list.get(0)).getString("Value");
                    if (textures != null && textures.length() > 3) {
                        String uuid = UUID.nameUUIDFromBytes(textures.getBytes()).toString();
                        owner.setString("Id", uuid);
                        return;
                    }
                }
                owner.setString("Id", UUID.randomUUID().toString());
            }
            // Paper end
        """);
        source.replace("head TileEntitySkull/f()", "tail TileEntitySkull/f()", """
                // Spigot start
                GameProfile profile = this.gameProfile;
                if (profile != null && profile.isComplete() && profile.getProperties().containsKey("textures")) return; // Paper
                b(profile, new Predicate<GameProfile>() {

                    @Override
                    public boolean apply(GameProfile input) {
                        gameProfile = input;
                        update();
                        return false;
                    }
                }, false);
                // Spigot end
        """);
        source.replace("before TileEntitySkull/b(GameProfile)", "head TileEntitySkull/b(GameProfile)", """
            // Spigot start - Support async lookups
            public static Future<GameProfile> b(final GameProfile gameprofile, final Predicate<GameProfile> callback, boolean sync) {
        """);
        source.replace("after TileEntitySkull/b(GameProfile)/call isComplete", "after TileEntitySkull/b(GameProfile)/gameprofile1", """
                        callback.apply(gameprofile);
                    } else if (MinecraftServer.getServer() == null) {
                        callback.apply(gameprofile);
                    } else {
                        // Paper start
                        com.destroystokyo.paper.profile.CraftPlayerProfile paperProfile = new com.destroystokyo.paper.profile.CraftPlayerProfile(gameprofile);
                        if (sync) {
                            // might complete by cache, but if not, go ahead and do it now, avoid the code below
                            paperProfile.complete(true, true);
                        } else {
                            paperProfile.completeFromCache(false, true);
                        }
                        GameProfile profile = paperProfile.getGameProfile();
                        // Paper end
                        if (profile != null && Iterables.getFirst(profile.getProperties().get("textures"), (Object) null) != null) {
                            callback.apply(profile);
        """);
        source.replace("before TileEntitySkull/b(GameProfile)/if [4/5]", "tail TileEntitySkull/b(GameProfile)/block [5/9]", """
                            return Futures.immediateFuture(profile);
        """);
        source.replace("before TileEntitySkull/b(GameProfile)/property", "after TileEntitySkull/b(GameProfile)/assignment", """
                            Callable<GameProfile> callable = new Callable<GameProfile>() {
                                @Override
                                public GameProfile call() {
                                    // Paper start
                                    paperProfile.complete(true, true);
                                    final GameProfile profile = paperProfile.getGameProfile();
                                    // Paper end
                                    MinecraftServer.getServer().processQueue.add(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (profile == null) {
                                                callback.apply(gameprofile);
                                            } else {
                                                callback.apply(profile);
                                            }
                                        }
                                    });
                                    return profile;
                                }
                            };
                            if (sync) {
                                try {
                                    return Futures.immediateFuture(callable.call());
                                } catch (Exception ex) {
                                    com.google.common.base.Throwables.throwIfUnchecked(ex);
                                    throw new RuntimeException(ex); // Not possible
                                }
                            } else {
                                return executor.submit(callable);
        """);
        source.replace("after TileEntitySkull/b(GameProfile)/if [4/4]", "tail TileEntitySkull/b(GameProfile)/block [6/9]", "");
        source.replace("after TileEntitySkull/b(GameProfile)/if [3/4]", "tail TileEntitySkull/b(GameProfile)/block [8/9]", "");
        source.replace("head TileEntitySkull/b(GameProfile)/block [9/9]", "tail TileEntitySkull/b(GameProfile)/block [9/9]", """
                    callback.apply(gameprofile);
        """);
        source.insert("tail TileEntitySkull/b(GameProfile)", """

                return Futures.immediateFuture(gameprofile);
        """);
        source.insert("tail TileEntitySkull", """
            // Spigot end
        """);
    }
}
