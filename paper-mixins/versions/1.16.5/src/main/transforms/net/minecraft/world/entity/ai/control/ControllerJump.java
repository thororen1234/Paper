package io.papermc.paper.transforms.net.minecraft.world.entity.ai.control;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ControllerJump implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ControllerJump/b()", """
            public final void jumpIfSet() { this.b(); } // Paper - OBFHELPER
        """);
    }
}
