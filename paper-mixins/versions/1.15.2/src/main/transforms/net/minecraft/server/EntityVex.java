package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVex implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.event.entity.EntityTargetEvent;
        """);
        source.replace("EntityVex/initPathfinder()/new_array", """
                this.targetSelector.a(1, (new PathfinderGoalHurtByTarget(this, new Class[]{EntityRaider.class})).a(new Class[0])); // CraftBukkit - decompile error
        """);
        source.insert("before EntityVex/l()", """
            public EntityInsentient getOwner() { return l(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityVex/a(EntityInsentient)", """
            public void setOwner(EntityInsentient entityinsentient) { a(entityinsentient); } // Paper - OBFHELPER
        """);
        source.replace("head EntityVex/b/c()/block", "before EntityVex/b/c()/call c", """
                    EntityVex.this.setGoalTarget(EntityVex.this.c.getGoalTarget(), EntityTargetEvent.TargetReason.OWNER_ATTACKED_TARGET, true); // CraftBukkit
        """);
    }
}
