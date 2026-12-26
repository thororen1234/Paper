package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Shulker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Shulker/stopRiding()/modifiers", "before Shulker/stopRiding()/if", """
                // Paper start - Force entity dismount during teleportation
                this.stopRiding(false);
            }
            @Override
            public void stopRiding(boolean suppressCancellation) {
                super.stopRiding(suppressCancellation);
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("after Shulker/teleportSomewhere()/teleportEvent", "after Shulker/teleportSomewhere()/call isCancelled", """
                                if (teleportEvent.isCancelled() || teleportEvent.getTo() == null) { // Paper
        """);
        source.insert("after Shulker/hitByShulkerBullet()/call moveTo", """
                            // Paper start - Shulker duplicate event
                            if (!new io.papermc.paper.event.entity.ShulkerDuplicateEvent((org.bukkit.entity.Shulker) entityshulker.getBukkitEntity(), (org.bukkit.entity.Shulker) this.getBukkitEntity()).callEvent()) {
                                return;
                            }
                            // Paper end - Shulker duplicate event
        """);
    }
}
