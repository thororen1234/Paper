package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerItemCooldowns implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerItemCooldowns/onCooldownStarted(ResourceLocation, int)", """
            // Paper start - Add PlayerItemCooldownEvent
            @Override
            public void addCooldown(ItemStack item, int duration) {
                final ResourceLocation cooldownGroup = this.getCooldownGroup(item);
                final io.papermc.paper.event.player.PlayerItemCooldownEvent event = new io.papermc.paper.event.player.PlayerItemCooldownEvent(
                    this.player.getBukkitEntity(),
                    org.bukkit.craftbukkit.inventory.CraftItemType.minecraftToBukkit(item.getItem()),
                    org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(cooldownGroup),
                    duration
                );
                if (event.callEvent()) {
                    super.addCooldown(cooldownGroup, event.getCooldown(), false);
                }
            }

            @Override
            public void addCooldown(ResourceLocation groupId, int duration, boolean callEvent) {
                if (callEvent) {
                    final io.papermc.paper.event.player.PlayerItemGroupCooldownEvent event = new io.papermc.paper.event.player.PlayerItemGroupCooldownEvent(
                        this.player.getBukkitEntity(),
                        org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(groupId),
                        duration
                    );
                    if (!event.callEvent()) {
                        return;
                    }

                    duration = event.getCooldown();
                }
                super.addCooldown(groupId, duration, false);
            }
            // Paper end - Add PlayerItemCooldownEvent

        """);
    }
}
