package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import com.google.common.collect.ImmutableMap;
        """);
        source.insert("before TileEntityFurnace", """
        // CraftBukkit start
        import java.util.List;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.entity.Player;
        import org.bukkit.event.inventory.FurnaceBurnEvent;
        import org.bukkit.event.inventory.FurnaceExtractEvent;
        import org.bukkit.event.inventory.FurnaceSmeltEvent;
        // CraftBukkit end

        """);
        source.insert("before TileEntityFurnace/cookTime", """
            public double cookSpeedMultiplier = 1.0; // Paper - cook speed multiplier API
        """);
        source.insert("before TileEntityFurnace/f()", """
            private static Map<Item, Integer> cachedBurnDurations = null; // Paper - cache burn durations

            public static Map<Item, Integer> getBurnDurations() { return f(); } // Paper - OBFHELPER
        """);
        source.insert("head TileEntityFurnace/f()", """
                // Paper start - cache burn durations
                if(cachedBurnDurations != null) {
                    return cachedBurnDurations;
                }
                // Paper end
        """);
        source.replace("before TileEntityFurnace/f()/return", "tail TileEntityFurnace/f()", """
                // Paper start - cache burn durations
                cachedBurnDurations = ImmutableMap.copyOf(map);
                return cachedBurnDurations;
                // Paper end
        """);
        source.insert("after TileEntityFurnace/f()", """

            // CraftBukkit start - add fields and methods
            private int maxStack = MAX_STACK;
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();

            public List<ItemStack> getContents() {
                return this.items;
            }

            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            @Override
            public int getMaxStackSize() {
                return maxStack;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        source.insert("tail TileEntityFurnace/load(IBlockData, NBTTagCompound)", """
                // Paper start - cook speed API
                if (nbttagcompound.hasKey("Paper.CookSpeedMultiplier")) {
                    this.cookSpeedMultiplier = nbttagcompound.getDouble("Paper.CookSpeedMultiplier");
                }
                // Paper end
        """);
        source.insert("before TileEntityFurnace/save(NBTTagCompound)/call a", """
                nbttagcompound.setDouble("Paper.CookSpeedMultiplier", this.cookSpeedMultiplier); // Paper - cook speed multiplier API
        """);
        source.replace("TileEntityFurnace/tick()/irecipe", """
                        IRecipe irecipe = this.world.getCraftingManager().craft((Recipes<RecipeCooking>) this.c, this, this.world).orElse(null); // Eclipse fail
        """);
        source.replace("TileEntityFurnace/tick()/call fuelTime", """
                            // CraftBukkit start
                            CraftItemStack fuel = CraftItemStack.asCraftMirror(itemstack);

                            FurnaceBurnEvent furnaceBurnEvent = new FurnaceBurnEvent(CraftBlock.at(this.world, this.position), fuel, fuelTime(itemstack));
                            this.world.getServer().getPluginManager().callEvent(furnaceBurnEvent);

                            if (furnaceBurnEvent.isCancelled()) {
                                return;
                            }

                            this.burnTime = furnaceBurnEvent.getBurnTime();
        """);
        source.replace("after TileEntityFurnace/tick()/access ticksForCurrentFuel", "head TileEntityFurnace/tick()/block [8/15]", """
                            if (this.isBurning() && furnaceBurnEvent.isBurning()) {
                                // CraftBukkit end
        """);
        source.replace("before TileEntityFurnace/tick()/if [7/12]", "before TileEntityFurnace/tick()/item", """
                                if (!itemstack.isEmpty() && furnaceBurnEvent.willConsumeFuel()) { // Paper
        """);
        source.replace("after TileEntityFurnace/tick()/prefix_increment", "head TileEntityFurnace/tick()/block [12/15]", """
                            if (this.cookTime >= this.cookTimeTotal) { // Paper - cook speed multiplier API
        """);
        source.insert("before TileEntityFurnace/burn(IRecipe<?>)/if [2/5]", """
                    // CraftBukkit start - fire FurnaceSmeltEvent
                    CraftItemStack source = CraftItemStack.asCraftMirror(itemstack);
                    org.bukkit.inventory.ItemStack result = CraftItemStack.asBukkitCopy(itemstack1);

                    FurnaceSmeltEvent furnaceSmeltEvent = new FurnaceSmeltEvent(this.world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), source, result, (org.bukkit.inventory.CookingRecipe<?>) irecipe.toBukkitRecipe()); // Paper
                    this.world.getServer().getPluginManager().callEvent(furnaceSmeltEvent);

                    if (furnaceSmeltEvent.isCancelled()) {
                        return;
                    }

                    result = furnaceSmeltEvent.getResult();
                    itemstack1 = CraftItemStack.asNMSCopy(result);

                    if (!itemstack1.isEmpty()) {
                        if (itemstack2.isEmpty()) {
                            this.items.set(2, itemstack1.cloneItemStack());
                        } else if (CraftItemStack.asCraftMirror(itemstack2).isSimilar(result)) {
                            itemstack2.add(itemstack1.getCount());
                        } else {
                            return;
                        }
                    }

                    /*
        """);
        source.insert("after TileEntityFurnace/burn(IRecipe<?>)/if [2/4]", """
                    */
                    // CraftBukkit end
        """);
        source.replace("TileEntityFurnace/fuelTime(ItemStack)/call f", """
                    return getBurnDurations().getOrDefault(item, 0); // Paper - cache burn durations
        """);
        source.replace("before TileEntityFurnace/getRecipeCookingTime()", "tail TileEntityFurnace/getRecipeCookingTime()", """
            // Paper begin - Expose this function so CraftFurnace can correctly scale the total cooking time to a new multiplier
            public int getRecipeCookingTime() {
                /* Scale the recipe's cooking time to the current cookSpeedMultiplier */
                int cookTime = (this.hasWorld()) ? (Integer) this.world.getCraftingManager().craft((Recipes<RecipeCooking>) this.c, this, this.world).map(RecipeCooking::getCookingTime).orElse(200) : 200; // CraftBukkit - SPIGOT-4302 // Eclipse fail
                return (int) Math.ceil (cookTime / this.cookSpeedMultiplier);
        """);
        source.insert("after TileEntityFurnace/getRecipeCookingTime()", """
            // Paper end
        """);
        source.replace("head TileEntityFurnace/isFuel(ItemStack)", "tail TileEntityFurnace/isFuel(ItemStack)", """
                return getBurnDurations().containsKey(itemstack.getItem()); // Paper - cache burn durations
        """);
        source.replace("before TileEntityFurnace/d(EntityHuman)", "after TileEntityFurnace/d(EntityHuman)/list", """
            public void d(EntityHuman entityhuman, ItemStack itemstack, int amount) { // CraftBukkit
                List<IRecipe<?>> list = this.a(entityhuman.world, entityhuman.getPositionVector(), entityhuman, itemstack, amount); // CraftBukkit
        """);
        source.insert("head TileEntityFurnace/a(World, Vec3D)", """
                // CraftBukkit start
                return this.a(world, vec3d, null, null, 0);
            }

            public List<IRecipe<?>> a(World world, Vec3D vec3d, EntityHuman entityhuman, ItemStack itemstack, int amount) {
                // CraftBukkit end
        """);
        source.replace("TileEntityFurnace/a(World, Vec3D)/call a", """
                        a(world, vec3d, entry.getIntValue(), ((RecipeCooking) irecipe).getExperience(), entityhuman, itemstack, amount); // CraftBukkit
        """);
        source.replace("before TileEntityFurnace/a(World, Vec3D, int, float)", "head TileEntityFurnace/a(World, Vec3D, int, float)", """
            private void a(World world, Vec3D vec3d, int i, float f, EntityHuman entityhuman, ItemStack itemstack, int amount) { // CraftBukkit
        """);
        source.insert("before TileEntityFurnace/a(World, Vec3D, int, float)/while_loop", """
                // CraftBukkit start - fire FurnaceExtractEvent
                if (amount != 0) {
                    FurnaceExtractEvent event = new FurnaceExtractEvent((Player) entityhuman.getBukkitEntity(), CraftBlock.at(world, position), org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(itemstack.getItem()), amount, j);
                    world.getServer().getPluginManager().callEvent(event);
                    j = event.getExpToDrop();
                }
                // CraftBukkit end

        """);
        source.replace("TileEntityFurnace/a(World, Vec3D, int, float)/call addEntity", """
                    world.addEntity(new EntityExperienceOrb(world, vec3d.x, vec3d.y, vec3d.z, k, org.bukkit.entity.ExperienceOrb.SpawnReason.FURNACE, entityhuman)); // Paper
        """);
    }
}
