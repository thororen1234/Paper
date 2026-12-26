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
        source.insert("after TileEntitySkull/k", """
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
                                    profile = MinecraftServer.getServer().az().fillProfileProperties( profile, true );
                                }
                            }


                            return profile;
                        }
                    } );
            // Spigot end
        """);
        source.replace("head TileEntitySkull/i()", "tail TileEntitySkull/i()", """
                // Spigot start
                GameProfile profile = this.g;
                setSkullType( 0 ); // Work around client bug
                b(profile, new Predicate<GameProfile>() {

                    @Override
                    public boolean apply(GameProfile input) {
                        setSkullType(3); // Work around client bug
                        g = input;
                        update();
                        if (world != null) {
                            world.m(position); // PAIL: notify
                        }
                        return false;
                    }
                }, false);\s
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
                        GameProfile profile = skinCache.getIfPresent(gameprofile.getName().toLowerCase(java.util.Locale.ROOT));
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
                                    final GameProfile profile = skinCache.getUnchecked(gameprofile.getName().toLowerCase(java.util.Locale.ROOT));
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
        source.insert("after TileEntitySkull/b(GameProfile)", """
            // Spigot end
        """);
    }
}
