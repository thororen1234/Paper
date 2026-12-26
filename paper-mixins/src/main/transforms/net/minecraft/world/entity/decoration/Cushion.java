package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Cushion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Cushion/removePassenger(Entity)/passenger", "after Cushion/removePassenger(Entity)/call removePassenger", """
            // Paper start - Force entity dismount during teleportation
            protected boolean removePassenger(final Entity passenger, final boolean suppressCancellation) {
                if (!super.removePassenger(passenger, suppressCancellation)) {
                    return false;
                }
                // Paper end - Force entity dismount during teleportation
        """);
        source.insert("after Cushion/removePassenger(Entity)/if", "        return true; // Paper\n");
        source.insert("before Cushion/tickAtCheckInterval()/call entityInside", """
                        this.insideEffectCollector.advanceStep(0, blockPos); // Paper - track position inside effect was triggered on
        """);
        if (source.version().equals("26.3")) {
            source.replace("Cushion/thunderHit(ServerLevel, LightningBolt)/call kill", """
                        this.kill(level, this.damageSources().lightningBolt()); // Paper - Backport MC-311924 fix
            """);
        }
    }
}
