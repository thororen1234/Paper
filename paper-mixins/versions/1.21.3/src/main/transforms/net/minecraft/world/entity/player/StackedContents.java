package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StackedContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head StackedContents", "after StackedContents/use T", """
            public final it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<T> amounts = new it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<>(); // Paper - Improve exact choice recipe ingredients (don't use "reference" map)
        """);
        source.replace("before StackedContents/IngredientInfo", "after StackedContents/IngredientInfo/<init>(List<T>)/use T", """
            public static record IngredientInfo<T>(List<T> allowedItems, boolean isExact) { // Paper - Improve exact choice recipe ingredients
                public IngredientInfo(List<T> allowedItems, boolean isExact) { // Paper - Improve exact choice recipe ingredients
        """);
        source.insert("after StackedContents/IngredientInfo/<init>(List<T>)/use this", """
                        this.isExact = isExact; // Paper - Improve exact choice recipe ingredients
        """);
    }
}
