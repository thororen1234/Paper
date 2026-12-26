package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownTrident implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ThrownTrident/isFoil()", """

            // Paper start
            public void setFoil(boolean foil) {
                this.entityData.set(ThrownTrident.ID_FOIL, foil);
            }

            public int getLoyalty() {
                return this.entityData.get(ThrownTrident.ID_LOYALTY);
            }

            public void setLoyalty(byte loyalty) {
                this.entityData.set(ThrownTrident.ID_LOYALTY, loyalty);
            }
            // Paper end
        """);
    }
}
