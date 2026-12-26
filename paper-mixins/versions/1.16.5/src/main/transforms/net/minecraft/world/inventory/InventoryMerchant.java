package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryMerchant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before InventoryMerchant", """
        // CraftBukkit start
        import java.util.List;
        import net.minecraft.world.entity.npc.EntityVillager;
        import net.minecraft.world.entity.npc.EntityVillagerAbstract;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.entity.CraftAbstractVillager;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end

        """);
        source.insert("after InventoryMerchant/e", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

            public List<ItemStack> getContents() {
                return this.itemsInSlots;
            }

            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
                merchant.setTradingPlayer((EntityHuman) null); // SPIGOT-4860
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            @Override
            public int getMaxStackSize() {
                return maxStack;
            }

            public void setMaxStackSize(int i) {
                maxStack = i;
            }

            public org.bukkit.inventory.InventoryHolder getOwner() {
                return (merchant instanceof EntityVillagerAbstract) ? (CraftAbstractVillager) ((EntityVillagerAbstract) this.merchant).getBukkitEntity() : null;
            }

            @Override
            public Location getLocation() {
                return (merchant instanceof EntityVillager) ? ((EntityVillager) this.merchant).getBukkitEntity().getLocation() : null;
            }
            // CraftBukkit end
        """);
    }
}
