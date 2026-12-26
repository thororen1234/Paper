package io.papermc.paper.transforms.net.minecraft.world.entity.animal.rabbit;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Rabbit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Rabbit/<init>(EntityType<? extends Rabbit>, Level)/call setSpeedModifier", "        // this.setSpeedModifier(0.0); // CraftBukkit\n");
        source.insert("before Rabbit/RaidGardenGoal/tick()/call defaultBlockState", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.rabbit, cropsPos, blockState.getFluidState().createLegacyBlock())) return; // CraftBukkit // Paper - fix wrong block state
        """);
        source.insert("before Rabbit/RaidGardenGoal/tick()/call setValue", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.rabbit, cropsPos, blockState.setValue(CarrotBlock.AGE, carrotAge - 1))) return; // CraftBukkit // Paper - fix wrong block state
        """);
    }
}
