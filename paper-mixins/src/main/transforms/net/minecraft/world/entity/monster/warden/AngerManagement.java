package io.papermc.paper.transforms.net.minecraft.world.entity.monster.warden;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AngerManagement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AngerManagement/increaseAnger(Entity, int)/call min", """
                int currentAnger = this.angerBySuspect.computeInt(entity, (k, anger) -> Math.min(150, (anger == null ? 0 : anger) + increment)); // Paper - diff on change (Warden#increaseAngerAt WardenAngerChangeEvent)
        """);
    }
}
