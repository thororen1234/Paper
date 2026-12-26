package io.papermc.paper.transforms.net.minecraft.world.entity.monster.cubemob;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SulfurCube implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SulfurCube/tickFuse()/call dropLeash", "after SulfurCube/tickFuse()/access dead", """
                        // Paper start - Fire events for SulfurCube explosions
                        Runnable afterEvent = () -> {
                            if (this.isLeashed()) {
                                final org.bukkit.event.entity.EntityUnleashEvent unleashEvent = new org.bukkit.event.entity.EntityUnleashEvent(this.getBukkitEntity(), org.bukkit.event.entity.EntityUnleashEvent.UnleashReason.LEASHED_GONE, true);
                                unleashEvent.callEvent();
                                if (unleashEvent.isDropLeash()) {
                                    this.dropLeash();
                                } else {
                                    this.removeLeash();
                                }
                            }
                            this.dead = true;
                        };
                        // Paper end - Fire events for SulfurCube explosions
        """);
        source.insert("before SulfurCube/tickFuse()/call explode", """
                                // Paper start - Fire events for SulfurCube explosions
                                final org.bukkit.event.entity.ExplosionPrimeEvent primeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callExplosionPrimeEvent(this, this.explosionData.get().power(), this.explosionData.get().causesFire());
                                if (primeEvent.isCancelled()) {
                                    this.setFuse(PrimedTnt.NO_FUSE);
                                    this.entityData.set(MAX_FUSE, PrimedTnt.NO_FUSE);
                                    this.setPermanentlyInvulnerable(false);
                                    return;
                                }
                                afterEvent.run();
                                // Paper end - Fire events for SulfurCube explosions
        """);
        source.replace("before SulfurCube/tickFuse()/call power", "after SulfurCube/tickFuse()/call causesFire", """
                                    primeEvent.getRadius(), // Paper - ExplosionPrimeEvent
                                    primeEvent.getFire(), // Paper - ExplosionPrimeEvent
        """);
        source.insert("after SulfurCube/tickFuse()/call explode", """
                                // Paper start - moved from above
                            } else {
                                afterEvent.run();
                                // Paper end - moved from above
        """);
        source.replace("SulfurCube/tickFuse()/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.EXPLODE); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("after SulfurCube/tickFuse()/if [3/5]", """
                // Paper start - properly reset fuse if explosion data was unset by game
                } else if (this.tickCount > 1 && this.isPrimed()) {
                    this.setFuse(PrimedTnt.NO_FUSE);
                    this.entityData.set(MAX_FUSE, PrimedTnt.NO_FUSE);
                    this.setPermanentlyInvulnerable(false);
                // Paper end - properly reset fuse if explosion data was unset by game
        """);
        source.insert("before SulfurCube/primeTime(boolean)/call setPermanentlyInvulnerable", """
                    // Paper start - call EntityIgniteEvent
                    fuseTime = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityIgniteEvent(this, fuseTime);
                    if (fuseTime == PrimedTnt.NO_FUSE) {
                        return false;
                    }
                    // Paper end - call EntityIgniteEvent
        """);
        source.replace("SulfurCube/mobInteract(Player, InteractionHand)/call shear", """
                                // Paper start - call PlayerShearEntityEvent
                                java.util.List<ItemStack> drops = this.generateDefaultDrops(level, heldItem);
                                org.bukkit.event.player.PlayerShearEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerShearEntityEvent(player, this, heldItem, hand, drops);
                                if (event.isCancelled()) {
                                    return InteractionResult.PASS;
                                }
                                drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
                                this.shear(level, SoundSource.PLAYERS, heldItem, drops);
                                // Paper end - call PlayerShearEntityEvent
        """);
        source.replace("SulfurCube/mobInteract(Player, InteractionHand)/call equipItem", """
                            // Paper start - SulfurCubeSwallowItemEvent
                            org.bukkit.inventory.ItemStack craftSwallowedItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(this.getItemBySlot(EquipmentSlot.BODY));
                            org.bukkit.inventory.ItemStack craftHeldItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(heldItem);
                            io.papermc.paper.event.entity.SulfurCubeSwallowItemEvent event = new io.papermc.paper.event.entity.SulfurCubeSwallowItemEvent(
                                (org.bukkit.entity.SulfurCube) this.getBukkitEntity(), (org.bukkit.entity.Player) player.getBukkitEntity(), craftSwallowedItem, craftHeldItem
                            );
                            if (!event.callEvent()) {
                                if (player instanceof final ServerPlayer serverPlayer) serverPlayer.containerMenu.forceHeldSlot(hand);
                                return InteractionResult.PASS;
                            }
                            boolean result = craftHeldItem.equals(event.getNewItem());
                            boolean itWorked = this.equipItem(result ? heldItem : org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getNewItem())); // Paper - SulfurCubeSwallowItemEvent
                            // Paper end - SulfurCubeSwallowItemEvent
        """);
        source.replace("SulfurCube/mobInteract(Player, InteractionHand)/call consume [1/2]", """
                                if (result) heldItem.consume(1, player); // Paper - SulfurCubeSwallowItemEvent
        """);
        source.insert("before SulfurCube/mobInteract(Player, InteractionHand)/conditional_expression", """
                            if (player instanceof final ServerPlayer serverPlayer) serverPlayer.containerMenu.forceHeldSlot(hand); // Paper - SulfurCubeSwallowItemEvent

        """);
        if (source.version().equals("26.3")) {
            source.insert("before SulfurCube/equipItem(ItemStack)", """
                // Paper start - move out equip item checks
                public boolean canEquipItem(final ItemStack heldItem) {
                    if (this.isBaby()) return false;

                    final Item swallowedItem = this.getItemBySlot(EquipmentSlot.BODY).getItem();
                    if (heldItem.is(swallowedItem)) return false;

                    return true;
                }
                // Paper end - move out equip item checks

            """);
            source.replace("SulfurCube/equipItem(ItemStack)/if [1/6]", "        if (!canEquipItem(heldItem)) return false; // Paper - move out equip item checks\n");
            source.replace("before SulfurCube/equipItem(ItemStack)/call getItem", "after SulfurCube/equipItem(ItemStack)/if [3/6]", """
                        // Paper - move out equip item checks
            """);
        } else {
            source.insert("before SulfurCube/equipItem(ItemStack)", """
                // Paper start - move out equip item checks
                public boolean canEquipItem(final ItemStack heldItem) {
                    if (this.isBaby() || this.isPrimed()) return false;

                    final Item swallowedItem = this.getItemBySlot(EquipmentSlot.BODY).getItem();
                    if (heldItem.is(swallowedItem)) return false;

                    return true;
                }
                // Paper end - move out equip item checks

            """);
            source.replace("SulfurCube/equipItem(ItemStack)/call isBaby", "        if (this.canEquipItem(heldItem)) { // Paper - move out equip item checks\n");
            source.replace("before SulfurCube/equipItem(ItemStack)/call getItem", "after SulfurCube/equipItem(ItemStack)/if [3/6]", """
                            // Paper - move out equip item checks
            """);
        }
        source.replace("SulfurCube/applyContactDamage(Entity)/call sample", """
                        entity.hurtServer(serverLevel, new DamageSource(damage.damageType(), damageSource).eventEntityDamager(this).knownCause(org.bukkit.event.entity.EntityDamageEvent.DamageCause.CONTACT), damage.amount().sample(this.getRandom())); // Paper - add damager for EntityDamageEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("SulfurCube/shear(ServerLevel, SoundSource, ItemStack)/call getAverage", """
                    // Paper start - custom shear drops
                    this.shear(level, soundSource, tool, this.generateDefaultDrops(level, tool));
                }

                @Override
                public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack tool) {
            """);
            source.insert("before SulfurCube/shear(ServerLevel, SoundSource, ItemStack)/call setItemSlot", """
                    final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>(1);
                    drops.add(itemStackToShear);
                    return drops;
                }

                @Override
                public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool, final java.util.List<ItemStack> drops) {
                    // Paper end - custom shear drops
                    Vec3 equipmentSpawnOffset = this.getAttachments().getAverage(EntityAttachment.PASSENGER);
            """);
            source.replace("SulfurCube/shear(ServerLevel, SoundSource, ItemStack)/call spawnAtLocation", """
                    drops.forEach(drop -> this.spawnAtLocation(level, drop, equipmentSpawnOffset)); // Paper - custom shear drops
            """);
        } else {
            source.replace("before SulfurCube/shear(ServerLevel, SoundSource, ItemStack)/call getAverage", "after SulfurCube/shear(ServerLevel, SoundSource, ItemStack)/call spawnAtLocation", """
                    // Paper start - custom shear drops
                    this.shear(level, soundSource, tool, this.generateDefaultDrops(level, tool));
                }

                private void shearDrop(final ServerLevel level, final ItemStack drop, final Vec3 equipmentSpawnOffset) {
                    if (this.spawnAtLocation(level, drop, equipmentSpawnOffset) != null) {
            """);
            source.replace("SulfurCube/shear(ServerLevel, SoundSource, ItemStack)/access pickupTimer", "            this.pickupTimer = PICKUP_TIMER_DURATION;\n");
            source.insert("before SulfurCube/readyForShearing()", """
                @Override
                public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack tool) {
                    ItemStack itemStackToShear = this.getItemBySlot(EquipmentSlot.BODY);
                    final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>(1);
                    drops.add(itemStackToShear);
                    return drops;
                }

                @Override
                public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool, final java.util.List<ItemStack> drops) {
                    // Paper end - custom shear drops
                    Vec3 equipmentSpawnOffset = this.getAttachments().getAverage(EntityAttachment.PASSENGER);
                    this.setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY);
                    drops.forEach(drop -> this.shearDrop(level, drop, equipmentSpawnOffset)); // Paper - custom shear drops (see shearDrop for the logic used)
                }

            """);
        }
        source.insert("before SulfurCube/playerPush(Player)/call max", """
                        // Paper start - Add EntityCollideWithEntity Event
                        if (io.papermc.paper.event.entity.EntityCollideWithEntityEvent.getHandlerList().getRegisteredListeners().length != 0 &&
                            !new io.papermc.paper.event.entity.EntityCollideWithEntityEvent(this.getBukkitEntity(), pusher.getBukkitEntity()).callEvent()) return;
                        // Paper end - Add EntityCollideWithEntity Event
        """);
        source.replace("SulfurCube/knockback(double, double, double, DamageSource, float, boolean)/xd", """
            public void knockback(final double power, double xd, double zd, final DamageSource source, final float damage, final boolean comesFromEffect, @Nullable Entity attacker, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause eventCause) { // Paper - knockback events
        """);
        source.replace("SulfurCube/knockback(double, double, double, DamageSource, float, boolean)/access needsSync", """
                    // this.needsSync = true; // Paper - moved down
        """);
        if (source.version().equals("26.3")) {
            source.replace("SulfurCube/knockback(double, double, double, DamageSource, float, boolean)/call setDeltaMovement", """
                        // Paper start - knockback events
                        Vec3 targetMovement = new Vec3(
                            deltaMovement.x - horizontalKnockback.x, deltaMovement.y + verticalPower * 1.2, deltaMovement.z - horizontalKnockback.z
                        );
                        Vec3 knockback = targetMovement.subtract(deltaMovement);
                        io.papermc.paper.event.entity.EntityKnockbackEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityKnockbackEvent(this.getBukkitEntity(), attacker, attacker, eventCause, power, knockback);
                        if (!event.isCancelled()) {
                            this.needsSync = true;
                            this.setDeltaMovement(deltaMovement.add(event.getKnockback().getX(), event.getKnockback().getY(), event.getKnockback().getZ()));
                        }
                        // Paper end - knockback events
            """);
        } else {
            source.replace("SulfurCube/knockback(double, double, double, DamageSource, float, boolean)/call addDeltaMovement", """
                        // Paper start - knockback events
                        Vec3 targetMovement = new Vec3(
                            -horizontalKnockback.x, verticalPower * 1.2, -horizontalKnockback.z
                        );
                        io.papermc.paper.event.entity.EntityKnockbackEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityKnockbackEvent(this.getBukkitEntity(), attacker, attacker, eventCause, power, targetMovement);
                        if (!event.isCancelled()) {
                            this.needsSync = true;
                            this.addDeltaMovement(event.getKnockback().getX(), event.getKnockback().getY(), event.getKnockback().getZ());
                        }
                        // Paper end - knockback events
            """);
        }
        source.replace("SulfurCube/knockback(double, double, double, DamageSource, float, boolean)/call knockback", """
                    super.knockback(power, xd, zd, source, damage, comesFromEffect, attacker, eventCause); // Paper - knockback events
        """);
        source.replace("SulfurCube/SulfurCubeTemptGoal/navigateTowards(Player)/player", """
                protected void navigateTowards(final net.minecraft.world.entity.LivingEntity player) { // Paper
        """);
    }
}
