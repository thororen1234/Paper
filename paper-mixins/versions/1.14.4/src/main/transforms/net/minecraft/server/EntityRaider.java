package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityRaider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityRaider/a/c()/call setGoalTarget", """
                        entityraider.setGoalTarget(this.c.getGoalTarget(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.FOLLOW_LEADER, true); // CraftBukkit
        """);
        source.replace("EntityRaider/a/d()/call setGoalTarget", """
                            entityraider.setGoalTarget(this.c.getGoalTarget(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.FOLLOW_LEADER, true); // CraftBukkit
        """);
        source.replace("before EntityRaider/b/<init>(EntityRaider)", "head EntityRaider/b/<init>(EntityRaider)", """
                public b(T entityraider) { // CraftBukkit - decompile error
        """);
    }
}
