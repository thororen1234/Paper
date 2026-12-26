package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBucket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.player.PlayerBucketEmptyEvent;
        import org.bukkit.event.player.PlayerBucketFillEvent;
        // CraftBukkit end
        """);
        source.insert("after ItemBucket/a(World, EntityHuman, EnumHand)/access WATER", """
                                // CraftBukkit start
                                PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(entityhuman, blockposition.getX(), blockposition.getY(), blockposition.getZ(), null, itemstack, Items.WATER_BUCKET);
        \s
                                if (event.isCancelled()) {
                                    return new InteractionResultWrapper(EnumInteractionResult.FAIL, itemstack);
                                }
                                // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.12.2 {
            "after ItemBucket/a(World, EntityHuman, EnumHand)/access S", "before ItemBucket/a(World, EntityHuman, EnumHand)/access LAVA",
            //?} else {
            /*"after ItemBucket/a(World, EntityHuman, EnumHand)/access P", "before ItemBucket/a(World, EntityHuman, EnumHand)/access LAVA",
            *///?}
            """
                                return new InteractionResultWrapper(EnumInteractionResult.SUCCESS, this.a(itemstack, entityhuman, Items.WATER_BUCKET, event.getItemStack())); // CraftBukkit
        """);
        source.insert(
            //? if >= 1.12.2 {
            "before ItemBucket/a(World, EntityHuman, EnumHand)/access T",
            //?} else {
            /*"before ItemBucket/a(World, EntityHuman, EnumHand)/access Q",
            *///?}
            """
                                // CraftBukkit start
                                PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(entityhuman, blockposition.getX(), blockposition.getY(), blockposition.getZ(), null, itemstack, Items.LAVA_BUCKET);

                                if (event.isCancelled()) {
                                    return new InteractionResultWrapper(EnumInteractionResult.FAIL, itemstack);
                                }
                                // CraftBukkit end
        """);
        source.replace("ItemBucket/a(World, EntityHuman, EnumHand)/access LAVA_BUCKET", """
                                return new InteractionResultWrapper(EnumInteractionResult.SUCCESS, this.a(itemstack, entityhuman, Items.LAVA_BUCKET, event.getItemStack())); // CraftBukkit
        """);
        source.replace(
            //? if >= 1.12.2 {
            "before ItemBucket/a(World, EntityHuman, EnumHand)/if [9/10]", "before ItemBucket/a(World, EntityHuman, EnumHand)/instance_of",
            //?} else {
            /*"before ItemBucket/a(World, EntityHuman, EnumHand)/if [9/9]", "head ItemBucket/a(World, EntityHuman, EnumHand)/block [14/15]",
            *///?}
            """
                        } else if (this.a(entityhuman, world, blockposition1, movingobjectposition.direction, blockposition, itemstack)) { // CraftBukkit
        """);
        source.replace("before ItemBucket/a(ItemStack, EntityHuman, Item)", "head ItemBucket/a(ItemStack, EntityHuman, Item)", """
            // CraftBukkit - added ob.ItemStack result - TODO: Is this... the right way to handle this?
            private ItemStack a(ItemStack itemstack, EntityHuman entityhuman, Item item, org.bukkit.inventory.ItemStack result) {
        """);
        source.replace("after ItemBucket/a(ItemStack, EntityHuman, Item)/call isEmpty", "tail ItemBucket/a(ItemStack, EntityHuman, Item)/block [4/6]", """
                        // CraftBukkit start
                        return CraftItemStack.asNMSCopy(result);
        """);
        source.replace("before ItemBucket/a(ItemStack, EntityHuman, Item)/call pickup", "after ItemBucket/a(ItemStack, EntityHuman, Item)/call drop", """
                        if (!entityhuman.inventory.pickup(CraftItemStack.asNMSCopy(result))) {
                            entityhuman.drop(CraftItemStack.asNMSCopy(result), false);
                            // CraftBukkit end
        """);
        source.insert("before ItemBucket/a(EntityHuman, World, BlockPosition)", """
            // CraftBukkit start
        """);
        source.insert("head ItemBucket/a(EntityHuman, World, BlockPosition)", """
                return a(entityhuman, world, blockposition, null, blockposition, null);
            }

            public boolean a(EntityHuman entityhuman, World world, BlockPosition blockposition, EnumDirection enumdirection, BlockPosition clicked, ItemStack itemstack) {
                // CraftBukkit end
        """);
        source.insert("before ItemBucket/a(EntityHuman, World, BlockPosition)/call l", """
                        // CraftBukkit start
                        if (entityhuman != null) {
                            PlayerBucketEmptyEvent event = CraftEventFactory.callPlayerBucketEmptyEvent(entityhuman, clicked.getX(), clicked.getY(), clicked.getZ(), enumdirection, itemstack);
                            if (event.isCancelled()) {
                                // TODO: inventory not updated
                                return false;
                            }
                        }
                        // CraftBukkit end
        """);
    }
}
