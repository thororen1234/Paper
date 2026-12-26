package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragonBattle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnderDragonBattle/h()/blockposition", """
                                    BlockPosition blockposition = shapedetector_shapedetectorcollection.a(3, 3, 3).getPosition(); // CraftBukkit - 4 -> 3
        """);
        source.replace("head EnderDragonBattle/h()/block [10/10]", "tail EnderDragonBattle/h()/block [10/10]", """
                            this.o = shapedetector_shapedetectorcollection1.a(3, 3, 3).getPosition(); // CraftBukkit - 4 -> 3
        """);
    }
}
