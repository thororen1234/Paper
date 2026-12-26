package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Player implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("Player/enderChestInventory", """
                protected PlayerEnderChestContainer enderChestInventory = new PlayerEnderChestContainer(this); // CraftBukkit - add "this" to constructor
                // Paper start - Rework map holder tracking
                // maps this player is subscribed to (a holder of), and the subset of those in their inventory or equipment
                public final java.util.Set<net.minecraft.world.level.saveddata.maps.MapItemSavedData> subscribedMaps = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>();
                public final java.util.Set<net.minecraft.world.level.saveddata.maps.MapItemSavedData> inventoryMaps = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>();
                // Paper end - Rework map holder tracking
            """);
        } else {
            source.replace("Player/enderChestInventory", """
                protected PlayerEnderChestContainer enderChestInventory = new PlayerEnderChestContainer(this); // CraftBukkit - add "this" to constructor
                // Paper start - Rework map holder tracking
                // maps this player is subscribed to (a holder of), and the subset of those in their inventory or equipment
                public final java.util.Set<net.minecraft.world.level.saveddata.maps.MapItemSavedData> subscribedMaps = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>();
                public final java.util.Set<net.minecraft.world.level.saveddata.maps.MapItemSavedData> inventoryMaps = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>();
                // incremented each time the player's map updates are sent, map update rates are measured in it
                public int mapUpdateTick;
                // Paper end - Rework map holder tracking
            """);
        }
        source.insert("after Player/hurtDir", """
            public boolean affectsSpawning = true; // Paper - Affects Spawning API
            public net.kyori.adventure.util.TriState flyingFallDamage = net.kyori.adventure.util.TriState.NOT_SET; // Paper - flying fall damage

            // CraftBukkit start
            public boolean fauxSleeping;
            public int oldLevel = -1;

            @Override
            public org.bukkit.craftbukkit.entity.CraftHumanEntity getBukkitEntity() {
                return (org.bukkit.craftbukkit.entity.CraftHumanEntity) super.getBukkitEntity();
            }
            // CraftBukkit end
        """);
        source.insert("before Player/tick()/greater_than [2/3]", """
                    // Paper start - Add PlayerDeepSleepEvent
                    if (this.sleepCounter == SLEEP_DURATION) {
                        if (!new io.papermc.paper.event.player.PlayerDeepSleepEvent((org.bukkit.entity.Player) getBukkitEntity()).callEvent()) {
                            this.sleepCounter = Integer.MIN_VALUE;
                        }
                    }
                    // Paper end - Add PlayerDeepSleepEvent
        """);
        source.replace("Player/tick()/call resetAttackStrengthTicker", """
                        this.resetAttackStrengthTicker(); // Paper - diff on change (detectEquipmentUpdates override)
        """);
        source.replace("Player/turtleHelmetTick()/call addEffect", """
                this.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, false, true), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TURTLE_HELMET); // CraftBukkit
        """);
        source.insert("before Player/closeContainer()", """
            // Paper start - Inventory close reason; unused code, but to keep signatures aligned
            public void closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                this.closeContainer();
                this.containerMenu = this.inventoryMenu;
            }
            // Paper end - Inventory close reason
            // Paper start - special close for unloaded inventory
            public void closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                this.containerMenu = this.inventoryMenu;
            }
            // Paper end - special close for unloaded inventory

        """);
        source.replace("after Player/rideTick()/call stopRiding", "before Player/rideTick()/call rideTick", """
                    // CraftBukkit start - SPIGOT-7316: no longer passenger, dismount and return
                    if (!this.isPassenger()) {
                        this.setShiftKeyDown(false);
                        return;
                    }
                }
                {
                    // CraftBukkit end
        """);
        source.insert("before Player/aiStep()/call getYRot", """
                this.checkInventoryMaps(); // Paper - Rework map holder tracking - inventory and equipment have been ticked, maps that were not ticked have left the inventory
        """);
        if (source.version().equals("26.3")) {
            source.insert("before Player/tickRegeneration()", """
                // Paper start - Rework map holder tracking
                private void checkInventoryMaps() {
                    // checkStillInInventory must not modify inventoryMaps, this iterator does not detect concurrent modification
                    for (final java.util.Iterator<net.minecraft.world.level.saveddata.maps.MapItemSavedData> iterator = this.inventoryMaps.iterator(); iterator.hasNext();) {
                        if (!iterator.next().checkStillInInventory(this)) {
                            iterator.remove();
                        }
                    }
                }

                // For players whose tick is skipped (spectators touching unloaded chunks): keeps their markers and holders up to date
                // without a full inventory tick, which would also update held maps from the world
                public void tickInventoryMapsWithoutInventoryTick() {
                    if (this.inventoryMaps.isEmpty()) {
                        return;
                    }
                    for (int i = 0; i < this.inventory.getContainerSize(); i++) {
                        this.tickInventoryMap(this.inventory.getItem(i));
                    }
                    this.checkInventoryMaps();
                }

                private void tickInventoryMap(final ItemStack itemStack) {
                    if (itemStack.getItem() instanceof net.minecraft.world.item.MapItem) {
                        final net.minecraft.world.level.saveddata.maps.MapItemSavedData data = net.minecraft.world.item.MapItem.getSavedData(itemStack, this.level());
                        if (data != null) {
                            data.tickCarriedBy(this, itemStack);
                        }
                    }
                }
                // Paper end - Rework map holder tracking

            """);
        } else {
            source.insert("before Player/tickRegeneration()", """
                // Paper start - Rework map holder tracking
                private void checkInventoryMaps() {
                    final ItemStack carried = this.containerMenu.getCarried();
                    if (carried.getItem() instanceof net.minecraft.world.item.MapItem) {
                        final net.minecraft.world.level.saveddata.maps.MapItemSavedData data = net.minecraft.world.item.MapItem.getSavedData(carried, this.level());
                        if (data != null) {
                            data.tickOnCursor(this);
                        }
                    }
                    // checkStillInInventory must not modify inventoryMaps, this iterator does not detect concurrent modification
                    for (final java.util.Iterator<net.minecraft.world.level.saveddata.maps.MapItemSavedData> iterator = this.inventoryMaps.iterator(); iterator.hasNext();) {
                        if (!iterator.next().checkStillInInventory(this)) {
                            iterator.remove();
                        }
                    }
                }

                // For players whose tick is skipped (spectators touching unloaded chunks): keeps their markers and holders up to date
                // without a full inventory tick, which would also update held maps from the world
                public void tickInventoryMapsWithoutInventoryTick() {
                    if (this.inventoryMaps.isEmpty()) {
                        return;
                    }
                    for (int i = 0; i < this.inventory.getContainerSize(); i++) {
                        this.tickInventoryMap(this.inventory.getItem(i));
                    }
                    this.checkInventoryMaps();
                }

                private void tickInventoryMap(final ItemStack itemStack) {
                    if (itemStack.getItem() instanceof net.minecraft.world.item.MapItem) {
                        final net.minecraft.world.level.saveddata.maps.MapItemSavedData data = net.minecraft.world.item.MapItem.getSavedData(itemStack, this.level());
                        if (data != null) {
                            data.tickCarriedBy(this, itemStack);
                        }
                    }
                }
                // Paper end - Rework map holder tracking

            """);
        }
        source.replace("Player/hurtServer(ServerLevel, DamageSource, float)/call removeEntitiesOnShoulder", """
                // this.removeEntitiesOnShoulder(); // CraftBukkit - moved down
        """);
        source.replace("Player/hurtServer(ServerLevel, DamageSource, float)/float_literal [1/4]", """
                        return false; // CraftBukkit - damage = 0.0F -> return false
        """);
        if (source.version().equals("26.3")) {
            source.replace("Player/hurtServer(ServerLevel, DamageSource, float)/call hurtServer", """
                    // return damage != 0.0F && super.hurtServer(level, source, damage);
                    // CraftBukkit start - Don't filter out 0 damage
                    boolean damaged = super.hurtServer(level, source, damage);
                    if (damaged) {
                        this.removeEntitiesOnShoulder();
                    }
                    return damaged;
                    // CraftBukkit end
            """);
        } else {
            source.replace("Player/hurtServer(ServerLevel, DamageSource, float)/return [4/5]", """
                            // return false; // CraftBukkit - Don't filter out 0 damage
            """);
            source.replace("Player/hurtServer(ServerLevel, DamageSource, float)/call hurtServer", """
                    // CraftBukkit start - Don't filter out 0 damage
                    final boolean damaged = super.hurtServer(level, source, damage);
                    if (damaged) {
                        this.removeEntitiesOnShoulder();
                    }
                    // CraftBukkit end - Don't filter out 0 damage

                    return damaged; // CraftBukkit - Don't filter out 0 damage
            """);
        }
        source.replace("Player/blockUsingItem(ServerLevel, LivingEntity, DamageSource, float, boolean)/call disable", """
                    blocksAttacks.disable(level, this, secondsToDisableBlocking, itemBlockingWith, attacker); // Paper - Add PlayerShieldDisableEvent
        """);
        source.insert("before Player/hurtArmor(DamageSource, float)", """
            // CraftBukkit start - Change to check OTHER player's scoreboard team according to API
            @Override
            public boolean doTeamsAllowDamage(final Entity target) {
                // To summarize this method's logic, it's "Can parameter hurt this"
                org.bukkit.scoreboard.Team team;
                if (target instanceof ServerPlayer) {
                    ServerPlayer thatPlayer = (ServerPlayer) target;
                    team = thatPlayer.getBukkitEntity().getScoreboard().getPlayerTeam(thatPlayer.getBukkitEntity());
                    if (team == null || team.allowFriendlyFire()) {
                        return true;
                    }
                } else {
                    // This should never be called, but is implemented anyway
                    org.bukkit.OfflinePlayer thisPlayer = target.level().getCraftServer().getOfflinePlayer(target.getScoreboardName());
                    team = target.level().getCraftServer().getScoreboardManager().getMainScoreboard().getPlayerTeam(thisPlayer);
                    if (team == null || team.allowFriendlyFire()) {
                        return true;
                    }
                }

                if (this instanceof ServerPlayer) {
                    return !team.hasPlayer(((ServerPlayer) this).getBukkitEntity());
                }
                return !team.hasPlayer(this.level().getCraftServer().getOfflinePlayer(this.getScoreboardName()));
            }
            // CraftBukkit end

        """);
        source.replace("Player/actuallyHurt(ServerLevel, DamageSource, float)/dmg", """
            // CraftBukkit start
            protected boolean actuallyHurt(final ServerLevel level, final DamageSource source, float dmg, org.bukkit.event.entity.EntityDamageEvent event) { // void -> boolean
                if (true) {
                    return super.actuallyHurt(level, source, dmg, event);
                }
                // CraftBukkit end
        """);
        source.replace("Player/actuallyHurt(ServerLevel, DamageSource, float)/call getFoodExhaustion", """
                        this.causeFoodExhaustion(source.getFoodExhaustion(), org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.DAMAGED); // CraftBukkit - EntityExhaustionEvent
        """);
        source.insert("tail Player/actuallyHurt(ServerLevel, DamageSource, float)", "        return false; // CraftBukkit\n");
        source.replace("before Player/removeVehicle()/block", "after Player/removeVehicle()/call removeVehicle", """
            // Paper start - Force entity dismount during teleportation
            public void removeVehicle(boolean suppressCancellation) {
                super.removeVehicle(suppressCancellation);
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("Player/isImmobile()/call isImmobile", """
                return super.isImmobile() || this.isSleeping() || this.isRemoved() || !valid; // Paper - players who are dead or not in a world shouldn't move...
        """);
        source.replace("Player/attack(Entity)/call cannotAttack", """
                // Paper start - PlayerAttackEntityEvent
                boolean willAttack = !this.cannotAttack(entity); // Vanilla logic
                io.papermc.paper.event.player.PrePlayerAttackEntityEvent playerAttackEntityEvent = new io.papermc.paper.event.player.PrePlayerAttackEntityEvent(
                    (org.bukkit.entity.Player) this.getBukkitEntity(),
                    entity.getBukkitEntity(),
                    willAttack
                );

                if (playerAttackEntityEvent.callEvent() && willAttack) { // Logic moved to willAttack local variable.
                // Paper end - PlayerAttackEntityEvent
        """);
        source.replace("Player/attack(Entity)/call createAttackSource", """
                    DamageSource damageSource = this.createAttackSource(attackingItemStack); final DamageSource dmgSourceFinal = damageSource; // Paper - damage events
        """);
        source.replace("before Player/attack(Entity)/call onAttack", "after Player/attack(Entity)/call deflectProjectile", """
                    this.onAttack(entity); // Paper
                    final float dmgFinal = magicBoost; // Paper - damage events
                    if (!this.deflectProjectile(entity, () -> !org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(entity, dmgSourceFinal, dmgFinal, false))) {
        """);
        source.insert("after Player/attack(Entity)/call canCriticalAttack", """
                            criticalAttack = criticalAttack && !this.level().paperConfig().entities.behavior.disablePlayerCrits; // Paper - Toggleable player crits
        """);
        source.insert("before Player/attack(Entity)/float_literal [4/7]", """
                                damageSource = damageSource.critical(); // Paper - critical damage API
        """);
        if (source.version().equals("26.3")) {
            source.replace("Player/attack(Entity)/call causeFoodExhaustion", """
                                    this.causeFoodExhaustion(this.level().spigotConfig.combatExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.ATTACK); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
            """);
            source.replace("Player/playServerSideSound(SoundEvent)/call getX", """
                    sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), sound, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
            """);
        } else {
            source.replace("Player/attack(Entity)/call causeFoodExhaustion", """
                                    this.causeFoodExhaustion(this.level().paperConfig().hunger.combatExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.ATTACK); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
            """);
            source.replace("Player/playServerSideSound(SoundEvent)/call getX", """
                    sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), sound, this.getSoundSource()); // Paper - send while respecting visibility
            """);
        }
        source.replace("Player/deflectProjectile(Entity)/entity", """
            private boolean deflectProjectile(final Entity entity, final java.util.function.BooleanSupplier callEvent) { // Paper - damage events
        """);
        source.insert("before Player/deflectProjectile(Entity)/call of", "            && callEvent.getAsBoolean() // Paper - damage events\n");
        source.replace("Player/deflectProjectile(Entity)/call getX", """
                    this.makeSound(SoundEvents.PLAYER_ATTACK_NODAMAGE); // Paper - Use makeSound to avoid duplicating client-side sound for source player
        """);
        source.replace("Player/causeExtraKnockback(Entity, float, Vec3, DamageSource, float, boolean)/use damage", """
                            knockbackAmount, Mth.sin(this.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(this.getYRot() * Mth.DEG_TO_RAD), damageSource, damage, comesFromEffect, this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK // Paper - knockback events
        """);
        source.replace("Player/causeExtraKnockback(Entity, float, Vec3, DamageSource, float, boolean)/call push", """
                        entity.push(-Mth.sin(this.getYRot() * Mth.DEG_TO_RAD) * knockbackAmount, 0.1, Mth.cos(this.getYRot() * Mth.DEG_TO_RAD) * knockbackAmount, this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.insert("before Player/causeExtraKnockback(Entity, float, Vec3, DamageSource, float, boolean)/call setSprinting", """
                    // Paper start - Configurable sprint interruption on attack
                    if (!this.level().paperConfig().misc.disableSprintInterruptionOnAttack) {
        """);
        source.insert("after Player/causeExtraKnockback(Entity, float, Vec3, DamageSource, float, boolean)/call setSprinting", """
                    }
                    // Paper end - Configurable sprint interruption on attack
        """);
        if (source.version().equals("26.3")) {
            source.insert("before Player/causeExtraKnockback(Entity, float, Vec3, DamageSource, float, boolean)/call send", """
                        // CraftBukkit start - Add Velocity Event
                        boolean cancelled = false;
                        org.bukkit.entity.Player player = (org.bukkit.entity.Player) entity.getBukkitEntity();
                        org.bukkit.util.Vector velocity = org.bukkit.craftbukkit.util.CraftVector.toBukkit(oldMovement);

                        org.bukkit.event.player.PlayerVelocityEvent event = new org.bukkit.event.player.PlayerVelocityEvent(player, velocity.clone());
                        this.level().getCraftServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            cancelled = true;
                        } else if (!velocity.equals(event.getVelocity())) {
                            player.setVelocity(event.getVelocity());
                        }

                        if (!cancelled) {
            """);
            source.insert("after Player/causeExtraKnockback(Entity, float, Vec3, DamageSource, float, boolean)/use oldMovement", """
                        }
                        // CraftBukkit end
            """);
        } else {
            source.insert("before Player/causeExtraKnockback(Entity, float, Vec3, DamageSource, float, boolean)/call send", """
                        // CraftBukkit start - Add Velocity Event
                        boolean cancelled = false;
                        if (entity instanceof final ServerPlayer directHitPlayer) {
                            org.bukkit.entity.Player player = directHitPlayer.getBukkitEntity();
                            org.bukkit.util.Vector velocity = org.bukkit.craftbukkit.util.CraftVector.toBukkit(oldMovement);

                            org.bukkit.event.player.PlayerVelocityEvent event = new org.bukkit.event.player.PlayerVelocityEvent(player, velocity.clone());
                            this.level().getCraftServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                cancelled = true;
                            } else if (!velocity.equals(event.getVelocity())) {
                                player.setVelocity(event.getVelocity());
                            }
                        }

                        if (!cancelled) {
                        // CraftBukkit end - Add Velocity Event
            """);
            source.insert("after Player/causeExtraKnockback(Entity, float, Vec3, DamageSource, float, boolean)/use oldMovement", """
                        } // CraftBukkit - Velocity event
            """);
        }
        source.replace("Player/doSweepAttack(Entity, float, DamageSource, float)/call hurtServer", """
                            // Paper start - Only apply knockback if the event is not canceled
                            nearby.lastDamageCancelled = false;
                            if (nearby.hurtServer(serverLevel, damageSource.knownCause(org.bukkit.event.entity.EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK), enchantedDamage) && !nearby.lastDamageCancelled) {
                                // Paper end - Only apply knockback if the event is not canceled
        """);
        source.replace("Player/doSweepAttack(Entity, float, DamageSource, float)/call sin [1/2]", """
                                    0.4F, Mth.sin(this.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(this.getYRot() * Mth.DEG_TO_RAD), damageSource, enchantedDamage, this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.SWEEP_ATTACK // Paper - knockback events
        """);
        source.replace("Player/stabAttack(EquipmentSlot, Entity, float, boolean, boolean, boolean)/call cannotAttack", """
                // Paper start - PlayerAttackEntityEvent
                boolean cannotAttack = this.cannotAttack(target); // Vanilla logic
                io.papermc.paper.event.player.PrePlayerAttackEntityEvent playerAttackEntityEvent = new io.papermc.paper.event.player.PrePlayerAttackEntityEvent(
                    (org.bukkit.entity.Player) this.getBukkitEntity(),
                    target.getBukkitEntity(),
                    !cannotAttack
                );

                if (!playerAttackEntityEvent.callEvent() || cannotAttack) { // Logic moved to cannotAttack local variable.
                // Paper end - PlayerAttackEntityEvent
        """);
        source.replace("Player/stabAttack(EquipmentSlot, Entity, float, boolean, boolean, boolean)/call deflectProjectile", """
                final float dmgFinal = magicBoost; // Paper - damage events
                if (dealsKnockback && this.deflectProjectile(target, () -> !org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(target, damageSource, dmgFinal, false))) { // Paper - damage events
        """);
        if (source.version().equals("26.3")) {
            source.replace("Player/stabAttack(EquipmentSlot, Entity, float, boolean, boolean, boolean)/call causeFoodExhaustion", """
                    this.causeFoodExhaustion(this.level().spigotConfig.combatExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.ATTACK); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
            """);
        } else {
            source.replace("Player/stabAttack(EquipmentSlot, Entity, float, boolean, boolean, boolean)/call causeFoodExhaustion", """
                    this.causeFoodExhaustion(this.level().paperConfig().hunger.combatExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.ATTACK); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
            """);
        }
        source.replace("before Player/remove(Entity.RemovalReason)/reason", "after Player/remove(Entity.RemovalReason)/call remove", """
            public void remove(final Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.@Nullable Cause eventCause) { // CraftBukkit - add Bukkit remove cause
                super.remove(reason, eventCause); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before Player/startSleepInBed(AbstractBedBlock, BlockState, BedRule, BlockPos)/call startSleeping", """
                // CraftBukkit start
                return this.startSleepInBed(bedBlock, bedBlockState, rule, pos, false);
            }

            public Either<Player.BedSleepingProblem, Unit> startSleepInBed(
                final AbstractBedBlock bedBlock, final BlockState bedBlockState, final BedRule rule, final BlockPos pos, final boolean force // Paper - add force
            ) {
                // CraftBukkit end
        """);
        source.replace("Player/causeFallDamage(double, float, DamageSource)/access mayfly", """
                if (this.abilities.mayfly && !this.flyingFallDamage.toBooleanOrElse(false)) { // Paper - flying fall damage
        """);
        source.insert("before Player/startFallFlying()/call setSharedFlag", """
                // CraftBukkit start
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callToggleGlideEvent(this, true).isCancelled()) {
        """);
        source.insert("after Player/startFallFlying()/call setSharedFlag", """
                } else {
                    // SPIGOT-5542: must toggle like below
                    this.setSharedFlag(Entity.FLAG_FALL_FLYING, true);
                    this.setSharedFlag(Entity.FLAG_FALL_FLYING, false);
                }
                // CraftBukkit end
        """);
        source.replace("Player/giveExperienceLevels(int)/call getX", """
                    Player.sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_LEVELUP, this.getSoundSource(), vol * 0.75F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("before Player/getXpNeededForNextLevel()/block [3/3]", "before Player/getXpNeededForNextLevel()/conditional_expression", """
                } else { // Paper - diff on change; calculateTotalExperiencePoints
        """);
        if (source.version().equals("26.3")) {
            source.insert("before Player/causeFoodExhaustion(float)", """
                // Paper start - send while respecting visibility
                private static void sendSoundEffect(Player fromEntity, double x, double y, double z, SoundEvent soundEffect, SoundSource soundCategory, float volume, float pitch) {
                    fromEntity.level().playSound(fromEntity, x, y, z, soundEffect, soundCategory, volume, pitch); // This will not send the effect to the entity itself
                    if (fromEntity instanceof ServerPlayer serverPlayer) {
                        serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundEffect), soundCategory, x, y, z, volume, pitch, fromEntity.random.nextLong()));
                    }
                }
                // Paper end - send while respecting visibility

            """);
        } else {
            source.insert("before Player/causeFoodExhaustion(float)", """
                // Paper start - send while respecting visibility
                private static void sendSoundEffect(Player fromEntity, double x, double y, double z, SoundEvent soundEffect, SoundSource soundCategory) {
                    sendSoundEffect(fromEntity, x, y, z, soundEffect, soundCategory, 1.0F, 1.0F);
                }

                private static void sendSoundEffect(Player fromEntity, double x, double y, double z, SoundEvent soundEffect, SoundSource soundCategory, float volume, float pitch) {
                    fromEntity.level().playSound(fromEntity, x, y, z, soundEffect, soundCategory, volume, pitch); // This will not send the effect to the entity itself
                    if (fromEntity instanceof ServerPlayer serverPlayer) {
                        serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundEffect), soundCategory, x, y, z, volume, pitch, fromEntity.random.nextLong()));
                    }
                }
                // Paper end - send while respecting visibility

            """);
        }
        source.insert("before Player/causeFoodExhaustion(float)/access abilities", """
                // CraftBukkit start
                this.causeFoodExhaustion(amount, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.UNKNOWN);
            }

            public void causeFoodExhaustion(final float amount, final org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason reason) {
                // CraftBukkit end
        """);
        source.replace("Player/causeFoodExhaustion(float)/call addExhaustion", """
                        // CraftBukkit start
                        org.bukkit.event.entity.EntityExhaustionEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerExhaustionEvent(this, reason, amount);
                        if (!event.isCancelled()) {
                            this.foodData.addExhaustion(event.getExhaustion());
                        }
                        // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("before Player/onAttack()/block", "after Player/onAttack()/call onAttack", """
                // Paper start
                public void onAttack(@Nullable Entity entity) {
                    if (entity != null) {
                        if (new com.destroystokyo.paper.event.player.PlayerAttackEntityCooldownResetEvent((org.bukkit.entity.Player) this.getBukkitEntity(), entity.getBukkitEntity(), this.getAttackStrengthScale(0F)).callEvent()) {
                            this.resetOnlyAttackStrengthTicker();
                        }
                    } else {
                        this.resetOnlyAttackStrengthTicker();
                    }
                    super.onAttack(entity);
                // Paper end
                }

                // Paper start - Force update attributes.
                @Override
                public void detectEquipmentUpdates() {
                    super.detectEquipmentUpdates();

                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                        return;
                    }

                    // Copied from the tick method
                    ItemStack mainHandItemStack = this.getMainHandItem();
                    if (!ItemStack.matches(this.lastItemInMainHand, mainHandItemStack)) {
                        if (!ItemStack.isSameItem(this.lastItemInMainHand, mainHandItemStack)) {
                            this.resetAttackStrengthTicker();
                        }

                        this.lastItemInMainHand = mainHandItemStack.copy();
                    }
            """);
            source.insert("after Player/onAttack()", "    // Paper end - Force update attributes.\n");
        } else {
            source.replace("before Player/onAttack()/block", "after Player/onAttack()/call onAttack", """
                // Paper start
                public void onAttack(@Nullable Entity entity) {
                    if (entity != null) {
                        if (new com.destroystokyo.paper.event.player.PlayerAttackEntityCooldownResetEvent((org.bukkit.entity.Player) this.getBukkitEntity(), entity.getBukkitEntity(), this.getAttackStrengthScale(0F)).callEvent()) {
                            this.resetOnlyAttackStrengthTicker();
                        }
                    } else {
                        this.resetOnlyAttackStrengthTicker();
                    }
                    super.onAttack(entity);
                // Paper end
            """);
            source.insert("before Player/resetOnlyAttackStrengthTicker()", """
                // Paper start - Force update attributes.
                @Override
                public void detectEquipmentUpdates() {
                    super.detectEquipmentUpdates();

                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                        return;
                    }

                    // Copied from the tick method
                    ItemStack mainHandItemStack = this.getMainHandItem();
                    if (!ItemStack.matches(this.lastItemInMainHand, mainHandItemStack)) {
                        if (!ItemStack.isSameItem(this.lastItemInMainHand, mainHandItemStack)) {
                            this.resetAttackStrengthTicker();
                        }

                        this.lastItemInMainHand = mainHandItemStack.copy();
                    }
                }
                // Paper end - Force update attributes.

            """);
        }
        source.insert("before Player/getProjectile(ItemStack)", """
            // Paper start - PlayerReadyArrowEvent
            // We pass a result mutable boolean in to allow the caller of this method to know if the event was cancelled.
            protected boolean tryReadyArrow(ItemStack bow, ItemStack itemstack, final org.apache.commons.lang3.mutable.MutableBoolean cancelled) {
                if (!(this instanceof final ServerPlayer serverPlayer)) return true;
                final boolean notCancelled = new com.destroystokyo.paper.event.player.PlayerReadyArrowEvent(
                    serverPlayer.getBukkitEntity(),
                    org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(bow),
                    org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemstack)
                ).callEvent();
                if (!notCancelled) cancelled.setValue(true);
                return notCancelled;
            }
            // Paper end - PlayerReadyArrowEvent

        """);
        source.replace("Player/getProjectile(ItemStack)/call getSupportedHeldProjectiles", """
                final org.apache.commons.lang3.mutable.MutableBoolean anyEventCancelled = new org.apache.commons.lang3.mutable.MutableBoolean(); // Paper - PlayerReadyArrowEvent
                Predicate<ItemStack> supportedProjectiles = ((ProjectileWeaponItem)heldWeapon.getItem()).getSupportedHeldProjectiles().and(item -> this.tryReadyArrow(heldWeapon, item, anyEventCancelled)); // Paper - PlayerReadyArrowEvent
        """);
        source.replace("Player/getProjectile(ItemStack)/call getAllSupportedProjectiles", """
                supportedProjectiles = ((ProjectileWeaponItem)heldWeapon.getItem()).getAllSupportedProjectiles().and(item -> this.tryReadyArrow(heldWeapon, item, anyEventCancelled)); // Paper - PlayerReadyArrowEvent
        """);
        source.insert("before Player/getProjectile(ItemStack)/call hasInfiniteMaterials", """
                if (anyEventCancelled.booleanValue() && !this.abilities.instabuild && this instanceof final ServerPlayer player) this.resyncUsingItem(player); // Paper - resync if no item matched the Predicate
        """);
        source.insert("after Player/BedSleepingProblem/NOT_SAFE", """
                public static final Player.BedSleepingProblem EXPLOSION = new Player.BedSleepingProblem(null); // Paper - Added to properly handle explosions in bed events
        """);
    }
}
