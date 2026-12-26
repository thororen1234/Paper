package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LecternMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LecternMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/j", """
                io.papermc.paper.event.player.PlayerLecternPageChangeEvent playerLecternPageChangeEvent; CraftInventoryLectern bukkitView; // Paper - Add PlayerLecternPageChangeEvent
        """);
        source.replace("LecternMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/minus [2/2]", """
                            // Paper start - Add PlayerLecternPageChangeEvent
                            bukkitView = (CraftInventoryLectern) getBukkitView().getTopInventory();
                            playerLecternPageChangeEvent = new io.papermc.paper.event.player.PlayerLecternPageChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), bukkitView.getHolder(), bukkitView.getBook(), io.papermc.paper.event.player.PlayerLecternPageChangeEvent.PageChangeDirection.LEFT, j, j - 1);
                            if (!playerLecternPageChangeEvent.callEvent()) {
                                return false;
                            }
                            this.setData(0, playerLecternPageChangeEvent.getNewPage());
                            // Paper end - Add PlayerLecternPageChangeEvent
        """);
        source.replace("LecternMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/plus", """
                            // Paper start - Add PlayerLecternPageChangeEvent
                            bukkitView = (CraftInventoryLectern) getBukkitView().getTopInventory();
                            playerLecternPageChangeEvent = new io.papermc.paper.event.player.PlayerLecternPageChangeEvent((org.bukkit.entity.Player) player.getBukkitEntity(), bukkitView.getHolder(), bukkitView.getBook(), io.papermc.paper.event.player.PlayerLecternPageChangeEvent.PageChangeDirection.RIGHT, j, j + 1);
                            if (!playerLecternPageChangeEvent.callEvent()) {
                                return false;
                            }
                            this.setData(0, playerLecternPageChangeEvent.getNewPage());
                            // Paper end - Add PlayerLecternPageChangeEvent
        """);
    }
}
