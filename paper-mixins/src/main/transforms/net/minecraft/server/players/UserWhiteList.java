package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UserWhiteList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before UserWhiteList/add(UserWhiteListEntry)/call add", """
                // Paper start - Add whitelist events
                if (!new io.papermc.paper.event.server.WhitelistStateUpdateEvent(com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitCopy(infos.getUser().toUncompletedGameProfile()), io.papermc.paper.event.server.WhitelistStateUpdateEvent.WhitelistStatus.ADDED).callEvent()) {
                    return false;
                }
                // Paper end - Add whitelist events
        """);
        source.insert("before UserWhiteList/remove(NameAndId)/call remove", """
                // Paper start - Add whitelist events
                if (!new io.papermc.paper.event.server.WhitelistStateUpdateEvent(com.destroystokyo.paper.profile.CraftPlayerProfile.asBukkitCopy(user.toUncompletedGameProfile()), io.papermc.paper.event.server.WhitelistStateUpdateEvent.WhitelistStatus.REMOVED).callEvent()) {
                    return false;
                }
                // Paper end - Add whitelist events
        """);
    }
}
