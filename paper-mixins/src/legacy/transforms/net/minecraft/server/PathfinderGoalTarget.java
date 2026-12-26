package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.11.2 {
        source.insert("after use javax", """
        import org.bukkit.event.entity.EntityTargetEvent; // CraftBukkit
        """);
        //?} else {
        /*source.insert("after package", """

        import org.bukkit.event.entity.EntityTargetEvent;
        """);
        *///?}
        source.replace("PathfinderGoalTarget/b()/call setGoalTarget", """
                                this.e.setGoalTarget(entityliving, EntityTargetEvent.TargetReason.CLOSEST_ENTITY, true); // CraftBukkit
        """);
        source.replace("head PathfinderGoalTarget/d()", "after PathfinderGoalTarget/d()/type_cast", """
                this.e.setGoalTarget((EntityLiving) null, EntityTargetEvent.TargetReason.FORGOT_TARGET, true); // CraftBukkit
        """);
    }
}
