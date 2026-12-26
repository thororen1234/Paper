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
                super("", new ItemStack(Items.LEATHER_HELMET), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.LEATHER_HELMET)));
            }
            // CraftBukkit end
        """);
        source.replace("RecipeRepair/craftItem(InventoryCrafting)/new ItemStack", """
                        // CraftBukkit start - Construct a dummy repair recipe
                        ItemStack result = new ItemStack(itemstack.getItem(), 1, i1);
                        NonNullList<RecipeItemStack> ingredients = NonNullList.a();
                        ingredients.add(RecipeItemStack.a(new ItemStack[]{itemstack2.cloneItemStack()}));
                        ingredients.add(RecipeItemStack.a(new ItemStack[]{itemstack.cloneItemStack()}));
                        ShapelessRecipes recipe = new ShapelessRecipes("", result.cloneItemStack(), ingredients);
                        recipe.key = new MinecraftKey("repairitem");
                        inventorycrafting.currentRecipe = recipe;
                        result = org.bukkit.craftbukkit.event.CraftEventFactory.callPreCraftEvent(inventorycrafting, result, inventorycrafting.container.getBukkitView(), true);
                        return result;
                        // return new ItemStack(itemstack2.getItem(), 1, i1);
                        // CraftBukkit end
        """);
    }
}
