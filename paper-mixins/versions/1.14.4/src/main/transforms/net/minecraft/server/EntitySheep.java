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
        source.replace("after EntitySheep/bz", "after EntitySheep/enummap", """
            private static final Map<EnumColor, IMaterial> bA = (Map) SystemUtils.a(Maps.newEnumMap(EnumColor.class), (enummap) -> { // CraftBukkit - decompile error
        """);
        source.insert("after EntitySheep/a(EntityHuman, EnumHand)/equal_to", """
                    // CraftBukkit start
                    PlayerShearEntityEvent event = new PlayerShearEntityEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), this.getBukkitEntity());
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return false;
                    }
                    // CraftBukkit end

        """);
        source.insert("after EntitySheep/shear()/j", """
                        this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after EntitySheep/shear()/call get", """
                        this.forceDrops = false; // CraftBukkit
        """);
        source.insert("after EntitySheep/blockEaten()/modifiers", """
                // CraftBukkit start
                SheepRegrowWoolEvent event = new SheepRegrowWoolEvent((org.bukkit.entity.Sheep) this.getBukkitEntity());
                this.world.getServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) return;
                // CraftBukkit end
        """);
        source.replace("before EntitySheep/a(EntityAnimal, EntityAnimal)/optional", "after EntitySheep/a(EntityAnimal, EntityAnimal)/call craft", """
                Optional<Item> optional = this.world.getCraftingManager().craft(Recipes.CRAFTING, inventorycrafting, this.world).map((recipecrafting) -> { // Eclipse fail
        """);
        source.insert("tail EntitySheep/a(EnumColor, EnumColor)/anonymous", """

                    // CraftBukkit start
                    @Override
                    public InventoryView getBukkitView() {
                        return null; // TODO: O.O
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntitySheep/a(EnumColor, EnumColor)/return", """
                inventorycrafting.resultInventory = new InventoryCraftResult(); // CraftBukkit - add result slot for event
        """);
    }
}
