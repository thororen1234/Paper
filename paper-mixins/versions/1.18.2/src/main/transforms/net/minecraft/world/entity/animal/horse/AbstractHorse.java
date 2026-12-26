package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head AbstractHorse/isPushable()", "head AbstractHorse/isPushable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        source.insert("before AbstractHorse/openMouth()", """
            // Paper Start - Horse API
            public void setMouthOpen(boolean open) {
                this.setFlag(FLAG_OPEN_MOUTH, open);
            }
            public boolean isMouthOpen() {
                return this.getFlag(FLAG_OPEN_MOUTH);
            }
            // Paper End - Horse API
        """);
        source.insert("before AbstractHorse/setStanding(boolean)", """
            // Paper Start - Horse API
            public void setForceStanding(boolean standing) {
                this.setFlag(FLAG_STANDING, standing);
            }
            // Paper End - Horse API
        """);
    }
}
