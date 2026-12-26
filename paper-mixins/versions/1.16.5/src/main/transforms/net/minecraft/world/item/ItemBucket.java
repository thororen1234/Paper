package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBucket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemBucket", """
        // CraftBukkit start
        import net.minecraft.network.protocol.game.PacketPlayOutBlockChange;
        import net.minecraft.server.level.WorldServer;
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
                                PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent((WorldServer) world, entityhuman, blockposition, blockposition, movingobjectpositionblock.getDirection(), itemstack, dummyFluid.a(), enumhand); // Paper - add enumhand

                                if (event.isCancelled()) {
                                    ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutBlockChange(world, blockposition)); // SPIGOT-5163 (see PlayerInteractManager)
                                    ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory(); // SPIGOT-4541
                                    return InteractionResultWrapper.fail(itemstack);
                                }
                                // CraftBukkit end
        """);
        source.replace("ItemBucket/a(World, EntityHuman, EnumHand)/itemstack1", """
                                    ItemStack itemstack1 = ItemLiquidUtil.a(itemstack, entityhuman, CraftItemStack.asNMSCopy(event.getItemStack())); // CraftBukkit
        """);
        source.replace("before ItemBucket/a(World, EntityHuman, EnumHand)/if [8/9]", "head ItemBucket/a(World, EntityHuman, EnumHand)/block [11/14]", """
                            if (this.a(entityhuman, world, blockposition2, movingobjectpositionblock1, movingobjectpositionblock1.getDirection(), blockposition, itemstack, enumhand)) { // CraftBukkit // Paper - add enumhand
        """);
        source.insert("head ItemBucket/a(ItemStack, EntityHuman)", """
                // Paper
                if (itemLeftInHandAfterPlayerBucketEmptyEvent != null) {
                    ItemStack itemInHand = itemLeftInHandAfterPlayerBucketEmptyEvent;
                    itemLeftInHandAfterPlayerBucketEmptyEvent = null;
                    return itemInHand;
                }
                // Paper
        """);
        source.insert("head ItemBucket/a(EntityHuman, World, BlockPosition, MovingObjectPositionBlock)", """
                // Paper start - add enumHand
                return a(entityhuman, world, blockposition, movingobjectpositionblock, null, null, null, null);
            }

            private ItemStack itemLeftInHandAfterPlayerBucketEmptyEvent = null; // Paper
            public boolean a(EntityHuman entityhuman, World world, BlockPosition blockposition, @Nullable MovingObjectPositionBlock movingobjectpositionblock, EnumDirection enumdirection, BlockPosition clicked, ItemStack itemstack, EnumHand enumhand) {
                // Paper end
                // CraftBukkit end
        """);
        source.insert("before ItemBucket/a(EntityHuman, World, BlockPosition, MovingObjectPositionBlock)/use flag1", """
                    // CraftBukkit start
                    if (flag1 && entityhuman != null) {
                        PlayerBucketEmptyEvent event = CraftEventFactory.callPlayerBucketEmptyEvent((WorldServer) world, entityhuman, blockposition, clicked, enumdirection, itemstack, enumhand); // Paper - add enumhand
                        if (event.isCancelled()) {
                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutBlockChange(world, blockposition)); // SPIGOT-4238: needed when looking through entity
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory(); // SPIGOT-4541
                            return false;
                        }
                        // Paper start
                        itemLeftInHandAfterPlayerBucketEmptyEvent = event.getItemStack().equals(CraftItemStack.asNewCraftStack(net.minecraft.world.item.Items.BUCKET)) ? null : CraftItemStack.asNMSCopy(event.getItemStack());
                        // Paper end
                    }
                    // CraftBukkit end
        """);
        source.replace("ItemBucket/a(EntityHuman, World, BlockPosition, MovingObjectPositionBlock)/call shift", """
                        return movingobjectpositionblock != null && this.a(entityhuman, world, movingobjectpositionblock.getBlockPosition().shift(movingobjectpositionblock.getDirection()), (MovingObjectPositionBlock) null, enumdirection, clicked, itemstack, enumhand); // CraftBukkit // Paper - add enumhand
        """);
    }
}
