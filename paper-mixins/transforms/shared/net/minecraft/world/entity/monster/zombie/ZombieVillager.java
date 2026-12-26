package io.papermc.paper.transforms.net.minecraft.world.entity.monster.zombie;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZombieVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ZombieVillager/startConverting(UUID, int)/use player", """
                // Paper start - missing entity behaviour api - converting without entity event
                this.startConverting(player, time, true);
            }

            public void startConverting(@Nullable UUID player, int time, boolean broadcastEntityEvent) {
                // Paper end - missing entity behaviour api - converting without entity event
        """);
        source.replace("before ZombieVillager/startConverting(UUID, int)/call removeEffect", "after ZombieVillager/startConverting(UUID, int)/call broadcastEntityEvent", """
                // CraftBukkit start
                this.removeEffect(MobEffects.WEAKNESS, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION);
                this.addEffect(new MobEffectInstance(MobEffects.STRENGTH, time, Math.min(this.level().getDifficulty().getId() - 1, 0)), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION);
                // CraftBukkit end
                if (broadcastEntityEvent) this.level().broadcastEntityEvent(this, EntityEvent.ZOMBIE_CONVERTING); // Paper - missing entity behaviour api - converting without entity event
        """);
        source.replace("ZombieVillager/finishConversion(ServerLevel)/access convertTo", "        Villager converted = this.convertTo( // CraftBukkit\n");
        source.replace("ZombieVillager/finishConversion(ServerLevel)/call getPlayerByUUID", """
                            Player player = level.getGlobalPlayerByUUID(this.conversionStarter); // Paper - check global player list where appropriate
        """);
        source.replace("ZombieVillager/finishConversion(ServerLevel)/call addEffect", """
                        villager.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION); // CraftBukkit
        """);
        source.replace("after ZombieVillager/finishConversion(ServerLevel)/if [6/6]", "after ZombieVillager/finishConversion(ServerLevel)/block [2/9]", """
                        // CraftBukkit start
                    }, org.bukkit.event.entity.EntityTransformEvent.TransformReason.CURED, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CURED // CraftBukkit
        """);
        source.insert("after ZombieVillager/finishConversion(ServerLevel)/call convertTo", """
                if (converted == null) {
                    ((org.bukkit.entity.ZombieVillager) this.getBukkitEntity()).setConversionTime(-1); // SPIGOT-5208: End conversion to stop event spam
                }
                // CraftBukkit end
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before ZombieVillager/getVillagerXp()", """
                // Paper start - Fix MC-302467 - always send the villager data
                @Override
                public void startSeenByPlayer(final ServerPlayer player) {
                    super.startSeenByPlayer(player);
                    // The default value is a random profession that the client rolls on its own, so if the
                    // villager data was never changed, the spawn data skips it and the client shows a random profession
                    this.resendPossiblyDesyncedDataValues(java.util.List.of(DATA_VILLAGER_DATA), player);
                }
                // Paper end - Fix MC-302467 - always send the villager data

            """);
        }
    }
}
