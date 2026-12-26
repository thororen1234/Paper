package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemDye implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.event.entity.SheepDyeWoolEvent; // CraftBukkit
        """);
        source.replace(
            //? if >= 1.14.4 {
            "after ItemDye/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/call isAlive", "before ItemDye/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/int_literal",
            //?} else {
            /*"after ItemDye/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/not_equal_to", "before ItemDye/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/int_literal",
            *///?}
            """
                        // CraftBukkit start
                        byte bColor = (byte) this.b.getColorIndex();
                        SheepDyeWoolEvent event = new SheepDyeWoolEvent((org.bukkit.entity.Sheep) entitysheep.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData(bColor));
                        entitysheep.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return false;
                        }

                        entitysheep.setColor(EnumColor.fromColorIndex((byte) event.getColor().getWoolData()));
                        // CraftBukkit end
        """);
    }
}
