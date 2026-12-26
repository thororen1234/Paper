package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Raider/pickUpItem(ItemEntity)/call matches", """
                    // Paper start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, item, 0, false).isCancelled()) {
                        return;
                    }
                    // Paper end
        """);
        source.insert("after Raider/pickUpItem(ItemEntity)/minus", """
                        this.forceDrops = true; // Paper
        """);
        source.insert("after Raider/pickUpItem(ItemEntity)/call spawnAtLocation", """
                        this.forceDrops = false; // Paper
        """);
        source.insert("before Raider/ObtainRaidLeaderBannerGoal/canUse()/raid", """
                    if (!this.mob.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || !this.mob.canPickUpLoot()) return false; // Paper - respect game and entity rules for picking up items
        """);
    }
}
