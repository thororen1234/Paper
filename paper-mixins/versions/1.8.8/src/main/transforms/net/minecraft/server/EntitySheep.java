package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySheep implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """

        // CraftBukkit start
        import org.bukkit.event.entity.SheepRegrowWoolEvent;
        import org.bukkit.event.player.PlayerShearEntityEvent;
        import org.bukkit.inventory.InventoryView;
        // CraftBukkit end
        """);
        source.insert("tail EntitySheep/anonymous", """

                // CraftBukkit start
                @Override
                public InventoryView getBukkitView() {
                    return null; // TODO: O.O
                }
                // CraftBukkit end
        """);
        source.insert("tail EntitySheep/<init>(World)", """
                this.bm.resultInventory = new InventoryCraftResult(); // CraftBukkit - add result slot for event
        """);
        source.insert("before EntitySheep/a(EntityHuman)/call setSheared", """
                        // CraftBukkit start
                        PlayerShearEntityEvent event = new PlayerShearEntityEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), this.getBukkitEntity());
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return false;
                        }
                        // CraftBukkit end

        """);
        source.replace("head EntitySheep/v()", "before EntitySheep/v()/if", """
                // CraftBukkit start
                SheepRegrowWoolEvent event = new SheepRegrowWoolEvent((org.bukkit.entity.Sheep) this.getBukkitEntity());
                this.world.getServer().getPluginManager().callEvent(event);

                if (!event.isCancelled()) {
                    this.setSheared(false);
                }
                // CraftBukkit end
        """);
    }
}
