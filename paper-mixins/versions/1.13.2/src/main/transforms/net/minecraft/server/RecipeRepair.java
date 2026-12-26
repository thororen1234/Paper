package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeRepair implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """
        import java.util.stream.Stream;
        """);
        source.replace("before RecipeRepair", "head RecipeRepair", """
        public class RecipeRepair extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert("before RecipeRepair/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class
        """);
        source.replace("head RecipeRepair/<init>(MinecraftKey)", "tail RecipeRepair/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.LEATHER_HELMET), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.LEATHER_HELMET)));
        """);
        source.insert("after RecipeRepair/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
        source.insert("after RecipeRepair/craftItem(IInventory)/call setDamage", """
                        // CraftBukkit start - Construct a dummy repair recipe
                        if (iinventory instanceof InventoryCrafting) {
                            InventoryCrafting inventorycrafting = (InventoryCrafting) iinventory;
                            NonNullList<RecipeItemStack> ingredients = NonNullList.a();
                            ingredients.add(new RecipeItemStack(Stream.of(new RecipeItemStack.StackProvider(itemstack2.cloneItemStack()))));
                            ingredients.add(new RecipeItemStack(Stream.of(new RecipeItemStack.StackProvider(itemstack.cloneItemStack()))));
                            ShapelessRecipes recipe = new ShapelessRecipes(new MinecraftKey("repairitem"), "", itemstack3.cloneItemStack(), ingredients);
                            inventorycrafting.setCurrentRecipe(recipe);
                            itemstack3 = org.bukkit.craftbukkit.event.CraftEventFactory.callPreCraftEvent(inventorycrafting, inventorycrafting.resultInventory, itemstack3, inventorycrafting.container.getBukkitView(), true);
                        }
                        // CraftBukkit end
        """);
    }
}
