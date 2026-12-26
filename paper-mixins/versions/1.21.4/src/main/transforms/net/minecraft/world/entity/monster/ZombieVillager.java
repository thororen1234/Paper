package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZombieVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access VillagerData", """
        import net.minecraft.world.entity.npc.Villager;
        """);
        source.insert("after ZombieVillager/villagerXp", """
            private int lastTick = net.minecraft.server.MinecraftServer.currentTick; // CraftBukkit - add field
        """);
        source.insert("tail ZombieVillager/tick()", """
                this.lastTick = net.minecraft.server.MinecraftServer.currentTick; // CraftBukkit
        """);
        source.insert("head ZombieVillager/startConverting(UUID, int)", """
            // Paper start - missing entity behaviour api - converting without entity event
                this.startConverting(conversionStarter, villagerConversionTime, true);
            }

            public void startConverting(@Nullable UUID conversionStarter, int villagerConversionTime, boolean broadcastEntityEvent) {
            // Paper end - missing entity behaviour api - converting without entity event
        """);
        source.replace("before ZombieVillager/startConverting(UUID, int)/access WEAKNESS", "tail ZombieVillager/startConverting(UUID, int)", """
                // CraftBukkit start
                this.removeEffect(MobEffects.WEAKNESS, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION);
                this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, villagerConversionTime, Math.min(this.level().getDifficulty().getId() - 1, 0)), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION);
                // CraftBukkit end
                if (broadcastEntityEvent) this.level().broadcastEntityEvent(this, (byte)16); // Paper - missing entity behaviour api - converting without entity event
        """);
        source.replace("head ZombieVillager/finishConversion(ServerLevel)", "after ZombieVillager/finishConversion(ServerLevel)/access convertTo", """
                Villager converted = this.convertTo( // CraftBukkit
        """);
        source.insert("after ZombieVillager/finishConversion(ServerLevel)/enhanced_for_loop", """
                        this.forceDrops = false; // CraftBukkit
        """);
        source.replace("ZombieVillager/finishConversion(ServerLevel)/use Player", """
                            Player playerByUuid = serverLevel.getGlobalPlayerByUUID(this.conversionStarter); // Paper - check global player list where appropriate
        """);
        source.replace("ZombieVillager/finishConversion(ServerLevel)/call addEffect", """
                        villager.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION); // CraftBukkit
        """);
        source.replace("tail ZombieVillager/finishConversion(ServerLevel)/block [2/8]", "after ZombieVillager/finishConversion(ServerLevel)/block [2/8]", """
                        // CraftBukkit start
                    }, org.bukkit.event.entity.EntityTransformEvent.TransformReason.CURED, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CURED // CraftBukkit
        """);
        source.insert("tail ZombieVillager/finishConversion(ServerLevel)", """
                if (converted == null) {
                    ((org.bukkit.entity.ZombieVillager) this.getBukkitEntity()).setConversionTime(-1); // SPIGOT-5208: End conversion to stop event spam
                }
                // CraftBukkit end
        """);
    }
}
