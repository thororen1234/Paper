package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        // CraftBukkit end
        """);
        source.replace("after EntityCow/a(EntityHuman)/call isBaby", "after EntityCow/a(EntityHuman)/call drop", """
                    // CraftBukkit start - Got milk?
                    org.bukkit.Location loc = this.getBukkitEntity().getLocation();
                    org.bukkit.event.player.PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(entityhuman, loc.getBlockX(), loc.getBlockY(), loc.getBlockZ(), null, itemstack, Items.MILK_BUCKET);

                    if (event.isCancelled()) {
                        return false;
        """);
        source.insert("after EntityCow/a(EntityHuman)/if [2/2]", """

                    ItemStack result = CraftItemStack.asNMSCopy(event.getItemStack());
                    if (--itemstack.count <= 0) {
                        entityhuman.inventory.setItem(entityhuman.inventory.itemInHandIndex, result);
                    } else if (!entityhuman.inventory.pickup(result)) {
                        entityhuman.drop(result, false);
                    }
                    // CraftBukkit end
        """);
    }
}
