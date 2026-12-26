package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HorseInventoryMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head HorseInventoryMenu/stillValid(Player)/block", "tail HorseInventoryMenu/stillValid(Player)", """
                return !this.horse.hasInventoryChanged(this.horseContainer) && this.horseContainer.stillValid(player) && (this.horse.isAlive() && this.horse.valid) && this.horse.distanceTo((Entity) player) < 8.0F; // Paper - Fix MC-161754
        """);
    }
}
