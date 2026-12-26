package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EmptyMapItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EmptyMapItem/use(Level, Player, InteractionHand)/call consume", """
                    org.bukkit.inventory.ItemStack emptyMap = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemStack); // Paper - PlayerMapFilledEvent
        """);
        source.insert("before EmptyMapItem/use(Level, Player, InteractionHand)/call isEmpty", """
                    // Paper start - PlayerMapFilledEvent
                    io.papermc.paper.event.player.PlayerMapFilledEvent event = new io.papermc.paper.event.player.PlayerMapFilledEvent((org.bukkit.entity.Player) player.getBukkitEntity(), emptyMap, org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(map));
                    event.callEvent();
                    map = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getCreatedMap());
                    // Paper end - PlayerMapFilledEvent
        """);
    }
}
