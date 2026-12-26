package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Dolphin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Dolphin/getDeathSound()/block", "after Dolphin/getDeathSound()/modifiers", """
            public SoundEvent getDeathSound() { // Paper - decompile error
        """);
        source.replace("Dolphin/PlayWithItemsGoal/drop(ItemStack)/call addFreshEntity", """
                        Dolphin.this.spawnAtLocation(getServerLevel(Dolphin.this), entityitem); // Paper - Call EntityDropItemEvent
        """);
    }
}
