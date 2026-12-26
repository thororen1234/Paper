package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Raider/pickUpItem(ItemEntity)/call matches", """
                    // Paper start - EntityPickupItemEvent fixes
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, item, 0, false).isCancelled()) {
                        return;
                    }
                    // Paper end - EntityPickupItemEvent fixes
        """);
        source.insert("after Raider/pickUpItem(ItemEntity)/minus", """
                        this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after Raider/pickUpItem(ItemEntity)/call spawnAtLocation", """
                        this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.insert("before Raider/ObtainRaidLeaderBannerGoal/canUse()/raid",
        //? if >= 1.21.1 {
            """
                    if (!this.mob.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING) || !this.mob.canPickUpLoot()) return false; // Paper - respect game and entity rules for picking up items
        """);
        //?} else {
        /*    """
                    if (!this.mob.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || !this.mob.canPickUpLoot()) return false; // Paper - respect game and entity rules for picking up items
        """);
        *///?}
    }
}
