package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "head AbstractHorse/isPushable()", "after AbstractHorse/isPushable()/modifiers",
            //?} else {
            /*"head AbstractHorse/isPushable()", "head AbstractHorse/isPushable()/block",
            *///?}
            """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before AbstractHorse/handleEating(Player, ItemStack)/use this [2/14]", "tail AbstractHorse/handleEating(Player, ItemStack)/block [7/14]",
            //?} else {
            /*"after AbstractHorse/handleEating(Player, ItemStack)/assignment [15/22]", "tail AbstractHorse/handleEating(Player, ItemStack)/block [7/14]",
            *///?}
            """
                        this.setInLove(player, item.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before AbstractHorse/handleEating(Player, ItemStack)/use this [4/14]", "tail AbstractHorse/handleEating(Player, ItemStack)/block [9/14]",
            //?} else {
            /*"after AbstractHorse/handleEating(Player, ItemStack)/assignment [19/22]", "tail AbstractHorse/handleEating(Player, ItemStack)/block [9/14]",
            *///?}
            """
                        this.setInLove(player, item.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        source.insert("before AbstractHorse/mobInteract(Player, InteractionHand)", """
            // Paper start - Horse API
            public void setMouthOpen(boolean open) {
                this.setFlag(FLAG_OPEN_MOUTH, open);
            }
            public boolean isMouthOpen() {
                return this.getFlag(FLAG_OPEN_MOUTH);
            }
            // Paper end - Horse API

        """);
        source.insert("before AbstractHorse/setStanding(boolean)", """
            // Paper start - Horse API
            public void setForceStanding(boolean standing) {
                this.setFlag(FLAG_STANDING, standing);
            }
            // Paper end - Horse API
        """);
    }
}
