package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Rabbit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Rabbit/RaidGardenGoal/tick()/if [4/5]", "after Rabbit/RaidGardenGoal/tick()/use this [6/12]", """
                                if (!CraftEventFactory.callEntityChangeBlockEvent(this.rabbit, blockposition, iblockdata.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
    }
}
