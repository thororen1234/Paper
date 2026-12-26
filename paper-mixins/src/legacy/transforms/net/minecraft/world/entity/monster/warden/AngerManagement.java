package io.papermc.paper.transforms.net.minecraft.world.entity.monster.warden;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AngerManagement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "AngerManagement/increaseAnger(Entity, int)/i",
            //?} else {
            /*"after AngerManagement/increaseAnger(Entity, int)/bl", "after AngerManagement/increaseAnger(Entity, int)/i",
            *///?}
            """
                int i = this.angerBySuspect.computeInt(entity, (suspect, anger) -> Math.min(150, (anger == null ? 0 : anger) + amount)); // Paper - diff on change (Warden#increaseAngerAt WardenAngerChangeEvent)
        """);
    }
}
