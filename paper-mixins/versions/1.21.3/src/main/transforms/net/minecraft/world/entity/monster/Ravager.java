package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ravager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Ravager/aiStep()/use net", """
                                    if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, iblockdata.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
        source.insert("before Ravager/aiStep()/call jumpFromGround", """
                                if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper - Entity Jump API
        """);
        source.insert("after Ravager/aiStep()/call jumpFromGround", """
                                } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
        """);
        source.replace("before Ravager/strongKnockback(Entity)/divide", "tail Ravager/strongKnockback(Entity)", """
                entity.push(d0 / d2 * 4.0D, 0.2D, d1 / d2 * 4.0D, this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
    }
}
