package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemTrident implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemTrident/a(ItemStack, World, EntityLiving, int)/call damage", """
                                // CraftBukkit - moved down
                                /*
        """);
        source.insert("after ItemTrident/a(ItemStack, World, EntityLiving, int)/call damage", """
                                */
        """);
        source.replace("ItemTrident/a(ItemStack, World, EntityLiving, int)/call addEntity", """
                                    // CraftBukkit start
                                    if (!world.addEntity(entitythrowntrident)) {
                                        if (entityhuman instanceof net.minecraft.server.level.EntityPlayer) {
                                            ((net.minecraft.server.level.EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                                        }
                                        return;
                                    }

                                    itemstack.damage(1, entityhuman, (entityhuman1) -> {
                                        entityhuman1.broadcastItemBreak(entityliving.getRaisedHand());
                                    });
                                    entitythrowntrident.trident = itemstack.cloneItemStack(); // SPIGOT-4511 update since damage call moved
                                    // CraftBukkit end

        """);
        source.insert("after ItemTrident/a(ItemStack, World, EntityLiving, int)/if [7/10]", """
                                    // CraftBukkit start - SPIGOT-5458 also need in this branch :(
                                } else {
                                    itemstack.damage(1, entityhuman, (entityhuman1) -> {
                                        entityhuman1.broadcastItemBreak(entityliving.getRaisedHand());
                                    });
                                    // CraftBukkkit end
        """);
        source.insert("before ItemTrident/a(ItemStack, World, EntityLiving, int)/f", """
                                // CraftBukkit start
                                org.bukkit.event.player.PlayerRiptideEvent event = new org.bukkit.event.player.PlayerRiptideEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack));
                                event.getPlayer().getServer().getPluginManager().callEvent(event);
                                // CraftBukkit end
        """);
    }
}
