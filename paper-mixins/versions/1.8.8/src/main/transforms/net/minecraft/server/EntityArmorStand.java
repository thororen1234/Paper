package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArmorStand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import org.bukkit.inventory.EquipmentSlot;
        import org.bukkit.craftbukkit.CraftEquipmentSlot;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.ArmorStand;
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
        // CraftBukkit end
        """);
        source.insert("before EntityArmorStand/a(EntityHuman, int)/call getItemOf", """
                        // CraftBukkit start
                        org.bukkit.inventory.ItemStack armorStandItem = CraftItemStack.asCraftMirror(itemstack);
                        org.bukkit.inventory.ItemStack playerHeldItem = CraftItemStack.asCraftMirror(itemstack1);

                        Player player = (Player) entityhuman.getBukkitEntity();
                        ArmorStand self = (ArmorStand) this.getBukkitEntity();

                        EquipmentSlot slot = CraftEquipmentSlot.getSlot(i);
                        PlayerArmorStandManipulateEvent armorStandManipulateEvent = new PlayerArmorStandManipulateEvent(player,self,playerHeldItem,armorStandItem,slot);
                        this.world.getServer().getPluginManager().callEvent(armorStandManipulateEvent);

                        if (armorStandManipulateEvent.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end

        """);
        source.replace("head EntityArmorStand/damageEntity(DamageSource, float)", "after EntityArmorStand/damageEntity(DamageSource, float)/access isClientSide", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
        """);
        source.replace("EntityArmorStand/damageEntity(DamageSource, float)/access OUT_OF_WORLD", """
                }
                // CraftBukkit end
                if (this.world.isClientSide || this.dead) {
                    return false;
                } else if (DamageSource.OUT_OF_WORLD.equals(damagesource)) { // PaperSpigot
        """);
        source.replace("before EntityArmorStand/n(boolean)", "head EntityArmorStand/n(boolean)", """
            // PAIL
            public void n(boolean flag) { // CraftBukkit - public
        """);
        source.insert("before EntityArmorStand/s()", """
            // PAIL
        """);
    }
}
