package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerBeacon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerBeacon", """
        // CraftBukkit start
        import net.minecraft.world.entity.player.PlayerInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end

        // Paper start
        import io.papermc.paper.event.player.PlayerChangeBeaconEffectEvent;
        // Paper end

        """);
        source.insert("after ContainerBeacon/containerProperties", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.insert("after ContainerBeacon/<init>(int, IInventory, IContainerProperties, ContainerAccess)/call super", """
                player = (PlayerInventory) iinventory; // CraftBukkit - TODO: check this
        """);
        source.insert("head ContainerBeacon/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.replace("after ContainerBeacon/c(int, int)/call hasItem", "before ContainerBeacon/c(int, int)/call a", """
                    // Paper start
                    PlayerChangeBeaconEffectEvent event = new PlayerChangeBeaconEffectEvent((org.bukkit.entity.Player) this.player.player.getBukkitEntity(), org.bukkit.potion.PotionEffectType.getById(i), org.bukkit.potion.PotionEffectType.getById(j), this.containerAccess.getLocation().getBlock());
                    if (event.callEvent()) {
                        this.containerProperties.setProperty(1, event.getPrimary() == null ? 0 : event.getPrimary().getId());
                        this.containerProperties.setProperty(2, event.getSecondary() == null ? 0 : event.getSecondary().getId());
                        if (!event.willConsumeItem()) return;
        """);
        source.insert("after ContainerBeacon/c(int, int)/call a", """
                    }
                    // Paper end
        """);
        source.insert("tail ContainerBeacon", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryBeacon(this.beacon);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
