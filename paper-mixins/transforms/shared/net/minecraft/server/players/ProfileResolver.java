package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProfileResolver implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ProfileResolver/Cached/<init>(SessionService, UserNameToIdResolver)/nameToIdCache", """
                public Cached(final SessionService sessionService, final UserNameToIdResolver nameToIdCache, final io.papermc.paper.profile.PaperFilledProfileCache paperCache) { // Paper - add paperCache
        """);
        source.replace("ProfileResolver/Cached/<init>(SessionService, UserNameToIdResolver)/anonymous/load(UUID)/call map", """
                                // Paper start - update paper cache
                                return Optional.ofNullable(result).map(ProfileResult::profile)
                                    .map(profile -> {
                                        paperCache.add(profile);
                                        return profile;
                                    });
                                // Paper end - update paper cache
        """);
    }
}
