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
        source.replace("WitherBoss/customServerAiStep()/player", """
                            for (ServerPlayer player : this.level().getPlayersForGlobalSoundGamerule()) { // Paper - respect global sound events gamerule
        """);
        source.replace("after WitherBoss/customServerAiStep()/distanceSquared", "after WitherBoss/customServerAiStep()/access spigotConfig", """
                                final double soundRadiusSquared = this.level().getGlobalSoundRangeSquared(config -> config.witherSpawnSoundRadius); // Paper - respect global sound events gamerule
                                if ( !this.level().getGameRules().getBoolean(GameRules.RULE_GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared ) continue; // Spigot // Paper - respect global sound events gamerule
        """);
        source.replace("WitherBoss/customServerAiStep()/call defaultBlockState",
        //? if >= 1.20.6 {
            """
                                    if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, iblockdata.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
        //?} else {
        /*    """
                                            if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, iblockdata.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
        *///?}
        source.replace("WitherBoss/dropCustomDeathLoot(DamageSource, int, boolean)/type_cast", """
                ItemEntity entityitem = this.spawnAtLocation(new net.minecraft.world.item.ItemStack(Items.NETHER_STAR), 0, ItemEntity::setExtendedLifetime); // Paper - Restore vanilla drops behavior; spawnAtLocation returns null so modify the item entity with a consumer
        """);
        source.replace("after WitherBoss/dropCustomDeathLoot(DamageSource, int, boolean)/not_equal_to", "after WitherBoss/dropCustomDeathLoot(DamageSource, int, boolean)/call setExtendedLifetime", """
                    entityitem.setExtendedLifetime(); // Paper - diff on change
        """);
        source.replace("head WitherBoss/canChangeDimensions()/block", "tail WitherBoss/canChangeDimensions()", """
                return super.canChangeDimensions() && canPortal; // Paper
        """);
        source.replace("head WitherBoss/canBeAffected(MobEffectInstance)/block", "tail WitherBoss/canBeAffected(MobEffectInstance)",
        //? if >= 1.20.6 {
            """
                return effect.is(MobEffects.WITHER) && this.level().paperConfig().entities.mobEffects.immuneToWitherEffect.wither ? false : super.canBeAffected(effect); // Paper - Add config for mobs immune to default effects
        """);
        //?} else {
        /*    """
                return effect.getEffect() == MobEffects.WITHER && this.level().paperConfig().entities.mobEffects.immuneToWitherEffect.wither ? false : super.canBeAffected(effect); // Paper - Add config for mobs immune to default effects
        """);
        *///?}
    }
}
