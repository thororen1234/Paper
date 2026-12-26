package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerItemCooldowns implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerItemCooldowns/<init>(ServerPlayer)", """

            // Paper start - Add PlayerItemCooldownEvent
            @Override
            public void addCooldown(Item item, int duration) {
                io.papermc.paper.event.player.PlayerItemCooldownEvent event = new io.papermc.paper.event.player.PlayerItemCooldownEvent(this.player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemType.minecraftToBukkit(item), duration);
                if (event.callEvent()) {
                    super.addCooldown(item, event.getCooldown());
                }
            }
            // Paper end - Add PlayerItemCooldownEvent
        """);
    }
}
