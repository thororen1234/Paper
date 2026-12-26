package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Panda implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Panda/afterSneeze()/call isBaby", """
                        if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper
        """);
        source.insert("after Panda/afterSneeze()/call jumpFromGround", """
                        } else { this.setJumping(false); } // Paper - setJumping(false) stops a potential loop
        """);
        source.insert("after Panda/afterSneeze()/equal_to", """
                    this.forceDrops = true; // Paper
        """);
        source.insert("after Panda/afterSneeze()/call spawnAtLocation", """
                    this.forceDrops = false; // Paper
        """);
    }
}
