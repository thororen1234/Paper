package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractPiglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractPiglin/finishConversion(ServerLevel)/if", """
                // Paper start - Fix issues with mob conversion; reset to prevent event spam
                else {
                    this.timeInOverworld = 0;
                }
                // Paper end - Fix issues with mob conversion
        """);
    }
}
