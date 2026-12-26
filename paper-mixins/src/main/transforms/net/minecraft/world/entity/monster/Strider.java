package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Strider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Strider/tick()/call setSuffocating", """
                    // CraftBukkit start
                    boolean suffocating = !inWarmBlocks && !onWarmStrider;
                    if (suffocating ^ this.isSuffocating()) {
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callStriderTemperatureChangeEvent(this, suffocating)) {
                            this.setSuffocating(suffocating);
                        }
                    }
                    // CraftBukkit end
        """);
    }
}
