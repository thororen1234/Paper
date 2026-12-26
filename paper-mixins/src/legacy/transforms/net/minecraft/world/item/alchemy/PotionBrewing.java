package io.papermc.paper.transforms.net.minecraft.world.item.alchemy;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PotionBrewing implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "after PotionBrewing/use Item",
            //?} else {
            /*"after PotionBrewing/containerMixes",
            *///?}
            """
            private final it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap<org.bukkit.NamespacedKey, io.papermc.paper.potion.PaperPotionMix> customMixes = new it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap<>(); // Paper - Custom Potion Mixes
        """);
        source.replace("head PotionBrewing/isIngredient(ItemStack)", "tail PotionBrewing/isIngredient(ItemStack)", """
                return this.isContainerIngredient(stack) || this.isPotionIngredient(stack) || this.isCustomIngredient(stack); // Paper - Custom Potion Mixes
        """);
        source.insert("head PotionBrewing/hasMix(ItemStack, ItemStack)",
        //? if >= 1.21.4 {
            """
                // Paper start - Custom Potion Mixes
                if (this.hasCustomMix(reagent, potionItem)) {
                    return true;
                }
                // Paper end - Custom Potion Mixes
        """);
        //?} else {
        /*    """
                // Paper start - Custom Potion Mixes
                if (this.hasCustomMix(input, ingredient)) {
                    return true;
                }
                // Paper end - Custom Potion Mixes
        """);
        *///?}
        source.insert("before PotionBrewing/mix(ItemStack, ItemStack)/optional",
        //? if >= 1.21.4 {
            """
                    // Paper start - Custom Potion Mixes
                    for (io.papermc.paper.potion.PaperPotionMix mix : this.customMixes.values()) {
                        if (mix.input().test(potionItem) && mix.ingredient().test(potion)) {
                            return mix.result().copy();
                        }
                    }
                    // Paper end - Custom Potion Mixes
        """);
        //?} else {
        /*    """
                    // Paper start - Custom Potion Mixes
                    for (io.papermc.paper.potion.PaperPotionMix mix : this.customMixes.values()) {
                        if (mix.input().test(input) && mix.ingredient().test(ingredient)) {
                            return mix.result().copy();
                        }
                    }
                    // Paper end - Custom Potion Mixes
        """);
        *///?}
        source.insert("before PotionBrewing/Builder", """
            // Paper start - Custom Potion Mixes
            public boolean isCustomIngredient(ItemStack stack) {
                for (io.papermc.paper.potion.PaperPotionMix mix : this.customMixes.values()) {
                    if (mix.ingredient().test(stack)) {
                        return true;
                    }
                }
                return false;
            }

            public boolean isCustomInput(ItemStack stack) {
                for (io.papermc.paper.potion.PaperPotionMix mix : this.customMixes.values()) {
                    if (mix.input().test(stack)) {
                        return true;
                    }
                }
                return false;
            }

            private boolean hasCustomMix(ItemStack input, ItemStack ingredient) {
                for (io.papermc.paper.potion.PaperPotionMix mix : this.customMixes.values()) {
                    if (mix.input().test(input) && mix.ingredient().test(ingredient)) {
                        return true;
                    }
                }
                return false;
            }

            public void addPotionMix(io.papermc.paper.potion.PotionMix mix) {
                if (this.customMixes.containsKey(mix.getKey())) {
                    throw new IllegalArgumentException("Duplicate recipe ignored with ID " + mix.getKey());
                }
                this.customMixes.putAndMoveToFirst(mix.getKey(), new io.papermc.paper.potion.PaperPotionMix(mix));
            }

            public boolean removePotionMix(org.bukkit.NamespacedKey key) {
                return this.customMixes.remove(key) != null;
            }

            public PotionBrewing reload(FeatureFlagSet flags) {
                return bootstrap(flags);
            }
            // Paper end - Custom Potion Mixes

        """);
    }
}
