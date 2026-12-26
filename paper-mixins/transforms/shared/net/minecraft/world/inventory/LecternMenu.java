package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LecternMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LecternMenu/lecternData", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.@org.jspecify.annotations.Nullable CraftLecternView view = null;
            private final org.bukkit.entity.Player player;
        """);
        source.replace("before LecternMenu/<init>(int)", "after LecternMenu/<init>(int)/call this", """
            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftLecternView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryLectern inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryLectern(this.lectern);
                this.view = new org.bukkit.craftbukkit.inventory.view.CraftLecternView(this.player, inventory, this);
                return this.view;
        """);
        source.insert("after LecternMenu/<init>(int)", "    // CraftBukkit end\n");
        source.replace("LecternMenu/<init>(int, Container, ContainerData)/lectern", """
            // CraftBukkit start - add player inventory
            public LecternMenu(final int containerId, final net.minecraft.world.entity.player.Inventory inventory) {
                this(containerId, new SimpleContainer(1), new SimpleContainerData(1), inventory);
            }

            public LecternMenu(final int containerId, final Container lectern, final ContainerData lecternData, net.minecraft.world.entity.player.Inventory inventory) {
                // CraftBukkit end - add player inventory
        """);
        source.insert("after LecternMenu/<init>(int, Container, ContainerData)/call addDataSlots", """
                this.player = (org.bukkit.entity.Player) inventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("before LecternMenu/clickMenuButton(Player, int)/greater_than_equal", """
                io.papermc.paper.event.player.PlayerLecternPageChangeEvent playerLecternPageChangeEvent; org.bukkit.craftbukkit.inventory.CraftInventoryLectern bukkitView; // Paper - Add PlayerLecternPageChangeEvent
        """);
        source.replace("LecternMenu/clickMenuButton(Player, int)/call setData [2/3]", """
                        // Paper start - Add PlayerLecternPageChangeEvent
                        bukkitView = (org.bukkit.craftbukkit.inventory.CraftInventoryLectern) getBukkitView().getTopInventory();
                        playerLecternPageChangeEvent = new io.papermc.paper.event.player.PlayerLecternPageChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), bukkitView, bukkitView.getHolder(), bukkitView.getBook(), io.papermc.paper.event.player.PlayerLecternPageChangeEvent.PageChangeDirection.LEFT, currentPage, currentPage - 1);
                        if (!playerLecternPageChangeEvent.callEvent()) {
                            return false;
                        }
                        this.setData(0, playerLecternPageChangeEvent.getNewPage());
                        // Paper end - Add PlayerLecternPageChangeEvent
        """);
        source.replace("LecternMenu/clickMenuButton(Player, int)/plus", """
                        // Paper start - Add PlayerLecternPageChangeEvent
                        bukkitView = (org.bukkit.craftbukkit.inventory.CraftInventoryLectern) getBukkitView().getTopInventory();
                        playerLecternPageChangeEvent = new io.papermc.paper.event.player.PlayerLecternPageChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), bukkitView, bukkitView.getHolder(), bukkitView.getBook(), io.papermc.paper.event.player.PlayerLecternPageChangeEvent.PageChangeDirection.RIGHT, currentPage, currentPage + 1);
                        if (!playerLecternPageChangeEvent.callEvent()) {
                            return false;
                        }
                        this.setData(0, playerLecternPageChangeEvent.getNewPage());
                        // Paper end - Add PlayerLecternPageChangeEvent
        """);
        source.insert("before LecternMenu/clickMenuButton(Player, int)/call removeItemNoUpdate", """
                        // CraftBukkit start - Event for taking the book
                        org.bukkit.event.player.PlayerTakeLecternBookEvent event = new org.bukkit.event.player.PlayerTakeLecternBookEvent(this.player, this.getBukkitView().getTopInventory(), this.getBukkitView().getTopInventory().getHolder());
                        if (!event.callEvent()) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.insert("before LecternMenu/stillValid(Player)/call stillValid", """
                if (this.lectern instanceof net.minecraft.world.level.block.entity.LecternBlockEntity.LecternInventory lecternInventory && !lecternInventory.getLectern().hasBook()) return false; // CraftBukkit
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
