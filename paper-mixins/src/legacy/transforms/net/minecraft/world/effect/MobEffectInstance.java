package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobEffectInstance implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head MobEffectInstance/loadSpecifiedEffect(MobEffect, CompoundTag)", "after MobEffectInstance/loadSpecifiedEffect(MobEffect, CompoundTag)/i",
        //? if >= 1.20.4 {
            """
                int i = Byte.toUnsignedInt(nbt.getByte("amplifier")); // Paper - correctly load amplifiers > 127
        """);
        //?} else {
        /*    """
                int i = Byte.toUnsignedInt(nbt.getByte("Amplifier")); // Paper - correctly load amplifiers > 127
        """);
        *///?}
    }
}
