package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemDye implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access player", """

        import org.bukkit.event.entity.SheepDyeWoolEvent; // CraftBukkit
        """);
        source.replace("before ItemDye/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/call setColor", "before ItemDye/a(ItemStack, EntityHuman, EntityLiving, EnumHand)/int_literal", """
                            // CraftBukkit start
                            byte bColor = (byte) this.b.getColorIndex();
                            SheepDyeWoolEvent event = new SheepDyeWoolEvent((org.bukkit.entity.Sheep) entitysheep.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData(bColor));
                            entitysheep.world.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return EnumInteractionResult.PASS;
                            }

                            entitysheep.setColor(EnumColor.fromColorIndex((byte) event.getColor().getWoolData()));
                            // CraftBukkit end
        """);
    }
}
