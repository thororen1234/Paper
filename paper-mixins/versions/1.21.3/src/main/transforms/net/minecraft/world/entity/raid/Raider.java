package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Raider/pickUpItem(ServerLevel, ItemEntity)/access HEAD", """
                    // Paper start - EntityPickupItemEvent fixes
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, itemEntity, 0, false).isCancelled()) {
                        return;
                    }
                    // Paper end - EntityPickupItemEvent fixes
        """);
        source.insert("before Raider/pickUpItem(ServerLevel, ItemEntity)/call spawnAtLocation", """
                        this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after Raider/pickUpItem(ServerLevel, ItemEntity)/call spawnAtLocation", """
                        this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.insert("head Raider/ObtainRaidLeaderBannerGoal/cannotPickUpBanner()", """
                    if (!getServerLevel(this.mob).getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING) || !this.mob.canPickUpLoot()) return false; // Paper - respect game and entity rules for picking up items
        """);
    }
}
