package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemDye implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.entity.SheepDyeWoolEvent; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.9.4 {
            "after ItemDye/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/not_equal_to",
            //?} else {
            /*"after ItemDye/a(ItemStack, EntityHuman, EntityLiving)/not_equal_to",
            *///?}
            """
                        // CraftBukkit start
                        byte bColor = (byte) enumcolor.getColorIndex();
                        SheepDyeWoolEvent event = new SheepDyeWoolEvent((org.bukkit.entity.Sheep) entitysheep.getBukkitEntity(), org.bukkit.DyeColor.getByData(bColor));
                        entitysheep.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return false;
                        }

                        enumcolor = EnumColor.fromColorIndex((byte) event.getColor().getWoolData());
                        // CraftBukkit end
        """);
    }
}
