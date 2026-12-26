package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryHorseChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import java.util.List;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end
        """);
        source.insert("tail InventoryHorseChest", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private EntityHorse horse;
            private int maxStack = MAX_STACK;

            public InventoryHorseChest(String s, int i, EntityHorse horse) {
                super(s, false, i, (org.bukkit.craftbukkit.entity.CraftHorse) horse.getBukkitEntity());
                this.horse = horse;
            }

            @Override
            public ItemStack[] getContents() {
                return this.items;
            }

            @Override
            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            @Override
            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            @Override
            public List<HumanEntity> getViewers() {
                return transaction;
            }

            @Override
            public org.bukkit.inventory.InventoryHolder getOwner() {
                return (org.bukkit.entity.Horse) this.horse.getBukkitEntity();
            }

            @Override
            public void setMaxStackSize(int size) {
                maxStack = size;
            }

            @Override
            public int getMaxStackSize() {
                return maxStack;
            }
            // CraftBukkit end
        """);
    }
}
