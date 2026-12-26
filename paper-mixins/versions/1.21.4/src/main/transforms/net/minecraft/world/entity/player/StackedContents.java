package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StackedContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head StackedContents", "after StackedContents/use T", """
            public final it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<T> amounts = new it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<>(); // Paper - Improve exact choice recipe ingredients (don't use "reference" map)
        """);
        source.replace("StackedContents/getUniqueAvailableIngredientItems(Iterable<? extends StackedContents.IngredientInfo<T>>)/entry", """
                for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<T> entry : it.unimi.dsi.fastutil.objects.Object2IntMaps.fastIterable(this.amounts)) { // Paper - Improve exact choice recipe ingredients (don't use "reference" map)
        """);
        source.replace("StackedContents/getResultUpperBound(List<? extends StackedContents.IngredientInfo<T>>)/use this", """
                ObjectIterable<it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<T>> objectIterable = it.unimi.dsi.fastutil.objects.Object2IntMaps.fastIterable(this.amounts); // Paper - Improve exact choice recipe ingredients (don't use "reference" map)
        """);
        source.replace("StackedContents/getResultUpperBound(List<? extends StackedContents.IngredientInfo<T>>)/entry", """
                    for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<T> entry : objectIterable) { // Paper - Improve exact choice recipe ingredients (don't use "reference" map)
        """);
    }
}
