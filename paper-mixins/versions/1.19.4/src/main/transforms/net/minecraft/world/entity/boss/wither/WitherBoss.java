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
                            for (ServerPlayer player : level.spigotConfig.witherSpawnSoundRadius > 0 ? ((ServerLevel) level).players() : level.getServer().getPlayerList().players) { // Paper
        """);
        source.replace("WitherBoss/customServerAiStep()/call defaultBlockState", """
                                            if (CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, iblockdata.getFluidState().createLegacyBlock()).isCancelled()) { // Paper
        """);
        source.replace("head WitherBoss/canChangeDimensions()/block", "tail WitherBoss/canChangeDimensions()", """
                return super.canChangeDimensions() && canPortal; // Paper
        """);
        source.replace("head WitherBoss/canBeAffected(MobEffectInstance)/block", "tail WitherBoss/canBeAffected(MobEffectInstance)", """
                return effect.getEffect() == MobEffects.WITHER && this.level.paperConfig().entities.mobEffects.immuneToWitherEffect.wither ? false : super.canBeAffected(effect); // Paper
        """);
    }
}
