package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature.treedecorators;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CocoaDecorator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CocoaDecorator/place(TreeDecorator.Context)/modifiers",
        //? if >= 1.20.4 {
            """
                if (generator.logs().isEmpty()) return; // Paper - Fix crash when trying to generate without logs
        """);
        //?} else {
        /*    """
                if (generator.logs().isEmpty()) return; // Paper
        """);
        *///?}
    }
}
