package io.papermc.paper.transforms.net.minecraft.world.damagesource;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DamageSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DamageSource/sweep()", "before DamageSource/sting(LivingEntity)", """
            // CraftBukkit end
            // Paper start - add critical damage API
            private boolean critical;
            public boolean isCritical() {
                return this.critical;
            }
            public DamageSource critical() {
                return this.critical(true);
            }
            public DamageSource critical(boolean critical) {
                this.critical = critical;
                return this;
            }
            // Paper end

        """);
    }
}
