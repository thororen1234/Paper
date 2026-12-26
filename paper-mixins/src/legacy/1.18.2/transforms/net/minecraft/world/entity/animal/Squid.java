package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Squid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Squid/<init>(EntityType<? extends Squid>, Level)/call super", "before Squid/<init>(EntityType<? extends Squid>, Level)/plus", """
                //this.random.setSeed((long) this.getId()); // Paper - we set the random to shared, do not clobber the seed
        """);
    }
}
