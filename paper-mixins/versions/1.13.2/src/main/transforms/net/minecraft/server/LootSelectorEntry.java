package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootSelectorEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before LootSelectorEntry/c", "after LootSelectorEntry/d", """
            protected final int c; public int getWeight() { return c; } // Paper - OBFHELPER
            protected final int d; public int getQuality() { return d; } // Paper - OBFHELPER
        """);
        source.replace("head LootSelectorEntry/a(float)", "tail LootSelectorEntry/a(float)", """
                // Paper start - Offer an alternative loot formula to refactor how luck bonus applies
                // SEE: https://luckformula.emc.gs for details and data
                if (lastLuck != null && lastLuck == f) {
                    return lastWeight;
                }
                // This is vanilla
                float qualityModifer = (float) this.getQuality() * f;
                double baseWeight = (this.getWeight() + qualityModifer);
                if (com.destroystokyo.paper.PaperConfig.useAlternativeLuckFormula) {
                    // Random boost to avoid losing precision in the final int cast on return
                    final int weightBoost = 100;
                    baseWeight *= weightBoost;
                    // If we have vanilla 1, bump that down to 0 so nothing is is impacted
                    // vanilla 3 = 300, 200 basis = impact 2%
                    // =($B2*(($B2-100)/100/100))
                    double impacted = baseWeight * ((baseWeight - weightBoost) / weightBoost / 100);
                    // =($B$7/100)
                    float luckModifier = Math.min(100, f * 10) / 100;
                    // =B2 - (C2 *($B$7/100))
                    baseWeight = Math.ceil(baseWeight - (impacted * luckModifier));
                }
                lastLuck = f;
                lastWeight = (int) Math.max(0, Math.floor(baseWeight));
                return lastWeight;
        """);
        source.insert("after LootSelectorEntry/a(float)", """
            private Float lastLuck = null;
            private int lastWeight = 0;
            // Paper end
        """);
    }
}
