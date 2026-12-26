package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalOwnerHurtTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.14.4 {
            "after PathfinderGoalOwnerHurtTarget/c()/modifiers", "before PathfinderGoalOwnerHurtTarget/c()/entityliving",
            //?} else {
            /*"head PathfinderGoalOwnerHurtTarget/c()", "before PathfinderGoalOwnerHurtTarget/c()/entityliving",
            *///?}
            """
                this.e.setGoalTarget(this.b, org.bukkit.event.entity.EntityTargetEvent.TargetReason.OWNER_ATTACKED_TARGET, true); // CraftBukkit - reason
        """);
    }
}
