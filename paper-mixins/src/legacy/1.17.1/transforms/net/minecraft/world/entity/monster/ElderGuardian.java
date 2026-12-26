package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ElderGuardian implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ElderGuardian/customServerAiStep()/conditional_or", """
                        if (new io.papermc.paper.event.entity.ElderGuardianAppearanceEvent(getBukkitEntity(), entityplayer.getBukkitEntity()).callEvent()) { // Paper - Add Guardian Appearance Event
        """);
        source.insert("after ElderGuardian/customServerAiStep()/if [2/3]", """
                        } // Paper - Add Guardian Appearance Event
        """);
    }
}
