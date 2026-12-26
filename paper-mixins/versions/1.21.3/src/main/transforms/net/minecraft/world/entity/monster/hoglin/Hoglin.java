package io.papermc.paper.transforms.net.minecraft.world.entity.monster.hoglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Hoglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Hoglin/finishConversion()", "after Hoglin/finishConversion()/use this", """
                net.minecraft.world.entity.Entity converted = this.convertTo(EntityType.ZOGLIN, ConversionParams.single(this, true, false), (entityzoglin) -> {
        """);
        source.insert("tail Hoglin/finishConversion()", """

                // Paper start - Fix issues with mob conversion; reset to prevent event spam
                if (converted == null) {
                    this.timeInOverworld = 0;
                }
                // Paper end - Fix issues with mob conversion
        """);
    }
}
