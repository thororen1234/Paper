package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalOwnerHurtByTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.14.4 {
            "after PathfinderGoalOwnerHurtByTarget/c()/modifiers", "before PathfinderGoalOwnerHurtByTarget/c()/entityliving",
            //?} else {
            /*"head PathfinderGoalOwnerHurtByTarget/c()", "before PathfinderGoalOwnerHurtByTarget/c()/entityliving",
            *///?}
            """
                this.e.setGoalTarget(this.b, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_OWNER, true); // CraftBukkit - reason
        """);
    }
}
