package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Interaction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.20.6 {
            "Interaction/skipAttackInteraction(Entity)/type_cast",
            //?} else {
            /*"Interaction/skipAttackInteraction(Entity)/call trigger",
            *///?}
            """
                        CriteriaTriggers.PLAYER_HURT_ENTITY.trigger(entityplayer, this, entityhuman.damageSources().generic(), 1.0F, (float) event.getFinalDamage(), false); // CraftBukkit // Paper - use correct source and fix taken/dealt param order
        """);
    }
}
