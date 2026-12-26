package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.arrow;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractArrow/<init>(EntityType<? extends AbstractArrow>, double, double, double, Level, ItemStack, ItemStack)/call this", """
                // CraftBukkit start - handle the owner before the rest of things
                this(type, x, y, z, level, pickupItemStack, firedFromWeapon, null);
            }

            protected AbstractArrow(EntityType<? extends AbstractArrow> type, double x, double y, double z, Level level, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon, @Nullable LivingEntity ownerEntity) {
        """);
        source.insert("after AbstractArrow/<init>(EntityType<? extends AbstractArrow>, double, double, double, Level, ItemStack, ItemStack)/call this", """
                this.setOwner(ownerEntity);
                // CraftBukkit end
        """);
        source.replace("before AbstractArrow/<init>(EntityType<? extends AbstractArrow>, LivingEntity, Level, ItemStack, ItemStack)/call this", "after AbstractArrow/<init>(EntityType<? extends AbstractArrow>, LivingEntity, Level, ItemStack, ItemStack)/call setOwner", """
                this(type, mob.getX(), mob.getEyeY() - 0.1F, mob.getZ(), level, pickupItemStack, firedFromWeapon, mob); // CraftBukkit
                // this.setOwner(mob); // SPIGOT-7744 - Moved to the above constructor
        """);
        source.replace("AbstractArrow/lerpMotion(Vec3)/access life", """
                // Paper start - Fix loophole for arrow immunity
                if (!this.level().paperConfig().entities.spawning.maxArrowDespawnInvulnerability.enabled()) {
                    this.life = 0;
                }
                // Paper end - Fix loophole for arrow immunity
        """);
        source.insert("before AbstractArrow/tick()/use this [23/41]", """
                    // Paper start - tick life regardless after X seconds
                    final io.papermc.paper.configuration.type.number.IntOr.Disabled maxArrowDespawnInvulnerability = this.level().paperConfig().entities.spawning.maxArrowDespawnInvulnerability;
                    if (maxArrowDespawnInvulnerability.enabled() && this.tickCount > maxArrowDespawnInvulnerability.intValue()) this.tickDespawn();
                    // Paper end - tick life regardless after X seconds
        """);
        source.replace("AbstractArrow/stepMoveAndHit(BlockHitResult)/call hitTargetOrDeflectSelf", """
                            this.preHitTargetOrDeflectSelf(blockHitResult); // CraftBukkit - projectile hit event
        """);
        source.replace("AbstractArrow/hitTargetsOrDeflectSelf(Collection<EntityHitResult>)/call hitTargetOrDeflectSelf", """
                    ProjectileDeflection deflection = this.preHitTargetOrDeflectSelf(e); // CraftBukkit - projectile hit event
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
        source.replace("AbstractArrow/shouldFall()/call level", """
                return this.isInGround() && this.level().noCollision(new AABB(this.position(), this.position()).inflate(0.06)); // Paper - getAttachedBlocks api; diff on change
        """);
        source.replace("AbstractArrow/startFalling()/access life", """
                // Paper start - Fix loophole for arrow immunity
                if (!this.level().paperConfig().entities.spawning.maxArrowDespawnInvulnerability.enabled()) {
                    this.life = 0;
                }
                // Paper end - Fix loophole for arrow immunity
        """);
        if (source.version().equals("26.3")) {
            source.replace("before AbstractArrow/tickDespawn()/greater_than_equal", "after AbstractArrow/tickDespawn()/call discard", """
                    if (this.life >= (this.pickup == Pickup.CREATIVE_ONLY ? this.level().paperConfig().entities.spawning.creativeArrowDespawnRate.value() : (this.pickup == Pickup.DISALLOWED ? this.level().paperConfig().entities.spawning.nonPlayerArrowDespawnRate.value() : ((this instanceof ThrownTrident) ? this.level().spigotConfig.tridentDespawnRate : this.level().spigotConfig.arrowDespawnRate)))) { // Spigot // Paper - Configurable non-player arrow despawn rate; TODO: Extract this to init?
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
            """);
        } else {
            source.replace("before AbstractArrow/tickDespawn()/greater_than_equal", "after AbstractArrow/tickDespawn()/call discard", """
                    if (this.life >= (this.pickup == Pickup.CREATIVE_ONLY ? this.level().paperConfig().entities.spawning.creativeArrowDespawnRate.value() : (this.pickup == Pickup.DISALLOWED ? this.level().paperConfig().entities.spawning.nonPlayerArrowDespawnRate.value() : ((this instanceof ThrownTrident) ? this.level().paperConfig().entities.spawning.tridentDespawnRate.or(this.level().paperConfig().entities.spawning.arrowDespawnRate) : this.level().paperConfig().entities.spawning.arrowDespawnRate)))) { // Spigot // Paper - Configurable non-player arrow despawn rate; TODO: Extract this to init?
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
            """);
        }
        source.replace("AbstractArrow/push(double, double, double)/xa", """
            public void push(final double xa, final double ya, final double za, final @Nullable Entity pushingEntity) { // Paper - add push source entity param
        """);
        source.replace("AbstractArrow/push(double, double, double)/call push", """
                    super.push(xa, ya, za, pushingEntity); // Paper - add push source entity param
        """);
        source.replace("AbstractArrow/onHitEntity(EntityHitResult)/call discard [1/3]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before AbstractArrow/onHitEntity(EntityHitResult)/call getRemainingFireTicks", """
                if (this.isCritArrow()) damageSource = damageSource.critical(); // Paper - add critical damage API
        """);
        source.replace("AbstractArrow/onHitEntity(EntityHitResult)/call igniteForSeconds", """
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityCombustByEntityEvent combustEvent = new org.bukkit.event.entity.EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 5.0F);
                    if (combustEvent.callEvent()) {
                        entity.igniteForSeconds(combustEvent.getDuration(), false);
                    }
                    // CraftBukkit end
        """);
        source.replace("AbstractArrow/onHitEntity(EntityHitResult)/call discard [2/3]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("AbstractArrow/onHitEntity(EntityHitResult)/call discard [3/3]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("AbstractArrow/doKnockback(LivingEntity, DamageSource)/call push", """
                        mob.push(movement.x, 0.1, movement.z, this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.replace("AbstractArrow/readAdditionalSaveData(ValueInput)/call getDoubleOr", """
                this.baseDamage = input.getDoubleOr("damage", this instanceof ThrownTrident ? net.minecraft.world.item.TridentItem.BASE_DAMAGE : 2.0); // Paper - Allow trident custom damage
        """);
        source.insert("before AbstractArrow/setOwner(Entity)/call setOwner", """
                // Paper start - Fix PickupStatus getting reset
                this.setOwner(owner, true);
            }

            public void setOwner(final @Nullable Entity owner, final boolean resetPickup) {
                // Paper end - Fix PickupStatus getting reset
        """);
        source.insert("after AbstractArrow/setOwner(Entity)/call setOwner", "        if (!resetPickup) return; // Paper - Fix PickupStatus getting reset\n");
        source.replace("AbstractArrow/playerTouch(Player)/call tryPickup", """
                    // CraftBukkit start
                    ItemStack pickupItem = this.getPickupItem();
                    if (this.pickup == Pickup.ALLOWED && !pickupItem.isEmpty() && player.getInventory().canHold(pickupItem) > 0) {
                        net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), pickupItem);
                        org.bukkit.event.player.PlayerPickupArrowEvent event = new org.bukkit.event.player.PlayerPickupArrowEvent((org.bukkit.entity.Player) player.getBukkitEntity(), (org.bukkit.entity.Item) item.getBukkitEntity(), (org.bukkit.entity.AbstractArrow) this.getBukkitEntity());
                        // event.setCancelled(!player.canPickUpLoot()); TODO
                        if (!event.callEvent()) {
                            return;
                        }
                        pickupItem = item.getItem();
                    }
                    if (this.tryPickup(player, pickupItem)) {
                        // CraftBukkit end
        """);
        source.replace("AbstractArrow/playerTouch(Player)/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("AbstractArrow/tryPickup(Player)/player", """
            protected boolean tryPickup(final Player player, final ItemStack pickupItem) { // Paper - pass custom pickup item
        """);
        source.replace("AbstractArrow/tryPickup(Player)/call add", """
                    case ALLOWED -> player.getInventory().add(pickupItem); // Paper - pass custom pickup item
        """);
    }
}
