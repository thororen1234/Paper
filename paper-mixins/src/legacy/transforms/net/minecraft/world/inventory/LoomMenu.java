package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoomMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LoomMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/call set", """
                    // Paper start
                    int enumBannerPatternTypeOrdinal = id;
                    io.papermc.paper.event.player.PlayerLoomPatternSelectEvent event = new io.papermc.paper.event.player.PlayerLoomPatternSelectEvent((Player) player.getBukkitEntity(), ((CraftInventoryLoom) getBukkitView().getTopInventory()), org.bukkit.block.banner.PatternType.getByIdentifier(BannerPattern.values()[id].getHashname()));
                    if (!event.callEvent()) {
                        ((Player) player.getBukkitEntity()).updateInventory();
                        return false;
                    }
                    for (BannerPattern nms : BannerPattern.values()) {
                        if (event.getPatternType().getIdentifier().equals(nms.getHashname())) {
                            enumBannerPatternTypeOrdinal = nms.ordinal();
                            break;
                        }
                    }
                    ((Player) player.getBukkitEntity()).updateInventory();
                    this.selectedBannerPatternIndex.set(enumBannerPatternTypeOrdinal);
                    // Paper end
        """);
        source.replace("after LoomMenu/slotsChanged(Container)/call setupResultSlot", "tail LoomMenu/slotsChanged(Container)", """
                //this.c(); // Paper - done below
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 3); // Paper
        """);
    }
}
