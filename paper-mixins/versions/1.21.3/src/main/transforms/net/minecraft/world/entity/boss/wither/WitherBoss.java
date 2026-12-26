package io.papermc.paper.transforms.net.minecraft.world.entity.boss.wither;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherBoss implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WitherBoss/call range", """
            // Paper start
            private boolean canPortal = false;

            public void setCanTravelThroughPortals(boolean canPortal) { this.canPortal = canPortal; }
            // Paper end
        """);
        source.replace("WitherBoss/customServerAiStep(ServerLevel)/player", """
                            for (ServerPlayer player : world.getPlayersForGlobalSoundGamerule()) { // Paper - respect global sound events gamerule
        """);
        source.replace("WitherBoss/customServerAiStep(ServerLevel)/access spigotConfig", """
                                final double soundRadiusSquared = world.getGlobalSoundRangeSquared(config -> config.witherSpawnSoundRadius); // Paper - respect global sound events gamerule
                                if ( !world.getGameRules().getBoolean(GameRules.RULE_GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared ) continue; // Spigot // Paper - respect global sound events gamerule
        """);
        source.replace("WitherBoss/customServerAiStep(ServerLevel)/access AIR", """
                                    if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, iblockdata.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
        source.replace("WitherBoss/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/use this", """
                ItemEntity entityitem = this.spawnAtLocation(world, new net.minecraft.world.item.ItemStack(Items.NETHER_STAR), 0, ItemEntity::setExtendedLifetime); // Paper - Restore vanilla drops behavior; spawnAtLocation returns null so modify the item entity with a consumer
        """);
        source.replace("WitherBoss/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/call setExtendedLifetime", """
                    entityitem.setExtendedLifetime(); // Paper - diff on change
        """);
        source.replace("head WitherBoss/canUsePortal(boolean)/block", "tail WitherBoss/canUsePortal(boolean)", """
                return this.canPortal; // Paper
        """);
        source.replace("head WitherBoss/canBeAffected(MobEffectInstance)/block", "tail WitherBoss/canBeAffected(MobEffectInstance)", """
                return effect.is(MobEffects.WITHER) && this.level().paperConfig().entities.mobEffects.immuneToWitherEffect.wither ? false : super.canBeAffected(effect); // Paper - Add config for mobs immune to default effects
        """);
    }
}
