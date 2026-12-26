package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySheep implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntitySheep", """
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
        source.replace("before EntitySheep/bE", "after EntitySheep/enummap", """
            private static final Map<EnumColor, IMaterial> bE = (Map) SystemUtils.a(Maps.newEnumMap(EnumColor.class), (enummap) -> { // CraftBukkit - decompile error
        """);
        source.insert("before EntitySheep/a(EntityHuman, EnumHand)/call setSheared", """
                        // CraftBukkit start
                        PlayerShearEntityEvent event = new PlayerShearEntityEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), this.getBukkitEntity());
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return false;
                        }
                        // CraftBukkit end

        """);
        source.insert("after EntitySheep/a(EntityHuman, EnumHand)/j", """
                            this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after EntitySheep/a(EntityHuman, EnumHand)/call get", """
                            this.forceDrops = false; // CraftBukkit
        """);
        source.replace("after EntitySheep/createChild(EntityAgeable)/entitysheep", "after EntitySheep/createChild(EntityAgeable)/entitysheep1", """
                EntitySheep entitysheep1 = EntityTypes.SHEEP.create(world); // Paper
        """);
        source.insert("head EntitySheep/x()", """
                // CraftBukkit start
                SheepRegrowWoolEvent event = new SheepRegrowWoolEvent((org.bukkit.entity.Sheep) this.getBukkitEntity());
                this.world.getServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) return;
                // CraftBukkit end
        """);
        source.insert("before EntitySheep/a(EntityAnimal, EntityAnimal)/itemstack", """
                this.container.resultInventory = new InventoryCraftResult(); // CraftBukkit - add result slot for event
        """);
    }
}
