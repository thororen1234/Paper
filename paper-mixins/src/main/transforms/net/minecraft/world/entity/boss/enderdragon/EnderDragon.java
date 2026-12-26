package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EnderDragon/openSet", """
            // Paper start
            private final net.minecraft.world.level.Explosion explosionSource; // Paper - reusable source for CraftTNTPrimed.getSource()
            private @Nullable BlockPos podium;
            // Paper end
        """);
        source.insert("after EnderDragon/<init>(EntityType<? extends EnderDragon>, Level)/new EnderDragonPhaseManager", """
                this.explosionSource = new net.minecraft.world.level.ServerExplosion(level.getMinecraftWorld(), this, null, null, new Vec3(Double.NaN, Double.NaN, Double.NaN), Float.NaN, true, net.minecraft.world.level.Explosion.BlockInteraction.DESTROY); // Paper
        """);
        source.insert("before EnderDragon/isFlapping()", """
            // Paper start - Allow changing the EnderDragon podium
            public BlockPos getPodium() {
                if (this.podium == null) {
                    return EnderDragonFight.getPodiumLocation(this.getFightOrigin());
                }
                return this.podium;
            }

            public void setPodium(@Nullable BlockPos blockPos) {
                this.podium = blockPos;
            }
            // Paper end - Allow changing the EnderDragon podium

        """);
        source.replace("EnderDragon/aiStep()/not_equal_to [3/4]", """
                            if (targetLocation != null && currentPhase.getPhase() != EnderDragonPhase.HOVERING) { // CraftBukkit - Don't move when hovering
        """);
        source.replace("EnderDragon/checkCrystals()/call setHealth", """
                        // CraftBukkit start
                        org.bukkit.event.entity.EntityRegainHealthEvent event = new org.bukkit.event.entity.EntityRegainHealthEvent(this.getBukkitEntity(), 1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.ENDER_CRYSTAL);
                        if (event.callEvent()) {
                            this.setHealth((float) (this.getHealth() + event.getAmount()));
                        }
                        // CraftBukkit end
        """);
        source.replace("EnderDragon/knockBack(ServerLevel, List<Entity>)/call push", """
                        entity.push(xd / dd * 4.0, 0.2F, zd / dd * 4.0, this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.insert("after EnderDragon/checkWalls(ServerLevel, AABB)/destroyedBlock", """
                List<org.bukkit.block.Block> destroyedBlocks = new java.util.ArrayList<>(); // Paper - Create a list to hold all the destroyed blocks
        """);
        source.replace("EnderDragon/checkWalls(ServerLevel, AABB)/call removeBlock", """
                                    // CraftBukkit start - Add blocks to list rather than destroying them
                                    //flag1 = level.removeBlock(blockPos, false) || flag1;
                                    destroyedBlock = true;
                                    destroyedBlocks.add(org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos));
                                    // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("before EnderDragon/checkWalls(ServerLevel, AABB)/use destroyedBlock [2/2]", """
                    // CraftBukkit start - Set off an EntityExplodeEvent for the dragon exploding all these blocks
                    // SPIGOT-4882: don't fire event if nothing hit
                    if (!destroyedBlock) {
                        return hitWall;
                    }

                    org.bukkit.event.entity.EntityExplodeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityExplodeEvent(this, destroyedBlocks, 0F, this.explosionSource.getBlockInteraction());
                    if (event.isCancelled()) {
                        // This flag literally means 'Dragon hit something hard' (Obsidian, White Stone or Bedrock) and will cause the dragon to slow down.
                        // We should consider adding an event extension for it, or perhaps returning true if the event is cancelled.
                        return hitWall;
                    } else if (event.getYield() == 0F) {
                        // Yield zero ==> no drops
                        for (org.bukkit.block.Block block : event.blockList()) {
                            this.level().removeBlock(new BlockPos(block.getX(), block.getY(), block.getZ()), false);
                        }
                    } else {
                        for (org.bukkit.block.Block b : event.blockList()) {
                            org.bukkit.Material blockType = b.getType();
                            if (blockType.isAir()) {
                                continue;
                            }

                            org.bukkit.craftbukkit.block.CraftBlock craftBlock = ((org.bukkit.craftbukkit.block.CraftBlock) b);
                            BlockPos pos = craftBlock.getPosition();
                            net.minecraft.world.level.block.state.BlockState state = craftBlock.getBlockState();
                            net.minecraft.world.level.block.Block block = state.getBlock();

                            if (block.dropFromExplosion(this.explosionSource)) {
                                net.minecraft.world.level.block.entity.BlockEntity blockEntity = state.hasBlockEntity() ? this.level().getBlockEntity(pos) : null;
                                net.minecraft.world.level.storage.loot.LootParams.Builder builder = new net.minecraft.world.level.storage.loot.LootParams.Builder((ServerLevel) this.level())
                                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, net.minecraft.world.item.ItemStack.EMPTY)
                                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.EXPLOSION_RADIUS, 1.0F / event.getYield())
                                    .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY, blockEntity);

                                state.getDrops(builder).forEach((item) -> {
                                    net.minecraft.world.level.block.Block.popResource(this.level(), pos, item);
                                });
                                state.spawnAfterBreak((ServerLevel) this.level(), pos, net.minecraft.world.item.ItemStack.EMPTY, false);
                            }
                            // Paper start - TNTPrimeEvent
                            org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(this.level(), pos);
                            if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.EXPLOSION, explosionSource.getIndirectSourceEntity().getBukkitEntity()).callEvent())
                                continue;
                            // Paper end - TNTPrimeEvent
                            block.wasExploded((ServerLevel) this.level(), pos, this.explosionSource);

                            this.level().removeBlock(pos, false);
                        }
                    }
                    // CraftBukkit end

            """);
        } else {
            source.insert("before EnderDragon/checkWalls(ServerLevel, AABB)/use destroyedBlock [2/2]", """
                    // CraftBukkit start - Set off an EntityExplodeEvent for the dragon exploding all these blocks
                    // SPIGOT-4882: don't fire event if nothing hit
                    if (!destroyedBlock) {
                        return hitWall;
                    }

                    org.bukkit.event.entity.EntityExplodeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityExplodeEvent(this, destroyedBlocks, 0F, this.explosionSource.getBlockInteraction());
                    if (event.isCancelled()) {
                        // This flag literally means 'Dragon hit something hard' (Obsidian, White Stone or Bedrock) and will cause the dragon to slow down.
                        // We should consider adding an event extension for it, or perhaps returning true if the event is cancelled.
                        return hitWall;
                    } else if (event.getYield() == 0F) {
                        // Yield zero ==> no drops
                        for (org.bukkit.block.Block block : event.blockList()) {
                            this.level().removeBlock(new BlockPos(block.getX(), block.getY(), block.getZ()), false);
                        }
                    } else {
                        for (org.bukkit.block.Block b : event.blockList()) {
                            org.bukkit.Material blockType = b.getType();
                            if (blockType.isAir()) {
                                continue;
                            }

                            org.bukkit.craftbukkit.block.CraftBlock craftBlock = ((org.bukkit.craftbukkit.block.CraftBlock) b);
                            BlockPos pos = craftBlock.getPosition();
                            net.minecraft.world.level.block.state.BlockState state = craftBlock.getBlockState();
                            net.minecraft.world.level.block.Block block = state.getBlock();

                            if (block.dropFromExplosion(this.explosionSource)) {
                                net.minecraft.world.level.block.entity.BlockEntity blockEntity = state.hasBlockEntity() ? this.level().getBlockEntity(pos) : null;
                                net.minecraft.world.level.storage.loot.LootParams.Builder builder = new net.minecraft.world.level.storage.loot.LootParams.Builder((ServerLevel) this.level())
                                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, net.minecraft.world.item.ItemStack.EMPTY)
                                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.EXPLOSION_RADIUS, 1.0F / event.getYield())
                                    .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY, blockEntity);

                                state.getDrops(builder).forEach((item) -> {
                                    net.minecraft.world.level.block.Block.popResource(this.level(), pos, item);
                                });
                                state.spawnAfterBreak((ServerLevel) this.level(), pos, net.minecraft.world.item.ItemStack.EMPTY, false, null);
                            }
                            // Paper start - TNTPrimeEvent
                            org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(this.level(), pos);
                            if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.EXPLOSION, explosionSource.getIndirectSourceEntity().getBukkitEntity()).callEvent())
                                continue;
                            // Paper end - TNTPrimeEvent
                            block.wasExploded((ServerLevel) this.level(), pos, this.explosionSource);

                            this.level().removeBlock(pos, false);
                        }
                    }
                    // CraftBukkit end

            """);
        }
        source.replace("EnderDragon/knockback(double, double, double, DamageSource, float, boolean)/xd", """
            public void knockback(final double power, final double xd, final double zd, final DamageSource source, final float damage, final boolean comesFromEffect, @Nullable Entity attacker, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause eventCause) { // Paper - knockback events
        """);
        source.replace("EnderDragon/knockback(double, double, double, DamageSource, float, boolean)/call knockback", """
                    super.knockback(power, xd, zd, source, damage, comesFromEffect, attacker, eventCause); // Paper - knockback events
        """);
        source.replace("EnderDragon/kill(ServerLevel)/call remove", """
                // Paper start - Fire entity death event
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(level, this, this.damageSources().genericKill())) {
                    return;
                }
                this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
                // Paper end - Fire entity death event
        """);
        source.insert("after EnderDragon/tickDeath()/if [3/9]", "        xpCount = this.expToDrop; // CraftBukkit - SPIGOT-2420: Moved up to #getExpReward method\n");
        source.replace("before EnderDragon/tickDeath()/remainder", "after EnderDragon/tickDeath()/call award [1/2]", """
                    if (this.dragonDeathTime > 150 && this.dragonDeathTime % 5 == 0) { // CraftBukkit - SPIGOT-2420: Already checked for the game rule when calculating the xp
                        ExperienceOrb.awardWithDirection(level, this.position(), Vec3.ZERO, Mth.floor(xpCount * 0.08F), org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, net.minecraft.world.entity.EntityReference.get(this.lastHurtByPlayer, this.level(), Player.class), this); // Paper
        """);
        if (source.version().equals("26.3")) {
            source.replace("EnderDragon/tickDeath()/call blockPosition", """
                            // CraftBukkit start - Use relative location for far away sounds
                            // level.globalLevelEvent(LevelEvent.SOUND_DRAGON_DEATH, this.blockPosition(), 0);
                            int viewDistance = level.getCraftServer().getViewDistance() * 16;
                            for (net.minecraft.server.level.ServerPlayer player : level.getPlayersForGlobalSoundGamerule()) { // Paper - respect global sound events gamerule
                                double deltaX = this.getX() - player.getX();
                                double deltaZ = this.getZ() - player.getZ();
                                double distanceSquared = Mth.square(deltaX) + Mth.square(deltaZ);
                                final double soundRadiusSquared = level.getGlobalSoundRangeSquared(config -> config.dragonDeathSoundRadius); // Paper - respect global sound events gamerule
                                if (!level.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared) continue; // Paper - respect global sound events gamerule
                                if (distanceSquared > Mth.square(viewDistance)) {
                                    double deltaLength = Math.sqrt(distanceSquared);
                                    double relativeX = player.getX() + (deltaX / deltaLength) * viewDistance;
                                    double relativeZ = player.getZ() + (deltaZ / deltaLength) * viewDistance;
                                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_DRAGON_DEATH, new BlockPos((int) relativeX, (int) this.getY(), (int) relativeZ), 0, true));
                                } else {
                                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_DRAGON_DEATH, new BlockPos((int) this.getX(), (int) this.getY(), (int) this.getZ()), 0, true));
                                }
                            }
                            // CraftBukkit end
            """);
        } else {
            source.replace("EnderDragon/tickDeath()/call blockPosition", """
                            // CraftBukkit start - Use relative location for far away sounds
                            // level.globalLevelEvent(LevelEvent.SOUND_DRAGON_DEATH, this.blockPosition(), 0);
                            int viewDistance = level.getCraftServer().getViewDistance() * 16;
                            for (net.minecraft.server.level.ServerPlayer player : level.getPlayersForGlobalSoundGamerule()) { // Paper - respect global sound events gamerule
                                double deltaX = this.getX() - player.getX();
                                double deltaZ = this.getZ() - player.getZ();
                                double distanceSquared = Mth.square(deltaX) + Mth.square(deltaZ);
                                final double soundRadiusSquared = level.getGlobalSoundRangeSquared(config -> config.misc.soundRadius.dragonDeath); // Paper - respect global sound events gamerule
                                if (!level.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared) continue; // Paper - respect global sound events gamerule
                                if (distanceSquared > Mth.square(viewDistance)) {
                                    double deltaLength = Math.sqrt(distanceSquared);
                                    double relativeX = player.getX() + (deltaX / deltaLength) * viewDistance;
                                    double relativeZ = player.getZ() + (deltaZ / deltaLength) * viewDistance;
                                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_DRAGON_DEATH, new BlockPos((int) relativeX, (int) this.getY(), (int) relativeZ), 0, true));
                                } else {
                                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_DRAGON_DEATH, new BlockPos((int) this.getX(), (int) this.getY(), (int) this.getZ()), 0, true));
                                }
                            }
                            // CraftBukkit end
            """);
        }
        source.replace("before EnderDragon/tickDeath()/call get [2/2]", "after EnderDragon/tickDeath()/call award [2/2]", """
                    if (true) { // Paper - SPIGOT-2420: Already checked for the game rule when calculating the xp
                        ExperienceOrb.awardWithDirection(level, this.position(), Vec3.ZERO, Mth.floor(xpCount * 0.2F), org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, net.minecraft.world.entity.EntityReference.get(this.lastHurtByPlayer, this.level(), Player.class), this); // Paper
        """);
        source.replace("EnderDragon/tickDeath()/call remove", """
                    this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("after EnderDragon/addAdditionalSaveData(ValueOutput)/call putFloat", """
                output.putInt("Bukkit.expToDrop", this.expToDrop); // CraftBukkit - SPIGOT-2420: The ender dragon drops xp over time which can also happen between server starts
        """);
        source.insert("after EnderDragon/readAdditionalSaveData(ValueInput)/call getFloatOr", """
                this.expToDrop = input.getIntOr("Bukkit.expToDrop", this.getDefaultExpToDrop()); // CraftBukkit - SPIGOT-2420: The ender dragon drops xp over time which can also happen between server starts
        """);
        source.replace("EnderDragon/getHeadLookVector(float)/call level", """
                    BlockPos egg = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getPodium()); // Paper - Allow changing the EnderDragon podium
        """);
        source.replace("EnderDragon/addEffect(MobEffectInstance, Entity)/source", """
            // Paper start - Only allow plugins to bypass this requirement
            public boolean addEffect(final MobEffectInstance newEffect, final @Nullable Entity source, final org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause, final boolean fireEvent) {
                if (cause == org.bukkit.event.entity.EntityPotionEffectEvent.Cause.PLUGIN) {
                    return super.addEffect(newEffect, source, cause, fireEvent);
                }
                // Paper end - Only allow plugins to bypass this requirement
        """);
        source.insert("after EnderDragon/getMoveSimulationType()", """

            // CraftBukkit start - SPIGOT-2420: Special case, the ender dragon drops 12000 xp for the first kill and 500 xp for every other kill and this over time.
            @Override
            public int getExpReward(ServerLevel level, Entity entity) {
                if (!level.getGameRules().get(GameRules.MOB_DROPS)) {
                    return 0;
                }
                return this.getDefaultExpToDrop();
            }
            // CraftBukkit end

            // Paper start - init expToDrop for already dying spawned dragon (like in MC-306798)
            private int getDefaultExpToDrop() {
                if (this.dragonFight != null && !this.dragonFight.hasPreviouslyKilledDragon()) {
                    return 12000;
                }
                return 500;
            }
            // Paper end - init expToDrop for already dying spawned dragon
        """);
    }
}
