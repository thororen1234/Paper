package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Rabbit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Rabbit/<init>(EntityType<? extends Rabbit>, Level)/double_literal", "tail Rabbit/<init>(EntityType<? extends Rabbit>, Level)", """
                //this.setSpeedModifier(0.0); // CraftBukkit
        """);
        source.insert("before Rabbit/RaidGardenGoal/tick()/access AIR", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.rabbit, blockPos, blockState.getFluidState().createLegacyBlock())) return; // CraftBukkit // Paper - fix wrong block state
        """);
        source.insert("before Rabbit/RaidGardenGoal/tick()/minus", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.rabbit, blockPos, blockState.setValue(CarrotBlock.AGE, ageValue - 1))) return; // CraftBukkit // Paper - fix wrong block state
        """);
    }
}
