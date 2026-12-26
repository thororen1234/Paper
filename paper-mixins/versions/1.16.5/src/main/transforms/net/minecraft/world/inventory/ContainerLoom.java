package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerLoom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerLoom", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.inventory.CraftInventoryLoom;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.entity.Player;
        // CraftBukkit end
        import io.papermc.paper.event.player.PlayerLoomPatternSelectEvent; // Paper

        """);
        source.insert("before ContainerLoom/containerAccess", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private Player player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryLoom inventory = new CraftInventoryLoom(this.craftInventory, this.resultInventory);
                bukkitEntity = new CraftInventoryView(this.player, inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.replace("ContainerLoom/d", """
            private final ContainerProperty d; public final ContainerProperty getSelectedBannerPattern() { return this.d; }; // Paper - OBFHELPER
        """);
        source.insert("tail ContainerLoom/<init>(int, PlayerInventory, ContainerAccess)/anonymous [1/6]", """

                    // CraftBukkit start
                    @Override
                    public Location getLocation() {
                        return containeraccess.getLocation();
                    }
                    // CraftBukkit end
        """);
        source.insert("tail ContainerLoom/<init>(int, PlayerInventory, ContainerAccess)/anonymous [2/6]", """

                    // CraftBukkit start
                    @Override
                    public Location getLocation() {
                        return containeraccess.getLocation();
                    }
                    // CraftBukkit end
        """);
        source.insert("tail ContainerLoom/<init>(int, PlayerInventory, ContainerAccess)", """
                player = (Player) playerinventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("head ContainerLoom/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.replace("before ContainerLoom/a(EntityHuman, int)/call set", "before ContainerLoom/a(EntityHuman, int)/call j", """
                    // Paper start
                    int enumBannerPatternTypeOrdinal = i;
                    PlayerLoomPatternSelectEvent event = new PlayerLoomPatternSelectEvent((Player) entityhuman.getBukkitEntity(), ((CraftInventoryLoom) getBukkitView().getTopInventory()), org.bukkit.block.banner.PatternType.getByIdentifier(EnumBannerPatternType.values()[i].getIdentifier()));
                    if (!event.callEvent()) {
                        ((Player) entityhuman.getBukkitEntity()).updateInventory();
                        return false;
                    }
                    for (EnumBannerPatternType nms : EnumBannerPatternType.values()) {
                        if (event.getPatternType().getIdentifier().equals(nms.getIdentifier())) {
                            enumBannerPatternTypeOrdinal = nms.ordinal();
                            break;
                        }
                    }
                    ((Player) entityhuman.getBukkitEntity()).updateInventory();
                    this.getSelectedBannerPattern().set(enumBannerPatternTypeOrdinal);
                    // Paper end
        """);
        source.replace("after ContainerLoom/a(IInventory)/call j", "tail ContainerLoom/a(IInventory)", """
                //this.c(); // Paper - done below
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 3); // Paper
        """);
        source.insert("after ContainerLoom/j()/call getList", """
                            // CraftBukkit start
                            while (nbttaglist.size() > 20) {
                                nbttaglist.remove(20);
                            }
                            // CraftBukkit end
        """);
    }
}
