package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Player", """
        import net.minecraft.world.entity.item.ItemEntity;
        """);
        source.replace("AbstractArrow/life", """
            public int life; // Paper - private -> public
        """);
        source.replace("AbstractArrow/soundEvent", """
            public SoundEvent soundEvent = this.getDefaultHitGroundSoundEvent(); // Paper - private -> public
        """);
        source.replace("AbstractArrow/pickupItemStack", """
            public ItemStack pickupItemStack = this.getDefaultPickupItem(); // Paper - private -> public
        """);
        source.replace("AbstractArrow/null_literal", """
            public ItemStack firedFromWeapon = null; // Paper - private -> public
        """);
        source.insert("before AbstractArrow/<init>(EntityType<? extends AbstractArrow>, double, double, double, Level, ItemStack, ItemStack)/call this", """
                // CraftBukkit start - handle the owner before the rest of things
                this(entityType, x, y, z, level, pickupItemStack, firedFromWeapon, null);
            }
            protected AbstractArrow(EntityType<? extends AbstractArrow> entityType, double x, double y, double z, Level level, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon, @Nullable LivingEntity ownerEntity) {
        """);
        source.insert("after AbstractArrow/<init>(EntityType<? extends AbstractArrow>, double, double, double, Level, ItemStack, ItemStack)/call this", """
                this.setOwner(ownerEntity);
                // CraftBukkit end
        """);
        source.replace("head AbstractArrow/<init>(EntityType<? extends AbstractArrow>, LivingEntity, Level, ItemStack, ItemStack)/block", "tail AbstractArrow/<init>(EntityType<? extends AbstractArrow>, LivingEntity, Level, ItemStack, ItemStack)", """
                this(entityType, owner.getX(), owner.getEyeY() - 0.1F, owner.getZ(), level, pickupItemStack, firedFromWeapon, owner); // CraftBukkit
                // this.setOwner(owner); // SPIGOT-7744 - Moved to the above constructor
        """);
        source.insert("head AbstractArrow/tick()/block [13/22]", """
                    if (this.tickCount > 200) this.tickDespawn(); // Paper - tick despawnCounter regardless after 10 seconds
        """);
        source.replace("after AbstractArrow/stepMoveAndHit(BlockHitResult)/access MISS", "after AbstractArrow/stepMoveAndHit(BlockHitResult)/use this [9/14]", """
                            this.preHitTargetOrDeflectSelf(hitResult); // CraftBukkit - projectile hit event
        """);
        source.replace("AbstractArrow/stepMoveAndHit(BlockHitResult)/projectileDeflection", """
                        ProjectileDeflection projectileDeflection = this.preHitTargetOrDeflectSelf(entityHitResult); // CraftBukkit - projectile hit event
        """);
        source.insert("before AbstractArrow/getDefaultGravity()", """
            // Paper start - Fix cancelling ProjectileHitEvent for piercing arrows
            @Override
            public ProjectileDeflection preHitTargetOrDeflectSelf(HitResult hitResult) {
                if (hitResult instanceof EntityHitResult entityHitResult && this.hitCancelled && this.getPierceLevel() > 0) {
                    if (this.piercingIgnoreEntityIds == null) {
                        this.piercingIgnoreEntityIds = new IntOpenHashSet(5);
                    }
                    this.piercingIgnoreEntityIds.add(entityHitResult.getEntity().getId());
                }
                return super.preHitTargetOrDeflectSelf(hitResult);
            }
            // Paper end - Fix cancelling ProjectileHitEvent for piercing arrows

        """);
        source.replace("before AbstractArrow/isInGround()", "after AbstractArrow/isInGround()/modifiers", """
            public boolean isInGround() { // Paper - protected -> public
        """);
        source.replace("before AbstractArrow/tickDespawn()/if", "after AbstractArrow/tickDespawn()/call discard", """
                if (this.life >= (this.pickup == Pickup.CREATIVE_ONLY ? this.level().paperConfig().entities.spawning.creativeArrowDespawnRate.value() : (this.pickup == Pickup.DISALLOWED ? this.level().paperConfig().entities.spawning.nonPlayerArrowDespawnRate.value() : ((this instanceof ThrownTrident) ? this.level().spigotConfig.tridentDespawnRate : this.level().spigotConfig.arrowDespawnRate)))) { // Spigot // Paper - Configurable non-player arrow despawn rate; TODO: Extract this to init?
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head AbstractArrow/push(double, double, double)", "after AbstractArrow/push(double, double, double)/x", """
            public void push(double x, double y, double z, @Nullable Entity pushingEntity) { // Paper - add push source entity param
        """);
        source.replace("AbstractArrow/push(double, double, double)/use x", """
                    super.push(x, y, z, pushingEntity); // Paper - add push source entity param
        """);
        source.replace("after AbstractArrow/onHitEntity(EntityHitResult)/call size", "after AbstractArrow/onHitEntity(EntityHitResult)/use this [13/38]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before AbstractArrow/onHitEntity(EntityHitResult)/flag", """
                if (this.isCritArrow()) damageSource = damageSource.critical(); // Paper - add critical damage API
        """);
        source.replace("AbstractArrow/onHitEntity(EntityHitResult)/call igniteForSeconds", """
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityCombustByEntityEvent combustEvent = new org.bukkit.event.entity.EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 5.0F);
                    org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);
                    if (!combustEvent.isCancelled()) {
                        entity.igniteForSeconds(combustEvent.getDuration(), false);
                    }
                    // CraftBukkit end
        """);
        source.replace("head AbstractArrow/onHitEntity(EntityHitResult)/block [20/23]", "tail AbstractArrow/onHitEntity(EntityHitResult)/block [20/23]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("before AbstractArrow/onHitEntity(EntityHitResult)/use this [38/38]", "tail AbstractArrow/onHitEntity(EntityHitResult)/block [22/23]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("AbstractArrow/doKnockback(LivingEntity, DamageSource)/access x", """
                        entity.push(vec3.x, 0.1, vec3.z, this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.replace("AbstractArrow/readAdditionalSaveData(CompoundTag)/call getString", """
                        .getOptional(ResourceLocation.tryParse(compound.getString("SoundEvent"))) // Paper - Validate resource location
        """);
        source.insert("head AbstractArrow/setOwner(Entity)/block", """
                // Paper start - Fix PickupStatus getting reset
                this.setOwner(entity, true);
            }

            public void setOwner(@Nullable Entity entity, boolean resetPickup) {
                // Paper end - Fix PickupStatus getting reset
        """);
        source.insert("after AbstractArrow/setOwner(Entity)/use super", """
                if (!resetPickup) return; // Paper - Fix PickupStatus getting reset
        """);
        source.replace("AbstractArrow/playerTouch(Player)/call tryPickup", """
                    // CraftBukkit start
                    ItemStack itemstack = this.getPickupItem();
                    if (this.pickup == Pickup.ALLOWED && !itemstack.isEmpty() && entity.getInventory().canHold(itemstack) > 0) {
                        ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), itemstack);
                        org.bukkit.event.player.PlayerPickupArrowEvent event = new org.bukkit.event.player.PlayerPickupArrowEvent((org.bukkit.entity.Player) entity.getBukkitEntity(), (org.bukkit.entity.Item) item.getBukkitEntity(), (org.bukkit.entity.AbstractArrow) this.getBukkitEntity());
                        // event.setCancelled(!entityhuman.canPickUpLoot); TODO
                        this.level().getCraftServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }
                        itemstack = item.getItem();
                    }

                    if ((this.pickup == AbstractArrow.Pickup.ALLOWED && entity.getInventory().add(itemstack)) || (this.pickup == AbstractArrow.Pickup.CREATIVE_ONLY && entity.getAbilities().instabuild)) {
                        // CraftBukkit end
        """);
        source.replace("AbstractArrow/playerTouch(Player)/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("before AbstractArrow/getPickupItem()", "after AbstractArrow/getPickupItem()/modifiers", """
            public ItemStack getPickupItem() { // Paper - protected -> public
        """);
        source.replace("before AbstractArrow/setPierceLevel(byte)", "after AbstractArrow/setPierceLevel(byte)/modifiers", """
            public void setPierceLevel(byte pierceLevel) { // Paper - private -> public
        """);
        source.insert("before AbstractArrow/setPickupItemStack(ItemStack)", """
            // Paper start
            public void setPickupItemStackPublic(final ItemStack pickupItemStack) {
                this.setPickupItemStack(pickupItemStack);
            }
            // Paper end

        """);
    }
}
