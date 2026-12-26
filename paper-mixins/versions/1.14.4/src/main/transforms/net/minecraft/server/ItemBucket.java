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
        import org.bukkit.craftbukkit.util.DummyGeneratorAccess;
        import org.bukkit.event.player.PlayerBucketEmptyEvent;
        import org.bukkit.event.player.PlayerBucketFillEvent;
        // CraftBukkit end
        """);
        source.insert("before ItemBucket/a(World, EntityHuman, EnumHand)/fluidtype", """
                                // CraftBukkit start
                                FluidType dummyFluid = ((IFluidSource) iblockdata.getBlock()).removeFluid(DummyGeneratorAccess.INSTANCE, blockposition, iblockdata);
                                PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(world, entityhuman, blockposition, blockposition, movingobjectpositionblock.getDirection(), itemstack, dummyFluid.b(), enumhand); // Paper - add enumHand

                                if (event.isCancelled()) {
                                    ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutBlockChange(world, blockposition)); // SPIGOT-5163 (see PlayerInteractManager)
                                    ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory(); // SPIGOT-4541
                                    return new InteractionResultWrapper(EnumInteractionResult.FAIL, itemstack);
                                }
                                // CraftBukkit end
        """);
        source.replace("ItemBucket/a(World, EntityHuman, EnumHand)/itemstack1", """
                                    ItemStack itemstack1 = this.a(itemstack, entityhuman, fluidtype.b(), event.getItemStack()); // CraftBukkit
        """);
        source.replace("before ItemBucket/a(World, EntityHuman, EnumHand)/if [8/9]", "head ItemBucket/a(World, EntityHuman, EnumHand)/block [11/14]", """
                            if (this.a(entityhuman, world, blockposition1, movingobjectpositionblock, movingobjectpositionblock.getDirection(), blockposition, itemstack, enumhand)) { // CraftBukkit // Paper - add enumHand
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
        source.insert("before ItemBucket/a(EntityHuman, World, BlockPosition, MovingObjectPositionBlock)", """
            // CraftBukkit start
        """);
        source.insert("head ItemBucket/a(EntityHuman, World, BlockPosition, MovingObjectPositionBlock)", """
                return a(entityhuman, world, blockposition, movingobjectpositionblock, null, null, null);
            }

            public boolean a(EntityHuman entityhuman, World world, BlockPosition blockposition, @Nullable MovingObjectPositionBlock movingobjectpositionblock, EnumDirection enumdirection, BlockPosition clicked, ItemStack itemstack) {
                // Paper start - add enumHand
                return a(entityhuman, world, blockposition, movingobjectpositionblock, enumdirection, clicked, itemstack, null);
            }

            public boolean a(EntityHuman entityhuman, World world, BlockPosition blockposition, @Nullable MovingObjectPositionBlock movingobjectpositionblock, EnumDirection enumdirection, BlockPosition clicked, ItemStack itemstack, EnumHand enumhand) {
                // Paper end
                // CraftBukkit end
        """);
        source.replace("ItemBucket/a(EntityHuman, World, BlockPosition, MovingObjectPositionBlock)/call shift", """
                        return movingobjectpositionblock == null ? false : this.a(entityhuman, world, movingobjectpositionblock.getBlockPosition().shift(movingobjectpositionblock.getDirection()), (MovingObjectPositionBlock) null, enumdirection, clicked, itemstack, enumhand); // CraftBukkit  // Paper - add enumhand
        """);
        source.insert("before ItemBucket/a(EntityHuman, World, BlockPosition, MovingObjectPositionBlock)/call isNether", """
                        // CraftBukkit start
                        if (entityhuman != null) {
                            PlayerBucketEmptyEvent event = CraftEventFactory.callPlayerBucketEmptyEvent(world, entityhuman, blockposition, clicked, enumdirection, itemstack, enumhand); // Paper - add enumHand
                            if (event.isCancelled()) {
                                ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutBlockChange(world, blockposition)); // SPIGOT-4238: needed when looking through entity
                                ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory(); // SPIGOT-4541
                                return false;
                            }
                        }
                        // CraftBukkit end
        """);
    }
}
