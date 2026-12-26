package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SoundEffectType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SoundEffectType/x", "after SoundEffectType/y", """
            private final SoundEffect y; public final SoundEffect getBreakSound() { return this.y; } // Paper - OBFHELPER
        """);
        source.replace("after SoundEffectType/A", "after SoundEffectType/B", """
            private final SoundEffect B; public final SoundEffect getHitSound() { return this.B; } // Paper - OBFHELPER
        """);
        source.insert("before SoundEffectType/d()", """
            public final SoundEffect getStepSound() { return this.d(); } // Paper - OBFHELPER
        """);
        source.insert("before SoundEffectType/e()", """
            public final SoundEffect getPlaceSound() { return this.e(); } // Paper - OBFHELPER
        """);
        source.insert("before SoundEffectType/g()", """
            public final SoundEffect getFallSound() { return this.g(); } // Paper - OBFHELPER
        """);
    }
}
