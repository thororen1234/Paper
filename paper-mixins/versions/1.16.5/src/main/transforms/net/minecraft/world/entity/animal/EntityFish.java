package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityFish", """
        // CraftBukkit start
        import net.minecraft.network.protocol.game.PacketPlayOutEntityMetadata;
        import net.minecraft.network.protocol.game.PacketPlayOutSpawnEntityLiving;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.player.PlayerBucketFishEvent;
        // CraftBukkit end

        """);
        source.replace("after EntityFish/isTypeNotPersistent(double)/d0", "tail EntityFish/isTypeNotPersistent(double)", """
                return true; // CraftBukkit
        """);
        source.insert("tail EntityFish/setFromBucket(boolean)", """
                this.persistent = this.isPersistent(); // CraftBukkit - SPIGOT-4106 update persistence
        """);
        source.insert("after EntityFish/b(EntityHuman, EnumHand)/equal_to", """
                    // CraftBukkit start
                    ItemStack itemstack1 = this.eK();
                    this.k(itemstack1);

                    PlayerBucketFishEvent playerBucketFishEvent = CraftEventFactory.callPlayerFishBucketEvent(this, entityhuman, itemstack, itemstack1);
                    itemstack1 = CraftItemStack.asNMSCopy(playerBucketFishEvent.getFishBucket());
                    if (playerBucketFishEvent.isCancelled()) {
                        ((EntityPlayer) entityhuman).updateInventory(((EntityPlayer) entityhuman).activeContainer); // We need to update inventory to resync client's bucket
                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutSpawnEntityLiving(this)); // We need to play out these packets as the client assumes the fish is gone
                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutEntityMetadata(this.getId(), datawatcher, true)); // Need to send data such as the display name to client
                        return EnumInteractionResult.FAIL;
                    }
                    // CraftBukkit end
        """);
        source.replace("EntityFish/b(EntityHuman, EnumHand)/call eK", """
                    // ItemStack itemstack1 = this.eK(); // CraftBukkit - moved up
        """);
        source.replace("EntityFish/b(EntityHuman, EnumHand)/call k", """
                    // this.k(itemstack1); // CraftBukkit - moved up
        """);
    }
}
