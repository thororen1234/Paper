package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFireworks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.15.2 {
            "after ItemFireworks/a(ItemActionContext)/plus",
            //?} else {
            /*"after ItemFireworks/a(ItemActionContext)/entityfireworks",
            *///?}
            """
                    entityfireworks.spawningEntity = itemactioncontext.getEntity().getUniqueID(); // Paper
        """);
        source.replace("before ItemFireworks/a(World, EntityHuman, EnumHand)/call addEntity", "after ItemFireworks/a(World, EntityHuman, EnumHand)/int_literal", """
                        // Paper start
                        final EntityFireworks entityfireworks = new EntityFireworks(world, itemstack, entityhuman);
                        entityfireworks.spawningEntity = entityhuman.getUniqueID();
                        // Paper start
                        com.destroystokyo.paper.event.player.PlayerElytraBoostEvent event = new com.destroystokyo.paper.event.player.PlayerElytraBoostEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Firework) entityfireworks.getBukkitEntity());
                        if (event.callEvent() && world.addEntity(entityfireworks)) {
                            if (event.shouldConsume() && !entityhuman.abilities.canInstantlyBuild) {
                                itemstack.subtract(1);
                            } else ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        } else if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
        """);
        source.insert("after ItemFireworks/a(World, EntityHuman, EnumHand)/if [3/3]", """
                        // Paper end
        """);
    }
}
