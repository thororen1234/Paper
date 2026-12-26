package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BrewingStandMenu/use Slot", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.CraftBrewingStandView bukkitEntity = null;
            private Inventory player;
            // CraftBukkit end
        """);
        source.replace("head BrewingStandMenu/<init>(int, Inventory)", "tail BrewingStandMenu/<init>(int, Inventory)", """
                this(containerId, playerInventory, new SimpleContainer(5), new io.papermc.paper.inventory.BrewingSimpleContainerData()); // Paper - Add totalBrewTime
        """);
        source.insert("before BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/use checkContainerSize", """
                this.player = playerInventory; // CraftBukkit
        """);
        source.replace("BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/use checkContainerDataCount", """
                checkContainerDataCount(brewingStandData, 3); // Paper - Add recipeBrewTime
        """);
        source.replace("after BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/call level", "before BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/use potionBrewing", """
                // Paper start - custom potion mixes
                this.addSlot(new BrewingStandMenu.PotionSlot(brewingStandContainer, 0, 56, 51, potionBrewing));
                this.addSlot(new BrewingStandMenu.PotionSlot(brewingStandContainer, 1, 79, 58, potionBrewing));
                this.addSlot(new BrewingStandMenu.PotionSlot(brewingStandContainer, 2, 102, 51, potionBrewing));
                // Paper end - custom potion mixes
        """);
        source.replace("BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/call addDataSlots", """
                // Paper start - Add recipeBrewTime
                this.addDataSlots(new SimpleContainerData(2) {
                    @Override
                    public int get(final int index) {
                        if (index == 0) return 400 * brewingStandData.get(index) / brewingStandData.get(2);
                        return brewingStandData.get(index);
                    }

                    @Override
                    public void set(final int index, final int value) {
                        brewingStandData.set(index, value);
                    }
                });
                // Paper end - Add recipeBrewTime
        """);
        source.insert("head BrewingStandMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.replace("BrewingStandMenu/quickMoveStack(Player, int)/access PotionSlot", """
                        } else if (BrewingStandMenu.PotionSlot.mayPlaceItem(itemStack, this.player.player.level().potionBrewing())) { // Paper - custom potion mixes
        """);
        source.replace("head BrewingStandMenu/PotionSlot", "after BrewingStandMenu/PotionSlot/<init>(Container, int, int, int)/x", """
                private final PotionBrewing potionBrewing; // Paper - custom potion mixes
                public PotionSlot(Container container, int slot, int x, int y, PotionBrewing potionBrewing) { // Paper - custom potion mixes
        """);
        source.insert("tail BrewingStandMenu/PotionSlot/<init>(Container, int, int, int)", """
                    this.potionBrewing = potionBrewing; // Paper - custom potion mixes
        """);
        source.replace("head BrewingStandMenu/PotionSlot/mayPlace(ItemStack)/block", "tail BrewingStandMenu/PotionSlot/mayPlace(ItemStack)", """
                    return mayPlaceItem(stack, this.potionBrewing); // Paper - custom potion mixes
        """);
        source.replace("before BrewingStandMenu/PotionSlot/mayPlaceItem(ItemStack)", "tail BrewingStandMenu/PotionSlot/mayPlaceItem(ItemStack)", """
                public static boolean mayPlaceItem(ItemStack stack, PotionBrewing potionBrewing) { // Paper - custom potion mixes
                    return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE) || potionBrewing.isCustomInput(stack); // Paper - Custom Potion Mixes
        """);
        source.insert("tail BrewingStandMenu", """
            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftBrewingStandView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryBrewer inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryBrewer(this.brewingStand);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.view.CraftBrewingStandView(this.player.player.getBukkitEntity(), inventory, this);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
