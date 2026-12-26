package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Raider/ObtainRaidLeaderBannerGoal/canUse()/raid", """
                    if (!this.mob.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || !this.mob.canPickUpLoot()) return false; // Paper - respect game and entity rules for picking up items
        """);
    }
}
