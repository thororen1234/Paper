package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerLectern implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerLectern", """
        // CraftBukkit start
        import net.minecraft.world.level.block.entity.TileEntityLectern.LecternInventory;
        import net.minecraft.world.entity.player.PlayerInventory;
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.inventory.CraftInventoryLectern;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerTakeLecternBookEvent;
        // CraftBukkit end
        import io.papermc.paper.event.player.PlayerLecternPageChangeEvent; // Paper

        """);
        source.insert("before ContainerLectern/inventory", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private Player player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryLectern inventory = new CraftInventoryLectern(this.inventory);
                bukkitEntity = new CraftInventoryView(this.player, inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.replace("before ContainerLectern/<init>(int)", "tail ContainerLectern/<init>(int)", """
            // CraftBukkit start - add player
            public ContainerLectern(int i, PlayerInventory playerinventory) {
                this(i, new InventorySubcontainer(1), new ContainerProperties(1), playerinventory);
        """);
        source.replace("before ContainerLectern/<init>(int, IInventory, IContainerProperties)", "head ContainerLectern/<init>(int, IInventory, IContainerProperties)", """
            public ContainerLectern(int i, IInventory iinventory, IContainerProperties icontainerproperties, PlayerInventory playerinventory) {
                // CraftBukkit end
        """);
        source.insert("tail ContainerLectern/<init>(int, IInventory, IContainerProperties)", """
                player = (Player) playerinventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("after ContainerLectern/a(EntityHuman, int)/j", """
                PlayerLecternPageChangeEvent playerLecternPageChangeEvent; CraftInventoryLectern bukkitView; // Paper
        """);
        source.replace("ContainerLectern/a(EntityHuman, int)/minus [2/2]", """
                            // Paper start
                            bukkitView = (CraftInventoryLectern) getBukkitView().getTopInventory();
                            playerLecternPageChangeEvent = new PlayerLecternPageChangeEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), bukkitView.getHolder(), bukkitView.getBook(), PlayerLecternPageChangeEvent.PageChangeDirection.LEFT, j, j - 1);
                            if (!playerLecternPageChangeEvent.callEvent()) {
                                return false;
                            }
                            this.setData(0, playerLecternPageChangeEvent.getNewPage());
                            // Paper end
        """);
        source.replace("ContainerLectern/a(EntityHuman, int)/plus", """
                            // Paper start
                            bukkitView = (CraftInventoryLectern) getBukkitView().getTopInventory();
                            playerLecternPageChangeEvent = new PlayerLecternPageChangeEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), bukkitView.getHolder(), bukkitView.getBook(), PlayerLecternPageChangeEvent.PageChangeDirection.RIGHT, j, j + 1);
                            if (!playerLecternPageChangeEvent.callEvent()) {
                                return false;
                            }
                            this.setData(0, playerLecternPageChangeEvent.getNewPage());
                            // Paper end
        """);
        source.insert("before ContainerLectern/a(EntityHuman, int)/itemstack", """
                            // CraftBukkit start - Event for taking the book
                            PlayerTakeLecternBookEvent event = new PlayerTakeLecternBookEvent(player, ((CraftInventoryLectern) getBukkitView().getTopInventory()).getHolder());
                            Bukkit.getServer().getPluginManager().callEvent(event);
                            if (event.isCancelled()) {
                                return false;
                            }
                            // CraftBukkit end
        """);
        source.insert("head ContainerLectern/canUse(EntityHuman)/block", """
                if (inventory instanceof LecternInventory && !((LecternInventory) inventory).getLectern().hasBook()) return false; // CraftBukkit
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
