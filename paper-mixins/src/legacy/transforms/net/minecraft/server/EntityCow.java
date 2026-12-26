package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.11.2 {
            "after EntityCow/a(EntityHuman, EnumHand)/equal_to",
            //?} else {
            /*"after EntityCow/a(EntityHuman, EnumHand, ItemStack)/call isBaby",
            *///?}
            """
                    // CraftBukkit start - Got milk?
                    org.bukkit.Location loc = this.getBukkitEntity().getLocation();
                    org.bukkit.event.player.PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(entityhuman, loc.getBlockX(), loc.getBlockY(), loc.getBlockZ(), null, itemstack, Items.MILK_BUCKET);

                    if (event.isCancelled()) {
                        return false;
                    }

                    ItemStack result = CraftItemStack.asNMSCopy(event.getItemStack());
        """);
        //? if >= 1.11.2 {
        source.replace("after EntityCow/a(EntityHuman, EnumHand)/call isEmpty", "after EntityCow/a(EntityHuman, EnumHand)/call drop", """
                        entityhuman.a(enumhand, result);
                    } else if (!entityhuman.inventory.pickup(result)) {
                        entityhuman.drop(result, false);
        """);
        source.insert("after EntityCow/a(EntityHuman, EnumHand)/if [2/2]",
        //?} else {
        /*source.replace("before EntityCow/a(EntityHuman, EnumHand, ItemStack)/int_literal", "after EntityCow/a(EntityHuman, EnumHand, ItemStack)/call drop", """
                    if (--itemstack.count <= 0) {
                        entityhuman.a(enumhand, result);
                    } else if (!entityhuman.inventory.pickup(result)) {
                        entityhuman.drop(result, false);
        """);
        source.insert("after EntityCow/a(EntityHuman, EnumHand, ItemStack)/if [2/2]",
        *///?}
            """
                    // CraftBukkit end
        """);
    }
}
