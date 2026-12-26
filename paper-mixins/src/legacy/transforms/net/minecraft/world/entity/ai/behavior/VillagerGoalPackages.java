package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagerGoalPackages implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "VillagerGoalPackages/getCorePackage(VillagerProfession, float)/use GoToWantedItem",
            //?} else {
            /*"after VillagerGoalPackages/getCorePackage(VillagerProfession, float)/new LookAndFollowTradingPlayerSink", "after VillagerGoalPackages/getCorePackage(VillagerProfession, float)/use GoToWantedItem",
            *///?}
            """
                    Pair.of(5, GoToWantedItem.create(villager -> !villager.isSleeping(), speed, false, 4)), // Paper - Fix MC-157464
        """);
    }
}
