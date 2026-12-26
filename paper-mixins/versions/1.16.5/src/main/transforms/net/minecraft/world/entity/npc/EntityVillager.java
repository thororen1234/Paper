package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access MinecraftServer", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("before EntityVillager", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.Villager;
        import org.bukkit.event.entity.EntityTransformEvent;
        import org.bukkit.event.entity.VillagerReplenishTradeEvent;
        // CraftBukkit end

        """);
        source.replace("after EntityVillager/bC", "after EntityVillager/bD", """
            private int bD; public int getRestocksToday(){ return this.bD; } public void setRestocksToday(int restocksToday){ this.bD = restocksToday; } // Paper OBFHELPER
        """);
        source.replace("head EntityVillager/getBehaviorController()/block", "tail EntityVillager/getBehaviorController()", """
                return (BehaviorController<EntityVillager>) super.getBehaviorController(); // CraftBukkit - decompile error
        """);
        source.replace("EntityVillager/c(WorldServer)/call b", """
                behaviorcontroller.b(worldserver, this); // CraftBukkit - decompile error
        """);
        source.insert("before EntityVillager/mobTick()", """
            // Spigot Start
        """);
        source.replace("head EntityVillager/mobTick()", "after EntityVillager/mobTick()/modifiers", """
            public void inactiveTick() {
                // SPIGOT-3874, SPIGOT-3894, SPIGOT-3846, SPIGOT-5286 :(
                // Paper start
                if (this.getUnhappy() > 0) {
                    this.setUnhappy(this.getUnhappy() - 1);
                }
                if (this.doAITick()) {
                    if (world.spigotConfig.tickInactiveVillagers) {
                        this.mobTick();
                    } else {
                        this.mobTick(true);
                    }
                }
                doReputationTick();
                // Paper end

                super.inactiveTick();
            }
            // Spigot End

            @Override
            protected void mobTick() { mobTick(false); }
            protected void mobTick(boolean inactive) {
        """);
        source.replace("after EntityVillager/mobTick()/call enter", "before EntityVillager/mobTick()/call exit", """
                if (!inactive) this.getBehaviorController().a((WorldServer) this.world, this); // CraftBukkit - decompile error // Paper
        """);
        source.replace("EntityVillager/mobTick()/new MobEffect", """
                        this.addEffect(new MobEffect(MobEffects.REGENERATION, 200, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.VILLAGER_TRADE); // CraftBukkit
        """);
        source.replace("before EntityVillager/mobTick()/call isNoAI", "before EntityVillager/mobTick()/raid", """
                if (!inactive && !this.isNoAI() && this.random.nextInt(100) == 0) { // Paper
        """);
        source.insert("after EntityVillager/mobTick()/if [8/8]", """
                if (inactive) return; // Paper
        """);
        source.insert("after EntityVillager/i(EntityHuman)/merchantrecipe", """
                        if (merchantrecipe.ignoreDiscounts) continue; // Paper
        """);
        source.replace("EntityVillager/i(EntityHuman)/call d", """
                        // CraftBukkit start
                        int bonus = -MathHelper.d((float) i * merchantrecipe.getPriceMultiplier());
                        VillagerReplenishTradeEvent event = new VillagerReplenishTradeEvent((Villager) this.getBukkitEntity(), merchantrecipe.asBukkit(), bonus);
                        Bukkit.getPluginManager().callEvent(event);
                        if (!event.isCancelled()) {
                            merchantrecipe.increaseSpecialPrice(event.getBonus());
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityVillager/i(EntityHuman)/d0", """
                        if (merchantrecipe1.ignoreDiscounts) continue; // Paper
        """);
        source.replace("before EntityVillager/saveData(NBTTagCompound)/dataresult", "before EntityVillager/saveData(NBTTagCompound)/logger", """
                DataResult<NBTBase> dataresult = VillagerData.a.encodeStart(DynamicOpsNBT.a, this.getVillagerData()); // CraftBukkit - decompile error
        """);
        source.replace("EntityVillager/b(MerchantRecipe)/call locX", """
                    this.world.addEntity(new EntityExperienceOrb(this.world, this.locX(), this.locY() + 0.5D, this.locZ(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTrader(), this)); // Paper
        """);
        source.replace("after EntityVillager/die(DamageSource)/modifiers", "before EntityVillager/die(DamageSource)/entity", """
                if (org.spigotmc.SpigotConfig.logVillagerDeaths) EntityVillager.LOGGER.info("Villager {} died, message: '{}'", this, damagesource.getLocalizedDeathMessage(this).getString()); // Spigot
        """);
        source.insert("before EntityVillager/onLightningStrike(WorldServer, EntityLightning)/call locX", """
                    // Paper start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityZapEvent(this, entitylightning, entitywitch).isCancelled()) {
                        return;
                    }
                    // Paper end

        """);
        source.replace("after EntityVillager/onLightningStrike(WorldServer, EntityLightning)/call setPersistent", "before EntityVillager/onLightningStrike(WorldServer, EntityLightning)/call fq", """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityTransformEvent(this, entitywitch, EntityTransformEvent.TransformReason.LIGHTNING).isCancelled()) {
                        return;
                    }
                    worldserver.addAllEntities(entitywitch, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING);
                    // CraftBukkit end
        """);
        source.insert("before EntityVillager/b(EntityItem)/call a [1/2]", """
                    // CraftBukkit start
                    // Paper start
                    List<ItemStack> contentsSnapshot = new java.util.ArrayList<>(inventorysubcontainer.getContents());
                    ItemStack itemstack1 = inventorysubcontainer.addItem(itemstack);
                    if (CraftEventFactory.callEntityPickupItemEvent(this, entityitem, itemstack1.getCount(), false).isCancelled()) {
                        inventorysubcontainer.setContents(contentsSnapshot);
                        // Paper end
                        return;
                    }
                    // CraftBukkit end

        """);
        source.replace("EntityVillager/b(EntityItem)/itemstack1", """
                    // ItemStack itemstack1 = inventorysubcontainer.a(itemstack); // Paper - moved up
        """);
        source.insert("before EntityVillager/fw()", """
            private void doReputationTick() { fw(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityVillager/d(WorldServer)/entityirongolem", """
                        // Paper start - Call PreCreatureSpawnEvent
                        com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event;
                        event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                            MCUtil.toLocation(world, blockposition1),
                            org.bukkit.entity.EntityType.IRON_GOLEM,
                            org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE
                        );
                        if (!event.callEvent()) {
                            if (event.shouldAbortSpawn()) {
                                SensorGolemLastSeen.b(this); // Set Golem Last Seen to stop it from spawning another one
                                return null;
                            }
                            break;
                        }
                        // Paper end
        """);
        source.replace("after EntityVillager/d(WorldServer)/conditional_and", "after EntityVillager/d(WorldServer)/call addAllEntities", """
                                worldserver.addAllEntities(entityirongolem, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE); // CraftBukkit
        """);
        source.insert("before EntityVillager/a(ReputationEvent, Entity)/access MAJOR_POSITIVE", """
                    // Paper start - fix MC-181190
                    if (world.paperConfig.fixCuringZombieVillagerDiscountExploit) {
                        final Reputation.a playerReputation = this.getReputation().getReputations().get(entity.getUniqueID());
                        if (playerReputation != null) {
                            playerReputation.removeReputationForType(ReputationType.MAJOR_POSITIVE);
                            playerReputation.removeReputationForType(ReputationType.MINOR_POSITIVE);
                        }
                    }
                    // Paper end
        """);
        source.insert("before EntityVillager/fj()", """
            public Reputation getReputation() { return this.fj(); } // Paper - OBFHELPER
        """);
        source.replace("EntityVillager/entitySleep(BlockPosition)/type_cast", """
                this.bg.setMemory(MemoryModuleType.LAST_SLEPT, this.world.getTime()); // CraftBukkit - decompile error
        """);
        source.replace("before EntityVillager/entityWakeup()/type_cast", "tail EntityVillager/entityWakeup()", """
                this.bg.setMemory(MemoryModuleType.LAST_WOKEN, this.world.getTime()); // CraftBukkit - decompile error
        """);
    }
}
