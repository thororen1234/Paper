package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ravager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Ravager/aiStep()/conditional_or", """
                                // CraftBukkit start
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, blockPos, blockState.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.insert("before Ravager/aiStep()/call jumpFromGround", """
                            if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper - Entity Jump API
        """);
        source.insert("after Ravager/aiStep()/call jumpFromGround", """
                            } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
        """);
        source.replace("before Ravager/strongKnockback(Entity)/divide", "tail Ravager/strongKnockback(Entity)", """
                entity.push(d / max * 4.0, 0.2, d1 / max * 4.0, this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
    }
}
