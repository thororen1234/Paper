package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access state", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        // CraftBukkit end
        """);
        source.insert("after EntityCow/b(EntityHuman, EnumHand)/equal_to", """
                    // CraftBukkit start - Got milk?
                    org.bukkit.event.player.PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent((WorldServer) entityhuman.world, entityhuman, this.getChunkCoordinates(), this.getChunkCoordinates(), null, itemstack, Items.MILK_BUCKET, enumhand); // Paper - add enumHand

                    if (event.isCancelled()) {
                        return EnumInteractionResult.PASS;
                    }
                    // CraftBukkit end

        """);
        source.replace("EntityCow/b(EntityHuman, EnumHand)/itemstack1", """
                    ItemStack itemstack1 = ItemLiquidUtil.a(itemstack, entityhuman, CraftItemStack.asNMSCopy(event.getItemStack())); // CraftBukkit
        """);
    }
}
