package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class TileEntitySkullEdits {

    private TileEntitySkullEdits() {
    }

    public static void addProfileCache(final Source source) {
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
    }

    public static void resolveProfileAsync(final Source source) {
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
    }
}
