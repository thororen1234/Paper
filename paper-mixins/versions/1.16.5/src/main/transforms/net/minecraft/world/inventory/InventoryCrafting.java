package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryCrafting implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before InventoryCrafting", """
        // CraftBukkit start
        import java.util.List;
        import net.minecraft.world.item.crafting.IRecipe;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.event.inventory.InventoryType;
        // CraftBukkit end

        """);
        source.insert("after InventoryCrafting/container", """

            // CraftBukkit start - add fields
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private IRecipe currentRecipe;
            public IInventory resultInventory;
            private EntityHuman owner;
            private int maxStack = MAX_STACK;

            public List<ItemStack> getContents() {
                return this.items;
            }

            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            public InventoryType getInvType() {
                return items.size() == 4 ? InventoryType.CRAFTING : InventoryType.WORKBENCH;
            }

            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            public org.bukkit.inventory.InventoryHolder getOwner() {
                return (owner == null) ? null : owner.getBukkitEntity();
            }

            @Override
            public int getMaxStackSize() {
                return maxStack;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
                resultInventory.setMaxStackSize(size);
            }

            @Override
            public Location getLocation() {
                return container instanceof ContainerWorkbench ? ((ContainerWorkbench) container).containerAccess.getLocation() : owner.getBukkitEntity().getLocation();
            }

            @Override
            public IRecipe getCurrentRecipe() {
                return currentRecipe;
            }

            @Override
            public void setCurrentRecipe(IRecipe currentRecipe) {
                this.currentRecipe = currentRecipe;
            }

            public InventoryCrafting(Container container, int i, int j, EntityHuman player) {
                this(container, i, j);
                this.owner = player;
            }
            // CraftBukkit end
        """);
    }
}
