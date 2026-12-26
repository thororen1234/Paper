package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntitySkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TileEntitySkull", """
        // Spigot start
        import com.google.common.base.Predicate;
        import com.google.common.cache.LoadingCache;
        import com.google.common.cache.CacheBuilder;
        import com.google.common.cache.CacheLoader;
        import java.util.concurrent.Executor;
        import java.util.concurrent.Executors;
        import java.util.concurrent.TimeUnit;

        import com.google.common.util.concurrent.ThreadFactoryBuilder;
        import com.mojang.authlib.Agent;
        import com.mojang.authlib.ProfileLookupCallback;
        // Spigot end

        """);
        source.insert("after TileEntitySkull/g", """
            // Spigot start
            public static final Executor executor = Executors.newFixedThreadPool(3,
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
                                    profile = MinecraftServer.getServer().aD().fillProfileProperties( profile, true );
                                }
                            }


                            return profile;
                        }
                    } );
        \s\s\s\s
            // Spigot end
        """);
        source.replace("head TileEntitySkull/e()", "tail TileEntitySkull/e()", """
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
                            world.notify(position);
                        }
                        return false;
                    }
                });\s
                // Spigot end
        """);
        source.replace("before TileEntitySkull/b(GameProfile)", "head TileEntitySkull/b(GameProfile)", """
            // Spigot start - Support async lookups
            public static void b(final GameProfile gameprofile, final Predicate<GameProfile> callback) {
        """);
        source.replace("after TileEntitySkull/b(GameProfile)/call isComplete", "before TileEntitySkull/b(GameProfile)/if [3/5]", """
                        callback.apply(gameprofile);
        """);
        source.replace("head TileEntitySkull/b(GameProfile)/block [4/9]", "tail TileEntitySkull/b(GameProfile)/block [4/9]", """
                        callback.apply(gameprofile);
        """);
        source.replace("before TileEntitySkull/b(GameProfile)/gameprofile1", "tail TileEntitySkull/b(GameProfile)/block [6/9]", """
                        GameProfile profile = skinCache.getIfPresent(gameprofile.getName());
                        if (profile != null && Iterables.getFirst(profile.getProperties().get("textures"), (Object) null) != null) {
                            callback.apply(profile);
        """);
        source.replace("before TileEntitySkull/b(GameProfile)/property", "tail TileEntitySkull/b(GameProfile)/block [7/9]", """
                            executor.execute(new Runnable() {
                                @Override
                                public void run() {
                                    final GameProfile profile = skinCache.getUnchecked(gameprofile.getName().toLowerCase());\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s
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
                                }
                            });
        """);
        source.replace("head TileEntitySkull/b(GameProfile)/block [9/9]", "tail TileEntitySkull/b(GameProfile)/block [9/9]", """
                    callback.apply(gameprofile);
        """);
        source.insert("after TileEntitySkull/b(GameProfile)", """
            // Spigot end\s\s\s\s
        """);
        source.insert("tail TileEntitySkull", """

            // CraftBukkit start - add method
            public int getRotation() {
                return this.rotation;
            }
            // CraftBukkit end
        """);
    }
}
