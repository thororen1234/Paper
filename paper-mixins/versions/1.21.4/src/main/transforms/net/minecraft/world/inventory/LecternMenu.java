package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LecternMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LecternMenu/lecternData", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.CraftLecternView bukkitEntity = null;
            private org.bukkit.entity.Player player;
        """);
        source.replace("before LecternMenu/<init>(int)", "tail LecternMenu/<init>(int)", """
            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftLecternView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryLectern inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryLectern(this.lectern);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.view.CraftLecternView(this.player, inventory, this);
                return this.bukkitEntity;
        """);
        source.insert("after LecternMenu/<init>(int)", """
            // CraftBukkit end
        """);
        source.replace("before LecternMenu/<init>(int, Container, ContainerData)", "after LecternMenu/<init>(int, Container, ContainerData)/lectern", """
            // CraftBukkit start - add player inventory
            public LecternMenu(int containerId, net.minecraft.world.entity.player.Inventory playerinventory) {
                this(containerId, new SimpleContainer(1), new SimpleContainerData(1), playerinventory);
            }

            public LecternMenu(int containerId, Container lectern, ContainerData lecternData, net.minecraft.world.entity.player.Inventory playerinventory) {
                // CraftBukkit end - add player inventory
        """);
        source.insert("tail LecternMenu/<init>(int, Container, ContainerData)", """
                this.player = (org.bukkit.entity.Player) playerinventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("before LecternMenu/clickMenuButton(Player, int)/greater_than_equal", """
                io.papermc.paper.event.player.PlayerLecternPageChangeEvent playerLecternPageChangeEvent; org.bukkit.craftbukkit.inventory.CraftInventoryLectern bukkitView; // Paper - Add PlayerLecternPageChangeEvent
        """);
        source.replace("LecternMenu/clickMenuButton(Player, int)/minus [2/2]", """
                            // Paper start - Add PlayerLecternPageChangeEvent
                            bukkitView = (org.bukkit.craftbukkit.inventory.CraftInventoryLectern) getBukkitView().getTopInventory();
                            playerLecternPageChangeEvent = new io.papermc.paper.event.player.PlayerLecternPageChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), bukkitView.getHolder(), bukkitView.getBook(), io.papermc.paper.event.player.PlayerLecternPageChangeEvent.PageChangeDirection.LEFT, i, i - 1);
                            if (!playerLecternPageChangeEvent.callEvent()) {
                                return false;
                            }
                            this.setData(0, playerLecternPageChangeEvent.getNewPage());
                            // Paper end - Add PlayerLecternPageChangeEvent
        """);
        source.replace("LecternMenu/clickMenuButton(Player, int)/plus", """
                            // Paper start - Add PlayerLecternPageChangeEvent
                            bukkitView = (org.bukkit.craftbukkit.inventory.CraftInventoryLectern) getBukkitView().getTopInventory();
                            playerLecternPageChangeEvent = new io.papermc.paper.event.player.PlayerLecternPageChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), bukkitView.getHolder(), bukkitView.getBook(), io.papermc.paper.event.player.PlayerLecternPageChangeEvent.PageChangeDirection.RIGHT, i, i + 1);
                            if (!playerLecternPageChangeEvent.callEvent()) {
                                return false;
                            }
                            this.setData(0, playerLecternPageChangeEvent.getNewPage());
                            // Paper end - Add PlayerLecternPageChangeEvent
        """);
        source.insert("before LecternMenu/clickMenuButton(Player, int)/itemStack", """
                            // CraftBukkit start - Event for taking the book
                            org.bukkit.event.player.PlayerTakeLecternBookEvent event = new org.bukkit.event.player.PlayerTakeLecternBookEvent(this.player, ((org.bukkit.craftbukkit.inventory.CraftInventoryLectern) this.getBukkitView().getTopInventory()).getHolder());
                            org.bukkit.Bukkit.getServer().getPluginManager().callEvent(event);
                            if (event.isCancelled()) {
                                return false;
                            }
                            // CraftBukkit end
        """);
        source.insert("head LecternMenu/stillValid(Player)/block", """
                if (this.lectern instanceof net.minecraft.world.level.block.entity.LecternBlockEntity.LecternInventory && !((net.minecraft.world.level.block.entity.LecternBlockEntity.LecternInventory) this.lectern).getLectern().hasBook()) return false; // CraftBukkit
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
