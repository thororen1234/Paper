package io.papermc.paper.transforms.net.minecraft.world.entity.monster.hoglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Hoglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Hoglin/getBrain()/block", "tail Hoglin/getBrain()", """
                return (Brain<Hoglin>) super.getBrain(); // Paper - decompile fix
        """);
        source.insert("after Hoglin/finishConversion(ServerLevel)/if", """
                // Paper start - reset to prevent event spam
                else {
                    this.timeInOverworld = 0;
                }
                // Paper end
        """);
    }
}
