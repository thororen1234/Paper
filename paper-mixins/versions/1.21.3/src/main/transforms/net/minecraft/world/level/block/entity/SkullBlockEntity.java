package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SkullBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SkullBlockEntity/use UUID", """
            private static LoadingCache<com.mojang.datafixers.util.Pair<java.util.UUID,  @org.jetbrains.annotations.Nullable GameProfile>, CompletableFuture<Optional<GameProfile>>> profileCacheById; // Paper - player profile events
        """);
        source.replace("SkullBlockEntity/setup(Services, Executor)/use UUID", """
                    .build(new CacheLoader<>() { // Paper - player profile events
        """);
        source.replace("head SkullBlockEntity/setup(Services, Executor)/anonymous/load(UUID)", "after SkullBlockEntity/setup(Services, Executor)/anonymous/load(UUID)/uUID", """
                        public CompletableFuture<Optional<GameProfile>> load(com.mojang.datafixers.util.Pair<java.util.UUID, @org.jetbrains.annotations.Nullable GameProfile> uUID) { // Paper - player profile events
        """);
        source.replace("SkullBlockEntity/fetchProfileByName(String, Services)/use UUID", """
                            LoadingCache<com.mojang.datafixers.util.Pair<java.util.UUID, @org.jetbrains.annotations.Nullable GameProfile>, CompletableFuture<Optional<GameProfile>>> loadingCache = profileCacheById; // Paper - player profile events
        """);
        source.replace("SkullBlockEntity/fetchProfileByName(String, Services)/call or", """
                                ? loadingCache.getUnchecked(new com.mojang.datafixers.util.Pair<>(optional.get().getId(), optional.get())).thenApply(optional2 -> optional2.or(() -> optional)) // Paper - player profile events
        """);
        source.replace("before SkullBlockEntity/fetchProfileById(UUID, Services, BooleanSupplier)", "after SkullBlockEntity/fetchProfileById(UUID, Services, BooleanSupplier)/uuid", """
            static CompletableFuture<Optional<GameProfile>> fetchProfileById(com.mojang.datafixers.util.Pair<java.util.UUID, @org.jetbrains.annotations.Nullable GameProfile> pair, Services apiServices, BooleanSupplier booleanSupplier) { // Paper
        """);
        source.replace("SkullBlockEntity/fetchProfileById(UUID, Services, BooleanSupplier)/use uuid", """
                        // Paper start - fill player profile events
                        if (apiServices.sessionService() instanceof com.destroystokyo.paper.profile.PaperMinecraftSessionService paperService) {
                            final GameProfile profile = pair.getSecond() != null ? pair.getSecond() : new com.mojang.authlib.GameProfile(pair.getFirst(), "");
                            return Optional.ofNullable(paperService.fetchProfile(profile, true)).map(ProfileResult::profile);
                        }
                        ProfileResult profileResult = apiServices.sessionService().fetchProfile(pair.getFirst(), true);
                        // Paper end - fill player profile events
        """);
        source.replace("before SkullBlockEntity/fetchProfileById(UUID, Services, BooleanSupplier)/use Util", "tail SkullBlockEntity/fetchProfileById(UUID, Services, BooleanSupplier)", """
                }, Util.PROFILE_EXECUTOR); // Paper - don't submit BLOCKING PROFILE LOOKUPS to the world gen thread
        """);
        source.replace("before SkullBlockEntity/fetchGameProfile(UUID)", "tail SkullBlockEntity/fetchGameProfile(UUID)", """
            // Paper start - player profile events
            public static CompletableFuture<Optional<GameProfile>> fetchGameProfile(UUID uuid, @Nullable String name) {
                LoadingCache<com.mojang.datafixers.util.Pair<java.util.UUID,  @org.jetbrains.annotations.Nullable GameProfile>, CompletableFuture<Optional<GameProfile>>> loadingCache = profileCacheById;
                return loadingCache != null ? loadingCache.getUnchecked(new com.mojang.datafixers.util.Pair<>(uuid, name != null ? new com.mojang.authlib.GameProfile(uuid, name) : null)) : CompletableFuture.completedFuture(Optional.empty());
                // Paper end - player profile events
        """);
    }
}
