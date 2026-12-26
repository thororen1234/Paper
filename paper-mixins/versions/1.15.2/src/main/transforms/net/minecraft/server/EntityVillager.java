package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.entity.CraftVillager;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
        import org.bukkit.entity.Villager;
        import org.bukkit.event.entity.EntityTransformEvent;
        import org.bukkit.event.entity.VillagerAcquireTradeEvent;
        import org.bukkit.event.entity.VillagerReplenishTradeEvent;
        // CraftBukkit end
        """);
        source.replace("head EntityVillager/getBehaviorController()/block", "tail EntityVillager/getBehaviorController()", """
                return (BehaviorController<EntityVillager>) super.getBehaviorController(); // CraftBukkit - decompile error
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

            @Override // Paper start - tick trades while inactive
            protected void mobTick() { mobTick(false); }
            protected void mobTick(boolean inactive) {
                // Paper end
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
        source.insert("after EntityVillager/mobTick()/if [7/7]", """
                if (inactive) return; // Paper
        """);
        source.replace("EntityVillager/h(EntityHuman)/call d", """
                        // CraftBukkit start
                        int bonus = -MathHelper.d((float) i * merchantrecipe.getPriceMultiplier());
                        VillagerReplenishTradeEvent event = new VillagerReplenishTradeEvent((Villager) this.getBukkitEntity(), merchantrecipe.asBukkit(), bonus);
                        Bukkit.getPluginManager().callEvent(event);
                        if (!event.isCancelled()) {
                            merchantrecipe.increaseSpecialPrice(event.getBonus());
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityVillager/b(MerchantRecipe)/call locX", """
                    this.world.addEntity(new EntityExperienceOrb(this.world, this.locX(), this.locY() + 0.5D, this.locZ(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTrader(), this)); // Paper
        """);
        source.replace("after EntityVillager/die(DamageSource)/modifiers", "before EntityVillager/die(DamageSource)/entity", """
                if (org.spigotmc.SpigotConfig.logVillagerDeaths) EntityVillager.LOGGER.info("Villager {} died, message: '{}'", this, damagesource.getLocalizedDeathMessage(this).getString()); // Spigot
        """);
        source.insert("before EntityVillager/onLightningStrike(EntityLightning)/call locX", """
                // Paper start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityZapEvent(this, entitylightning, entitywitch).isCancelled()) {
                    return;
                }
                // Paper end

        """);
        source.replace("before EntityVillager/onLightningStrike(EntityLightning)/call addEntity", "before EntityVillager/onLightningStrike(EntityLightning)/call die", """
                // CraftBukkit start
                if (CraftEventFactory.callEntityTransformEvent(this, entitywitch, EntityTransformEvent.TransformReason.LIGHTNING).isCancelled()) {
                    return;
                }
                if (!new com.destroystokyo.paper.event.entity.EntityTransformedEvent(this.getBukkitEntity(), entitywitch.getBukkitEntity(), com.destroystokyo.paper.event.entity.EntityTransformedEvent.TransformedReason.LIGHTNING).callEvent()) return; // Paper
                this.world.addEntity(entitywitch, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING);
                // CraftBukkit end
        """);
        source.insert("before EntityVillager/fa()", """
            private void doReputationTick() { fa(); } // Paper - OBFHELPER
        """);
        source.replace("head EntityVillager/b(long)", "tail EntityVillager/b(long)", """
                this.bo.setMemory(MemoryModuleType.GOLEM_LAST_SEEN_TIME, i); // CraftBukkit - decompile error
        """);
        source.replace("EntityVillager/fb()/call addEntity", """
                                this.world.addEntity(entityirongolem, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE); // CraftBukkit
        """);
        source.insert("before EntityVillager/eN()", """
            public Reputation getReputation() { return this.eN(); } // Paper - OBFHELPER
        """);
        source.replace("before EntityVillager/entitySleep(BlockPosition)/call a", "tail EntityVillager/entitySleep(BlockPosition)", """
                this.bo.setMemory(MemoryModuleType.LAST_SLEPT, MinecraftSerializableLong.a(this.world.getTime())); // CraftBukkit - decompile error
        """);
        source.replace("before EntityVillager/entityWakeup()/call a", "tail EntityVillager/entityWakeup()", """
                this.bo.setMemory(MemoryModuleType.LAST_WOKEN, MinecraftSerializableLong.a(this.world.getTime())); // CraftBukkit - decompile error
        """);
        source.insert("tail EntityVillager", """

            // Paper start
            public int getRestocksToday(){
                return this.bL;
            }
            public void setRestocksToday(int restocksToday){
                this.bL = restocksToday;
            }
            // Paper end
        """);
    }
}
