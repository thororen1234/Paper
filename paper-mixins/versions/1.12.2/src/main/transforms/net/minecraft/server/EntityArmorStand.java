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
            public boolean canTick = true; // Paper - armour stand ticking
        """);
        source.insert("tail EntityArmorStand/<init>(World)", """
                if (world != null) this.canTick = world.paperConfig.armorStandTick; // Paper - armour stand ticking
        """);
        source.insert("after EntityArmorStand/<init>(World, double, double, double)", """

            // CraftBukkit start - SPIGOT-3607, SPIGOT-3637
            @Override
            public float getBukkitYaw() {
                return this.yaw;
            }
            // CraftBukkit end
        """);
        source.insert("tail EntityArmorStand/b(NBTTagCompound)", """
                nbttagcompound.setBoolean("Paper.CanTick", this.canTick); // Paper - persist no tick setting
        """);
        source.insert("after EntityArmorStand/a(NBTTagCompound)/call isNoGravity", """
                // Paper - persist no tick
                if (nbttagcompound.hasKey("Paper.CanTick")) {
                    this.canTick = nbttagcompound.getBoolean("Paper.CanTick");
                }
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
                        this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call F", "after EntityArmorStand/damageEntity(DamageSource, float)/call die [2/5]", """
                            this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call D [1/2]", "after EntityArmorStand/damageEntity(DamageSource, float)/call die [4/5]", """
                                    this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call D [2/2]", "tail EntityArmorStand/damageEntity(DamageSource, float)/block [18/20]", """
                                        this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("after EntityArmorStand/a(float)/call F", "after EntityArmorStand/a(float)/call die", """
                    this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("head EntityArmorStand/E()", "after EntityArmorStand/E()/call a", """
                drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(new ItemStack(Items.ARMOR_STAND))); // CraftBukkit - add to drops
        """);
        source.replace("head EntityArmorStand/F()/block [3/5]", "after EntityArmorStand/F()/call a [1/2]", """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack)); // CraftBukkit - add to drops
        """);
        source.replace("head EntityArmorStand/F()/block [5/5]", "after EntityArmorStand/F()/call a [2/2]", """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack)); // CraftBukkit - add to drops
        """);
        source.insert("head EntityArmorStand/B_()", """
                if (!this.canTick) return;// Paper
        """);
        source.insert("head EntityArmorStand/killEntity()", """
                org.bukkit.event.entity.EntityDeathEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(this, drops); // CraftBukkit - call event // Paper - make cancellable
                if (event.isCancelled()) return; // Paper - make cancellable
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
