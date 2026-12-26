package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlacementInfo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PlacementInfo/use Item", """
            private final List<StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> unpackedIngredients; // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("head PlacementInfo/<init>(List<Ingredient>, List<StackedContents.IngredientInfo<Holder<Item>>>, List<Optional<PlacementInfo.SlotInfo>>)", "after PlacementInfo/<init>(List<Ingredient>, List<StackedContents.IngredientInfo<Holder<Item>>>, List<Optional<PlacementInfo.SlotInfo>>)/use Item", """
                List<Ingredient> ingredients, List<StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> rawIngredients, List<Optional<PlacementInfo.SlotInfo>> placementSlots // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before PlacementInfo/ingredientToContents(Ingredient)", "tail PlacementInfo/ingredientToContents(Ingredient)", """
            // Paper start - Improve exact choice recipe ingredients
            public static StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact> ingredientToContents(Ingredient ingredient) {
                return StackedItemContents.convertIngredientContents(ingredient.isExact() ? ingredient.itemStacks().stream().map(io.papermc.paper.inventory.recipe.ItemOrExact.Exact::new) : ingredient.items().stream().map(io.papermc.paper.inventory.recipe.ItemOrExact.Item::new), ingredient.isExact());
                // Paper end - Improve exact choice recipe ingredients
        """);
        source.replace("PlacementInfo/create(Ingredient)/use Item", """
                    StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact> ingredientInfo = ingredientToContents(ingredient); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("PlacementInfo/createFromOptionals(List<Optional<Ingredient>>)/list2", """
                List<StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> list2 = new ArrayList<>(i); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("PlacementInfo/create(List<Ingredient>)/list", """
                List<StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> list = new ArrayList<>(i); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before PlacementInfo/unpackedIngredients()", "after PlacementInfo/unpackedIngredients()/use Item", """
            public List<StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> unpackedIngredients() { // Paper - Improve exact choice recipe ingredients
        """);
    }
}
