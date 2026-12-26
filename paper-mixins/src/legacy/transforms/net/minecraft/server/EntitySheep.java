package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySheep implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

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
                this.container.resultInventory = new InventoryCraftResult(); // CraftBukkit - add result slot for event
        """);
        source.insert(
            //? if >= 1.11.2 {
            "before EntitySheep/a(EntityHuman, EnumHand)/call setSheared",
            //?} else {
            /*"before EntitySheep/a(EntityHuman, EnumHand, ItemStack)/call setSheared",
            *///?}
            """
                        // CraftBukkit start
                        PlayerShearEntityEvent event = new PlayerShearEntityEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), this.getBukkitEntity());
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return false;
                        }
                        // CraftBukkit end

        """);
        source.insert(
            //? if >= 1.11.2 {
            "after EntitySheep/a(EntityHuman, EnumHand)/j",
            //?} else {
            /*"after EntitySheep/a(EntityHuman, EnumHand, ItemStack)/j",
            *///?}
            """
                            this.forceDrops = true; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.11.2 {
            "after EntitySheep/a(EntityHuman, EnumHand)/entityitem",
            //?} else {
            /*"after EntitySheep/a(EntityHuman, EnumHand, ItemStack)/entityitem",
            *///?}
            """
                            this.forceDrops = false; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.10.2 {
            "head EntitySheep/A()",
            //?} else {
            /*"head EntitySheep/B()",
            *///?}
            """
                // CraftBukkit start
                SheepRegrowWoolEvent event = new SheepRegrowWoolEvent((org.bukkit.entity.Sheep) this.getBukkitEntity());
                this.world.getServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) return;
                // CraftBukkit end
        """);
    }
}
