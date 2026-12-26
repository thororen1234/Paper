package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeRepair implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeRepair", "head RecipeRepair", """
        public class RecipeRepair extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.replace("tail RecipeRepair/<init>()", "head RecipeRepair/<init>()", """
            // CraftBukkit start - Delegate to new parent class
            public RecipeRepair() {
                super(new ItemStack(Items.LEATHER_HELMET), java.util.Arrays.asList(new ItemStack(Items.LEATHER_HELMET)));
            }
            // CraftBukkit end
        """);
        source.replace("RecipeRepair/craftItem(InventoryCrafting)/new ItemStack", """
                        // CraftBukkit start - Construct a dummy repair recipe
                        ItemStack result = new ItemStack(itemstack.getItem(), 1, i1);
                        java.util.List<ItemStack> ingredients = new ArrayList<ItemStack>();
                        ingredients.add(itemstack2.cloneItemStack());
                        ingredients.add(itemstack.cloneItemStack());
                        ShapelessRecipes recipe = new ShapelessRecipes(result.cloneItemStack(), ingredients);
                        inventorycrafting.currentRecipe = recipe;
                        result = org.bukkit.craftbukkit.event.CraftEventFactory.callPreCraftEvent(inventorycrafting, result, CraftingManager.getInstance().lastCraftView, true);
                        return result;
                        // return new ItemStack(itemstack2.getItem(), 1, i1);
                        // CraftBukkit end
        """);
    }
}
