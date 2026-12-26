package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVex implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.event.entity.EntityTargetEvent;
        """);
        //? if >= 1.12.2 {
        source.insert("before EntityVex/p()", """
            public EntityInsentient getOwner() { return p(); } // Paper - OBFHELPER
        """);
        //?}
        source.replace("head EntityVex/b/c()", "before EntityVex/b/c()/call c", """
                    EntityVex.this.setGoalTarget(EntityVex.this.b.getGoalTarget(), EntityTargetEvent.TargetReason.OWNER_ATTACKED_TARGET, true); // CraftBukkit
        """);
    }
}
