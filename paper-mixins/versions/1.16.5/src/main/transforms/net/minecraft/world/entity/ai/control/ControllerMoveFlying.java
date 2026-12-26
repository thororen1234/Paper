package io.papermc.paper.transforms.net.minecraft.world.entity.ai.control;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ControllerMoveFlying implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ControllerMoveFlying/a()", "after ControllerMoveFlying/a()/modifiers", """
            public void a() { tick(); } public void tick() { // Paper - OBFHELPER
        """);
    }
}
