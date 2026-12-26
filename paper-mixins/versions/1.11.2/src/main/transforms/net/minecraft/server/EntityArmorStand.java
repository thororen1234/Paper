package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArmorStand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.inventory.EquipmentSlot;
        import org.bukkit.craftbukkit.CraftEquipmentSlot;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.ArmorStand;
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
        // CraftBukkit end
        """);
        source.insert("after EntityArmorStand/rightLegPose", """
            public boolean canMove = true; // Paper
        """);
        source.insert("after EntityArmorStand/a(EntityHuman, EnumItemSlot, ItemStack, EnumHand)/itemstack2", """
                        // CraftBukkit start
                        org.bukkit.inventory.ItemStack armorStandItem = CraftItemStack.asCraftMirror(itemstack1);
                        org.bukkit.inventory.ItemStack playerHeldItem = CraftItemStack.asCraftMirror(itemstack);

                        Player player = (Player) entityhuman.getBukkitEntity();
                        ArmorStand self = (ArmorStand) this.getBukkitEntity();

                        EquipmentSlot slot = CraftEquipmentSlot.getSlot(enumitemslot);
                        PlayerArmorStandManipulateEvent armorStandManipulateEvent = new PlayerArmorStandManipulateEvent(player,self,playerHeldItem,armorStandItem,slot);
                        this.world.getServer().getPluginManager().callEvent(armorStandManipulateEvent);

                        if (armorStandManipulateEvent.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("head EntityArmorStand/damageEntity(DamageSource, float)", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/access OUT_OF_WORLD", "after EntityArmorStand/damageEntity(DamageSource, float)/call die [1/5]", """
                        this.Q(); // CraftBukkit - this.die() -> this.Q()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call G", "after EntityArmorStand/damageEntity(DamageSource, float)/call die [2/5]", """
                            this.Q(); // CraftBukkit - this.die() -> this.Q()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call D [1/2]", "after EntityArmorStand/damageEntity(DamageSource, float)/call die [4/5]", """
                                    this.Q(); // CraftBukkit - this.die() -> this.Q()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call D [2/2]", "tail EntityArmorStand/damageEntity(DamageSource, float)/block [18/20]", """
                                        this.Q(); // CraftBukkit - this.die() -> this.Q()
        """);
        source.replace("after EntityArmorStand/a(float)/call G", "after EntityArmorStand/a(float)/call die", """
                    this.Q(); // CraftBukkit - this.die() -> this.Q()
        """);
        source.replace("before EntityArmorStand/E()", "after EntityArmorStand/E()/call a", """
            private void E() { // PAIL: Rename dropLoot
                drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(new ItemStack(Items.ARMOR_STAND))); // CraftBukkit - add to drops
        """);
        source.replace("before EntityArmorStand/G()", "head EntityArmorStand/G()", """
            private void G() { // PAIL: Rename dropEquippedItems
        """);
        source.replace("head EntityArmorStand/G()/block [3/5]", "after EntityArmorStand/G()/call a [1/2]", """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack)); // CraftBukkit - add to drops
        """);
        source.replace("head EntityArmorStand/G()/block [5/5]", "after EntityArmorStand/G()/call a [2/2]", """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack)); // CraftBukkit - add to drops
        """);
        source.replace("before EntityArmorStand/Q()", "head EntityArmorStand/Q()", """
            public void Q() { // PAIL: Rename killEntity (super)
                org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(this, drops); // CraftBukkit - call event
        """);
        source.insert("tail EntityArmorStand", """

            // Paper start
            @Override
            public void move(EnumMoveType moveType, double x, double y, double z) {
                if (this.canMove) {
                    super.move(moveType, x, y, z);
                }
            }

            @Override
            public boolean canBreatheUnderwater() { // Skips a bit of damage handling code, probably a micro-optimization
                return true;
            }
            // Paper end
        """);
    }
}
