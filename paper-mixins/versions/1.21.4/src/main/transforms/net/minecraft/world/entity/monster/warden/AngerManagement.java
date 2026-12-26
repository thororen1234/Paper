package io.papermc.paper.transforms.net.minecraft.world.entity.monster.warden;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AngerManagement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AngerManagement/increaseAnger(Entity, int)/i", """
                int i = this.angerBySuspect.computeInt(entity, (entity1, integer) -> Math.min(150, (integer == null ? 0 : integer) + offset)); // Paper - diff on change (Warden#increaseAngerAt WardenAngerChangeEvent)
        """);
    }
}
