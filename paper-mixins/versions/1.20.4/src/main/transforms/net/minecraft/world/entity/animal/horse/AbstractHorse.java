package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head AbstractHorse/equipSaddle(SoundSource)/block", "tail AbstractHorse/equipSaddle(SoundSource)", """
                // Paper start - Fix saddles losing nbt data - MC-191591
                this.equipSaddle(sound, null);
            }
            @Override
            public void equipSaddle(@Nullable SoundSource sound, @Nullable ItemStack stack) {
                this.inventory.setItem(0, stack != null ? stack : new ItemStack(Items.SADDLE));
                // Paper end
        """);
        source.replace("head AbstractHorse/isPushable()", "head AbstractHorse/isPushable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("after AbstractHorse/handleEating(Player, ItemStack)/assignment [15/22]", "tail AbstractHorse/handleEating(Player, ItemStack)/block [7/14]", """
                        this.setInLove(player, item.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("after AbstractHorse/handleEating(Player, ItemStack)/assignment [19/22]", "tail AbstractHorse/handleEating(Player, ItemStack)/block [9/14]", """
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
