package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFireworks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access core", """
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("after ItemFireworks/a(ItemActionContext)/plus", """
                    entityfireworks.spawningEntity = itemactioncontext.getEntity().getUniqueID(); // Paper
        """);
        source.replace("before ItemFireworks/a(ItemActionContext)/call addEntity", "after ItemFireworks/a(ItemActionContext)/int_literal", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) itemactioncontext.getEntity().getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Firework) entityfireworks.getBukkitEntity());
                    if (!event.callEvent() || !world.addEntity(entityfireworks)) return EnumInteractionResult.PASS;
                    if (event.shouldConsume() && !itemactioncontext.getEntity().abilities.canInstantlyBuild) itemstack.subtract(1);
                    else if (itemactioncontext.getEntity() instanceof EntityPlayer) ((EntityPlayer) itemactioncontext.getEntity()).getBukkitEntity().updateInventory();
                    // Paper end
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
