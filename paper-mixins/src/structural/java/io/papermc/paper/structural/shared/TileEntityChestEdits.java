package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class TileEntityChestEdits {

    private TileEntityChestEdits() {
    }

    public static void addInventory(final Source source, final String location) {
        source.insert(location, """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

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

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
    }
}
