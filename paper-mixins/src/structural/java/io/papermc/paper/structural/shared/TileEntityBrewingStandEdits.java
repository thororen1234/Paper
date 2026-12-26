package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class TileEntityBrewingStandEdits {

    private TileEntityBrewingStandEdits() {
    }

    public static void addInventory(final Source source, final String location) {
        source.insert(location, """
            // CraftBukkit start - add fields and methods
            private int lastTick = MinecraftServer.currentTick;
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = 64;

            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            public List<ItemStack> getContents() {
                return this.items;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
    }
}
