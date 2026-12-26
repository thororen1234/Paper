package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ravager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Ravager/aiStep()/call destroyBlock", """
                                // CraftBukkit start
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, pos, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.insert("before Ravager/aiStep()/call jumpFromGround", """
                            if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(this.getBukkitEntity()).callEvent()) { // Paper - Entity Jump API
        """);
        source.insert("after Ravager/aiStep()/call jumpFromGround", """
                            } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
        """);
        source.replace("Ravager/strongKnockback(Entity)/call push", """
                entity.push(xd / dd * 4.0, 0.2, zd / dd * 4.0, this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
    }
}
