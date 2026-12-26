package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.entries;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UniformContainerBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after UniformContainerBase/quality", """
                // Paper start - Configurable LootPool luck formula
                private Float lastLuck;
                private int lastWeight;
                // Paper end - Configurable LootPool luck formula
            """);
            source.replace("UniformContainerBase/EntryBase/getWeight(float)/call max", """
                        // Paper start - Configurable LootPool luck formula
                        // SEE: https://luckformula.emc.gs for details and data
                        if (UniformContainerBase.this.lastLuck != null && UniformContainerBase.this.lastLuck == luck) {
                            return lastWeight;
                        }
                        // This is vanilla
                        float qualityModifer = (float) UniformContainerBase.this.quality * luck;
                        double baseWeight = (UniformContainerBase.this.weight + qualityModifer);
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.useAlternativeLuckFormula) {
                            // Random boost to avoid losing precision in the final int cast on return
                            final int weightBoost = 100;
                            baseWeight *= weightBoost;
                            // If we have vanilla 1, bump that down to 0 so nothing is is impacted
                            // vanilla 3 = 300, 200 basis = impact 2%
                            // =($B2*(($B2-100)/100/100))
                            double impacted = baseWeight * ((baseWeight - weightBoost) / weightBoost / 100);
                            // =($B$7/100)
                            float luckModifier = Math.min(100, luck * 10) / 100;
                            // =B2 - (C2 *($B$7/100))
                            baseWeight = Math.ceil(baseWeight - (impacted * luckModifier));
                        }
                        UniformContainerBase.this.lastLuck = luck;
                        UniformContainerBase.this.lastWeight = (int) Math.max(Math.floor(baseWeight), 0);
                        return lastWeight;
                        // Paper end - Configurable LootPool luck formula
            """);
        } else {
            source.insert("after UniformContainerBase/quality", """
                // Paper start - Configurable LootPool luck formula
                private @org.jspecify.annotations.Nullable Float lastLuck;
                private int lastWeight;
                // Paper end - Configurable LootPool luck formula
            """);
            source.replace("UniformContainerBase/EntryBase/getWeight(float)/call max", """
                        // Paper start - Configurable LootPool luck formula
                        // SEE: https://luckformula.emc.gs for details and data
                        if (UniformContainerBase.this.lastLuck != null && UniformContainerBase.this.lastLuck == luck) {
                            return lastWeight;
                        }
                        // This is vanilla
                        float qualityModifier = (float) UniformContainerBase.this.quality * luck;
                        double baseWeight = (UniformContainerBase.this.weight + qualityModifier);
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.useAlternativeLuckFormula) {
                            // Random boost to avoid losing precision in the final int cast on return
                            final int weightBoost = 100;
                            baseWeight *= weightBoost;
                            // If we have vanilla 1, bump that down to 0 so nothing is impacted
                            // vanilla 3 = 300, 200 basis = impact 2%
                            // =($B2*(($B2-100)/100/100))
                            double impacted = baseWeight * ((baseWeight - weightBoost) / weightBoost / 100);
                            // =($B$7/100)
                            float luckModifier = Math.min(100, luck * 10) / 100;
                            // =B2 - (C2 *($B$7/100))
                            baseWeight = Math.ceil(baseWeight - (impacted * luckModifier));
                        }
                        UniformContainerBase.this.lastLuck = luck;
                        UniformContainerBase.this.lastWeight = (int) Math.max(Math.floor(baseWeight), 0);
                        return lastWeight;
                        // Paper end - Configurable LootPool luck formula
            """);
        }
    }
}
