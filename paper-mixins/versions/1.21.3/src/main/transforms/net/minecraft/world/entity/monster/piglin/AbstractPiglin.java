package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractPiglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head AbstractPiglin/finishConversion(ServerLevel)", "after AbstractPiglin/finishConversion(ServerLevel)/use this", """
                net.minecraft.world.entity.Entity converted = this.convertTo(EntityType.ZOMBIFIED_PIGLIN, ConversionParams.single(this, true, true), (entitypigzombie) -> { // Paper - Fix issues with mob conversion; reset to prevent event spam
        """);
        source.insert("tail AbstractPiglin/finishConversion(ServerLevel)", """

                // Paper start - Fix issues with mob conversion; reset to prevent event spam
                if (converted == null) {
                    this.timeInOverworld = 0;
                }
                // Paper end - Fix issues with mob conversion
        """);
    }
}
