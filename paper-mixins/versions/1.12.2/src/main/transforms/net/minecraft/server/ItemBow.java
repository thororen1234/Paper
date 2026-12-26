package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.entity.EntityCombustEvent; // CraftBukkit
        """);
        source.replace("before ItemBow/a(EntityHuman)", "head ItemBow/a(EntityHuman)/block [2/6]", """
            private ItemStack a(EntityHuman entityhuman, ItemStack bow) { // Paper
                if (this.d(entityhuman, bow, entityhuman.b(EnumHand.OFF_HAND))) { // Paper
        """);
        source.replace("before ItemBow/a(EntityHuman)/if [2/3]", "head ItemBow/a(EntityHuman)/block [3/6]", """
                } else if (this.d(entityhuman, bow, entityhuman.b(EnumHand.MAIN_HAND))) { // Paper
        """);
        source.replace("before ItemBow/a(EntityHuman)/if [3/3]", "head ItemBow/a(EntityHuman)/block [6/6]", """
                        if (this.d(entityhuman, bow, itemstack)) { // Paper
        """);
        source.replace("before ItemBow/d(ItemStack)", "tail ItemBow/d(ItemStack)", """
            // Paper start
            protected boolean d(EntityHuman player, ItemStack bow, ItemStack itemstack) {
                return itemstack.getItem() instanceof ItemArrow && (
                        !(player instanceof EntityPlayer) ||
                        new com.destroystokyo.paper.event.player.PlayerReadyArrowEvent(
                                ((EntityPlayer) player).getBukkitEntity(),
                                CraftItemStack.asCraftMirror(bow),
                                CraftItemStack.asCraftMirror(itemstack)
                            ).callEvent());
                // Paper end
        """);
        source.replace("after ItemBow/a(ItemStack, World, EntityLiving, int)/flag", "after ItemBow/a(ItemStack, World, EntityLiving, int)/itemstack1", """
                    ItemStack itemstack1 = this.a(entityhuman, itemstack); // Paper
        """);
        source.insert("before ItemBow/a(ItemStack, World, EntityLiving, int)/access isClientSide", """
                            boolean consumeArrow = true; // Paper
        """);
        source.replace("ItemBow/a(ItemStack, World, EntityLiving, int)/call setOnFire", """
                                // CraftBukkit start - call EntityCombustEvent
                                EntityCombustEvent event = new EntityCombustEvent(entityarrow.getBukkitEntity(), 100);
                                entityarrow.world.getServer().getPluginManager().callEvent(event);

                                if (!event.isCancelled()) {
                                    entityarrow.setOnFire(event.getDuration());
                                }
                                // CraftBukkit end
                                }
                                // CraftBukkit start
                                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(entityhuman, itemstack, itemstack1, entityarrow, f); // Paper
                                if (event.isCancelled()) {
                                    event.getProjectile().remove();
                                    return;
        """);
        source.replace("after ItemBow/a(ItemStack, World, EntityLiving, int)/call damage", "before ItemBow/a(ItemStack, World, EntityLiving, int)/access fromPlayer", """
                                consumeArrow = event.getConsumeArrow(); // Paper
                                if (!consumeArrow || flag1 || (entityhuman.abilities.canInstantlyBuild && ((itemstack1.getItem() == Items.SPECTRAL_ARROW) || (itemstack1.getItem() == Items.TIPPED_ARROW)))) { // Paper - add !consumeArrow
        """);
        source.replace("ItemBow/a(ItemStack, World, EntityLiving, int)/call addEntity", """
                                if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                                    if (!world.addEntity(entityarrow)) {
                                        if (entityhuman instanceof EntityPlayer) {
                                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                                        }
                                        return;
                                    }
                                }
                                // CraftBukkit end
        """);
        source.replace("after ItemBow/a(ItemStack, World, EntityLiving, int)/divide", "before ItemBow/a(ItemStack, World, EntityLiving, int)/call subtract", """
                            if (!flag1 && !entityhuman.abilities.canInstantlyBuild && consumeArrow) { // Paper
        """);
        source.replace("ItemBow/a(World, EntityHuman, EnumHand)/flag", """
                boolean flag = !this.a(entityhuman, itemstack).isEmpty(); // Paper
        """);
    }
}
