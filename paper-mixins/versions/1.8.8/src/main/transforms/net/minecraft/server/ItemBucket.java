package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBucket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.player.PlayerBucketEmptyEvent;
        import org.bukkit.event.player.PlayerBucketFillEvent;
        // CraftBukkit end

        import org.github.paperspigot.PaperSpigotConfig; // PaperSpigot
        """);
        source.insert("after ItemBucket/a(ItemStack, World, EntityHuman)/access WATER", """
                                // CraftBukkit start
                                PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(entityhuman, blockposition.getX(), blockposition.getY(), blockposition.getZ(), null, itemstack, Items.WATER_BUCKET);

                                if (event.isCancelled()) {
                                    return itemstack;
                                }
                                // CraftBukkit end
        """);
        source.replace("ItemBucket/a(ItemStack, World, EntityHuman)/access WATER_BUCKET", """
                                return this.a(itemstack, entityhuman, Items.WATER_BUCKET, event.getItemStack()); // CraftBukkit - added Event stack
        """);
        source.insert("after ItemBucket/a(ItemStack, World, EntityHuman)/access LAVA", """
                                // CraftBukkit start
                                PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(entityhuman, blockposition.getX(), blockposition.getY(), blockposition.getZ(), null, itemstack, Items.LAVA_BUCKET);

                                if (event.isCancelled()) {
                                    return itemstack;
                                }
                                // CraftBukkit end
        """);
        source.replace("ItemBucket/a(ItemStack, World, EntityHuman)/access LAVA_BUCKET", """
                                return this.a(itemstack, entityhuman, Items.LAVA_BUCKET, event.getItemStack()); // CraftBukkit - added Event stack
        """);
        source.replace("head ItemBucket/a(ItemStack, World, EntityHuman)/block [11/13]", "tail ItemBucket/a(ItemStack, World, EntityHuman)/block [11/13]", """
                                // CraftBukkit start
                                PlayerBucketEmptyEvent event = CraftEventFactory.callPlayerBucketEmptyEvent(entityhuman, blockposition.getX(), blockposition.getY(), blockposition.getZ(), movingobjectposition.direction, itemstack);

                                if (event.isCancelled()) {
                                    return itemstack;
                                }

                                return CraftItemStack.asNMSCopy(event.getItemStack());
                                // CraftBukkit end
        """);
        source.insert("before ItemBucket/a(ItemStack, World, EntityHuman)/access abilities", """
                            // CraftBukkit start
                            PlayerBucketEmptyEvent event = CraftEventFactory.callPlayerBucketEmptyEvent(entityhuman, blockposition.getX(), blockposition.getY(), blockposition.getZ(), movingobjectposition.direction, itemstack);

                            if (event.isCancelled()) {
                                return itemstack;
                            }
                            // CraftBukkit end

        """);
        source.replace("after ItemBucket/a(ItemStack, World, EntityHuman)/call b [3/3]", "tail ItemBucket/a(ItemStack, World, EntityHuman)/block [13/13]", """
                                // PaperSpigot start - Stackable Buckets
                                if ((this == Items.LAVA_BUCKET && PaperSpigotConfig.stackableLavaBuckets) ||
                                        (this == Items.WATER_BUCKET && PaperSpigotConfig.stackableWaterBuckets)) {
                                    if (--itemstack.count <= 0) {
                                        return CraftItemStack.asNMSCopy(event.getItemStack());
                                    }
                                    if (!entityhuman.inventory.pickup(CraftItemStack.asNMSCopy(event.getItemStack()))) {
                                        entityhuman.drop(CraftItemStack.asNMSCopy(event.getItemStack()), false);
                                    }
                                    return itemstack;
                                }
                                // PaperSpigot end
                                return CraftItemStack.asNMSCopy(event.getItemStack()); // CraftBukkit
        """);
        source.replace("before ItemBucket/a(ItemStack, EntityHuman, Item)", "head ItemBucket/a(ItemStack, EntityHuman, Item)", """
            // CraftBukkit - added ob.ItemStack result - TODO: Is this... the right way to handle this?
            private ItemStack a(ItemStack itemstack, EntityHuman entityhuman, Item item, org.bukkit.inventory.ItemStack result) {
        """);
        source.replace("after ItemBucket/a(ItemStack, EntityHuman, Item)/less_than_equal", "tail ItemBucket/a(ItemStack, EntityHuman, Item)/block [3/5]", """
                    return CraftItemStack.asNMSCopy(result); // CraftBukkit
        """);
        source.replace("before ItemBucket/a(ItemStack, EntityHuman, Item)/call pickup", "after ItemBucket/a(ItemStack, EntityHuman, Item)/call drop", """
                    if (!entityhuman.inventory.pickup(CraftItemStack.asNMSCopy(result))) {
                        entityhuman.drop(CraftItemStack.asNMSCopy(result), false);
        """);
    }
}
