package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EnderDragon/openSet", """
            // Paper start
            private final net.minecraft.world.level.Explosion explosionSource; // Paper - reusable source for CraftTNTPrimed.getSource()
            @Nullable private BlockPos podium;
            // Paper end
        """);
        source.insert("tail EnderDragon/<init>(EntityType<? extends EnderDragon>, Level)", """
                this.explosionSource = new net.minecraft.world.level.ServerExplosion(level.getMinecraftWorld(), this, null, null, new Vec3(Double.NaN, Double.NaN, Double.NaN), Float.NaN, true, net.minecraft.world.level.Explosion.BlockInteraction.DESTROY); // Paper
        """);
        source.insert("before EnderDragon/isFlapping()", """
            // Paper start - Allow changing the EnderDragon podium
            public BlockPos getPodium() {
                if (this.podium == null) {
                    return EndPodiumFeature.getLocation(this.getFightOrigin());
                }
                return this.podium;
            }

            public void setPodium(@Nullable BlockPos blockPos) {
                this.podium = blockPos;
            }
            // Paper end - Allow changing the EnderDragon podium

        """);
        source.replace("after EnderDragon/aiStep()/flyTargetLocation", "before EnderDragon/aiStep()/d", """
                            if (flyTargetLocation != null && currentPhase.getPhase() != EnderDragonPhase.HOVERING) { // CraftBukkit - Don't move when hovering
        """);
        source.replace("EnderDragon/checkCrystals()/plus", """
                        // CraftBukkit start
                        org.bukkit.event.entity.EntityRegainHealthEvent event = new org.bukkit.event.entity.EntityRegainHealthEvent(this.getBukkitEntity(), 1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.ENDER_CRYSTAL);
                        if (event.callEvent()) {
                            this.setHealth((float) (this.getHealth() + event.getAmount()));
                        }
                        // CraftBukkit end
        """);
        source.replace("EnderDragon/knockBack(ServerLevel, List<Entity>)/use max", """
                        entity.push(d2 / max * 4.0, 0.2F, d3 / max * 4.0, this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.insert("after EnderDragon/checkWalls(ServerLevel, AABB)/flag1", """
                List<org.bukkit.block.Block> destroyedBlocks = new java.util.ArrayList<>(); // Paper - Create a list to hold all the destroyed blocks
        """);
        source.replace("EnderDragon/checkWalls(ServerLevel, AABB)/conditional_or", """
                                    // CraftBukkit start - Add blocks to list rather than destroying them
                                    //flag1 = level.removeBlock(blockPos, false) || flag1;
                                    flag1 = true;
                                    destroyedBlocks.add(org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos));
                                    // CraftBukkit end
        """);
        source.insert("before EnderDragon/checkWalls(ServerLevel, AABB)/if [3/3]", """
                // CraftBukkit start - Set off an EntityExplodeEvent for the dragon exploding all these blocks
                // SPIGOT-4882: don't fire event if nothing hit
                if (!flag1) {
                    return flag;
                }

                org.bukkit.event.entity.EntityExplodeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityExplodeEvent(this, destroyedBlocks, 0F, this.explosionSource.getBlockInteraction());
                if (event.isCancelled()) {
                    // This flag literally means 'Dragon hit something hard' (Obsidian, White Stone or Bedrock) and will cause the dragon to slow down.
                    // We should consider adding an event extension for it, or perhaps returning true if the event is cancelled.
                    return flag;
                } else if (event.getYield() == 0F) {
                    // Yield zero ==> no drops
                    for (org.bukkit.block.Block block : event.blockList()) {
                        this.level().removeBlock(new BlockPos(block.getX(), block.getY(), block.getZ()), false);
                    }
                } else {
                    for (org.bukkit.block.Block block : event.blockList()) {
                        org.bukkit.Material blockType = block.getType();
                        if (blockType.isAir()) {
                            continue;
                        }

                        org.bukkit.craftbukkit.block.CraftBlock craftBlock = ((org.bukkit.craftbukkit.block.CraftBlock) block);
                        BlockPos pos = craftBlock.getPosition();

                        net.minecraft.world.level.block.Block nmsBlock = craftBlock.getNMS().getBlock();
                        if (nmsBlock.dropFromExplosion(this.explosionSource)) {
                            net.minecraft.world.level.block.entity.BlockEntity blockEntity = craftBlock.getNMS().hasBlockEntity() ? this.level().getBlockEntity(pos) : null;
                            net.minecraft.world.level.storage.loot.LootParams.Builder builder = new net.minecraft.world.level.storage.loot.LootParams.Builder((ServerLevel) this.level())
                                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, net.minecraft.world.item.ItemStack.EMPTY)
                                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.EXPLOSION_RADIUS, 1.0F / event.getYield())
                                .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY, blockEntity);

                            craftBlock.getNMS().getDrops(builder).forEach((stack) -> {
                                net.minecraft.world.level.block.Block.popResource(this.level(), pos, stack);
                            });
                            craftBlock.getNMS().spawnAfterBreak((ServerLevel) this.level(), pos, net.minecraft.world.item.ItemStack.EMPTY, false);
                        }
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(this.level(), pos);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.EXPLOSION, explosionSource.getIndirectSourceEntity().getBukkitEntity()).callEvent())
                            continue;
                        // Paper end - TNTPrimeEvent
                        nmsBlock.wasExploded((ServerLevel) this.level(), pos, this.explosionSource);

                        this.level().removeBlock(pos, false);
                    }
                }
                // CraftBukkit end

        """);
        source.replace("EnderDragon/kill(ServerLevel)/use Entity", """
                // Paper start - Fire entity death event
                this.silentDeath = true;
                org.bukkit.event.entity.EntityDeathEvent deathEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(this, this.damageSources().genericKill());
                if (deathEvent.isCancelled()) {
                    this.silentDeath = false; // Reset to default if event was cancelled
                    return;
                }
                this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
                // Paper end - Fire entity death event
        """);
        source.insert("before EnderDragon/tickDeath()/i", """
                // CraftBukkit start - SPIGOT-2420: Moved up to #getExpReward method
                /*
        """);
        source.insert("after EnderDragon/tickDeath()/if [3/9]", """
                 */
                int i = this.expToDrop;
                // CraftBukkit end
        """);
        source.replace("before EnderDragon/tickDeath()/remainder", "after EnderDragon/tickDeath()/use i [2/3]", """
                    if (this.dragonDeathTime > 150 && this.dragonDeathTime % 5 == 0) { // CraftBukkit - SPIGOT-2420: Already checked for the game rule when calculating the xp
                        ExperienceOrb.award(serverLevel, this.position(), Mth.floor(i * 0.08F), org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, this.lastHurtByPlayer, this); // Paper
        """);
        source.replace("EnderDragon/tickDeath()/call blockPosition", """
                        // CraftBukkit start - Use relative location for far away sounds
                        // serverLevel.globalLevelEvent(1028, this.blockPosition(), 0);
                        int viewDistance = serverLevel.getCraftServer().getViewDistance() * 16;
                        for (net.minecraft.server.level.ServerPlayer player : serverLevel.getPlayersForGlobalSoundGamerule()) { // Paper - respect global sound events gamerule
                            double deltaX = this.getX() - player.getX();
                            double deltaZ = this.getZ() - player.getZ();
                            double distanceSquared = Mth.square(deltaX) + Mth.square(deltaZ);
                            final double soundRadiusSquared = serverLevel.getGlobalSoundRangeSquared(config -> config.dragonDeathSoundRadius); // Paper - respect global sound events gamerule
                            if (!serverLevel.getGameRules().getBoolean(GameRules.RULE_GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared) continue; // Paper - respect global sound events gamerule
                            if (distanceSquared > Mth.square(viewDistance)) {
                                double deltaLength = Math.sqrt(distanceSquared);
                                double relativeX = player.getX() + (deltaX / deltaLength) * viewDistance;
                                double relativeZ = player.getZ() + (deltaZ / deltaLength) * viewDistance;
                                player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(net.minecraft.world.level.block.LevelEvent.SOUND_DRAGON_DEATH, new BlockPos((int) relativeX, (int) this.getY(), (int) relativeZ), 0, true));
                            } else {
                                player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(net.minecraft.world.level.block.LevelEvent.SOUND_DRAGON_DEATH, new BlockPos((int) this.getX(), (int) this.getY(), (int) this.getZ()), 0, true));
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("after EnderDragon/tickDeath()/serverLevel1", "after EnderDragon/tickDeath()/use i [3/3]", """
                    if (true) { // Paper - SPIGOT-2420: Already checked for the game rule when calculating the xp
                        ExperienceOrb.award(serverLevel1, this.position(), Mth.floor(i * 0.2F), org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, this.lastHurtByPlayer, this); // Paper
        """);
        source.replace("EnderDragon/tickDeath()/use Entity", """
                    this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("tail EnderDragon/addAdditionalSaveData(CompoundTag)", """
                compound.putInt("Bukkit.expToDrop", this.expToDrop); // CraftBukkit - SPIGOT-2420: The ender dragon drops xp over time which can also happen between server starts
        """);
        source.insert("tail EnderDragon/readAdditionalSaveData(CompoundTag)", """

                // CraftBukkit start - SPIGOT-2420: The ender dragon drops xp over time which can also happen between server starts
                if (compound.contains("Bukkit.expToDrop")) {
                    this.expToDrop = compound.getInt("Bukkit.expToDrop");
                }
                // CraftBukkit end
        """);
        source.replace("EnderDragon/getHeadLookVector(float)/call level", """
                    BlockPos heightmapPos = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getPodium()); // Paper - Allow changing the EnderDragon podium
        """);
        source.insert("tail EnderDragon", """

            // CraftBukkit start - SPIGOT-2420: Special case, the ender dragon drops 12000 xp for the first kill and 500 xp for every other kill and this over time.
            @Override
            public int getExpReward(ServerLevel worldserver, Entity entity) {
                // CraftBukkit - Moved from #tickDeath method
                boolean flag = worldserver.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT);
                int i = 500;

                if (this.dragonFight != null && !this.dragonFight.hasPreviouslyKilledDragon()) {
                    i = 12000;
                }

                return flag ? i : 0;
            }
            // CraftBukkit end
        """);
    }
}
