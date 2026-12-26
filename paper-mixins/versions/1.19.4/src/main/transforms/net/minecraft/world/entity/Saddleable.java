package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Saddleable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Saddleable/equipSaddle(SoundSource)", """
            // Paper start - Fix saddles losing nbt data - MC-191591
            default void equipSaddle(final @Nullable SoundSource sound, final @Nullable net.minecraft.world.item.ItemStack stack) {
                this.equipSaddle(sound);
            }
            // Paper end
        """);
    }
}
