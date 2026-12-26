package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access scores", """

        import org.bukkit.event.entity.EntityTargetEvent; // CraftBukkit
        """);
        source.replace("PathfinderGoalTarget/b()/call setGoalTarget", """
                                this.e.setGoalTarget(entityliving, EntityTargetEvent.TargetReason.CLOSEST_ENTITY, true); // CraftBukkit
        """);
        source.replace("head PathfinderGoalTarget/d()/block", "after PathfinderGoalTarget/d()/type_cast", """
                this.e.setGoalTarget((EntityLiving) null, EntityTargetEvent.TargetReason.FORGOT_TARGET, true); // CraftBukkit
        """);
    }
}
