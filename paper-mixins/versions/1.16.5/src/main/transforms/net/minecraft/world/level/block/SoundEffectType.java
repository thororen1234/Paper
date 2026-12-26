package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SoundEffectType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SoundEffectType/pitch", "after SoundEffectType/breakSound", """
            public final SoundEffect breakSound; public final SoundEffect getBreakSound() { return this.breakSound; } // Paper - OBFHELPER // PAIL private -> public, rename breakSound
        """);
        source.replace("SoundEffectType/hitSound", """
            public final SoundEffect hitSound; public final SoundEffect getHitSound() { return this.hitSound; } // Paper - OBFHELPER // PAIL private -> public, rename hitSound
        """);
    }
}
