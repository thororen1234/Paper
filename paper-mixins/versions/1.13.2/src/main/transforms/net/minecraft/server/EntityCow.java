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
        source.insert("after EntityCow/a(EntityHuman, EnumHand)/equal_to", """
                    // CraftBukkit start - Got milk?
                    org.bukkit.Location loc = this.getBukkitEntity().getLocation();
                    org.bukkit.event.player.PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(entityhuman, loc.getBlockX(), loc.getBlockY(), loc.getBlockZ(), null, itemstack, Items.MILK_BUCKET, enumhand); // Paper - add enumHand

                    if (event.isCancelled()) {
                        return false;
                    }

                    ItemStack result = CraftItemStack.asNMSCopy(event.getItemStack());
        """);
        source.replace("after EntityCow/a(EntityHuman, EnumHand)/call isEmpty", "after EntityCow/a(EntityHuman, EnumHand)/call drop", """
                        entityhuman.a(enumhand, result);
                    } else if (!entityhuman.inventory.pickup(result)) {
                        entityhuman.drop(result, false);
        """);
        source.insert("after EntityCow/a(EntityHuman, EnumHand)/if [2/2]", """
                    // CraftBukkit end
        """);
        source.replace("head EntityCow/createChild(EntityAgeable)", "tail EntityCow/createChild(EntityAgeable)", """
                return EntityTypes.COW.create(world); // Paper
        """);
    }
}
