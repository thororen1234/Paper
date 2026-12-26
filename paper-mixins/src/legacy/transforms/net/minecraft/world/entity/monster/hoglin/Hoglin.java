package io.papermc.paper.transforms.net.minecraft.world.entity.monster.hoglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Hoglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail Hoglin/finishConversion(ServerLevel)", """
                // Paper start - Fix issues with mob conversion; reset to prevent event spam
                else {
                    this.timeInOverworld = 0;
                }
                // Paper end - Fix issues with mob conversion
        """);
    }
}
