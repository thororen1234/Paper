package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SoundEffectType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SoundEffectType/y", "after SoundEffectType/z", """
            private final SoundEffect z; public final SoundEffect getBreakSound() { return this.z; } // Paper - OBFHELPER
        """);
        source.replace("after SoundEffectType/B", "after SoundEffectType/C", """
            private final SoundEffect C; public final SoundEffect getHitSound() { return this.C; } // Paper - OBFHELPER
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
