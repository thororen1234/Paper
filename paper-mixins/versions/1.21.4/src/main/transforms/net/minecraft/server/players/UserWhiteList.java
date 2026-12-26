package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UserWhiteList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail UserWhiteList", """
            // Paper start - Add whitelist events
            @Override
            public void add(UserWhiteListEntry entry) {
                if (!new io.papermc.paper.event.server.WhitelistStateUpdateEvent(com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitCopy(entry.getUser()), io.papermc.paper.event.server.WhitelistStateUpdateEvent.WhitelistStatus.ADDED).callEvent()) {
                    return;
                }

                super.add(entry);
            }

            @Override
            public void remove(GameProfile profile) {
                if (!new io.papermc.paper.event.server.WhitelistStateUpdateEvent(com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitCopy(profile), io.papermc.paper.event.server.WhitelistStateUpdateEvent.WhitelistStatus.REMOVED).callEvent()) {
                    return;
                }

                super.remove(profile);
            }
            // Paper end - Add whitelist events
        """);
    }
}
