package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StackedContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StackedContents/amounts", """
            public final it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<T> amounts = new it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<>(); // Paper - Improve exact choice recipe ingredients (don't use "reference" map)
        """);
        source.replace("StackedContents/getUniqueAvailableIngredientItems(Iterable<? extends StackedContents.IngredientInfo<T>>)/call fastIterable", """
                for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<T> availableItem : it.unimi.dsi.fastutil.objects.Object2IntMaps.fastIterable(this.amounts)) { // Paper - Improve exact choice recipe ingredients (don't use "reference" map)
        """);
        source.replace("StackedContents/getResultUpperBound(List<? extends StackedContents.IngredientInfo<T>>)/call fastIterable", """
                ObjectIterable<it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<T>> availableItems = it.unimi.dsi.fastutil.objects.Object2IntMaps.fastIterable(this.amounts); // Paper - Improve exact choice recipe ingredients (don't use "reference" map)
        """);
        source.replace("StackedContents/getResultUpperBound(List<? extends StackedContents.IngredientInfo<T>>)/entry", """
                    for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<T> entry : availableItems) { // Paper - Improve exact choice recipe ingredients (don't use "reference" map)
        """);
    }
}
