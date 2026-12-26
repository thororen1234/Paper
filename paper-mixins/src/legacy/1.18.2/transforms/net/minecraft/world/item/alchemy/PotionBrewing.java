package io.papermc.paper.transforms.net.minecraft.world.item.alchemy;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PotionBrewing implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PotionBrewing/CONTAINER_MIXES", """
            private static final it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap<org.bukkit.NamespacedKey, io.papermc.paper.potion.PaperPotionMix> CUSTOM_MIXES = new it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap<>(); // Paper
        """);
        source.replace("head PotionBrewing/isIngredient(ItemStack)", "tail PotionBrewing/isIngredient(ItemStack)", """
                return isContainerIngredient(stack) || isPotionIngredient(stack) || isCustomIngredient(stack); // Paper
        """);
        source.insert("head PotionBrewing/hasMix(ItemStack, ItemStack)", """
                // Paper start
                if (hasCustomMix(input, ingredient)) {
                    return true;
                }
                // Paper end
        """);
        source.insert("before PotionBrewing/mix(ItemStack, ItemStack)/potion", """
                    // Paper start
                    for (var mix : CUSTOM_MIXES.values()) {
                        if (mix.input().test(input) && mix.ingredient().test(ingredient)) {
                            return mix.result().copy();
                        }
                    }
                    // Paper end
        """);
        source.insert("after PotionBrewing/mix(ItemStack, ItemStack)", """

            // Paper start
            public static boolean isCustomIngredient(ItemStack stack) {
                for (var mix : CUSTOM_MIXES.values()) {
                    if (mix.ingredient().test(stack)) {
                        return true;
                    }
                }
                return false;
            }

            public static boolean isCustomInput(ItemStack stack) {
                for (var mix : CUSTOM_MIXES.values()) {
                    if (mix.input().test(stack)) {
                        return true;
                    }
                }
                return false;
            }

            private static boolean hasCustomMix(ItemStack input, ItemStack ingredient) {
                for (var mix : CUSTOM_MIXES.values()) {
                    if (mix.input().test(input) && mix.ingredient().test(ingredient)) {
                        return true;
                    }
                }
                return false;
            }

            public static void addPotionMix(io.papermc.paper.potion.PotionMix mix) {
                if (CUSTOM_MIXES.containsKey(mix.getKey())) {
                    throw new IllegalArgumentException("Duplicate recipe ignored with ID " + mix.getKey());
                }
                CUSTOM_MIXES.putAndMoveToFirst(mix.getKey(), new io.papermc.paper.potion.PaperPotionMix(mix));
            }

            public static boolean removePotionMix(org.bukkit.NamespacedKey key) {
                return CUSTOM_MIXES.remove(key) != null;
            }

            public static void reload() {
                POTION_MIXES.clear();
                CONTAINER_MIXES.clear();
                ALLOWED_CONTAINERS.clear();
                CUSTOM_MIXES.clear();
                bootStrap();
            }
            // Paper end
        """);
    }
}
