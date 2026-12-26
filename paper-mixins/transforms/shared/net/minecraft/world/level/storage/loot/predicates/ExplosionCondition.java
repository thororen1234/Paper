package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.predicates;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExplosionCondition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ExplosionCondition/test(LootContext)/call nextFloat", """
                    // CraftBukkit - <= to < to allow for plugins to completely disable block drops from explosions
                    return random.nextFloat() < probability;
        """);
    }
}
