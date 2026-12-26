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
        source.insert("after WitherBoss/registerGoals()/new_array", """
                if(this.level.paperConfig.fixWitherTargetingBug) this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false, null)); // Paper - Fix MC-29274
        """);
        source.replace("before WitherBoss/customServerAiStep()/viewDistance", "after WitherBoss/customServerAiStep()/player", """
                            //int viewDistance = ((WorldServer) this.world).getServer().getViewDistance() * 16; // Paper - updated to use worlds actual view distance incase we have to uncomment this due to removal of player view distance API
                            for (ServerPlayer player : (List<ServerPlayer>)this.level.players()) {
                                final int viewDistance = player.getViewDistance(); // TODO apply view distance api patch
        """);
        source.replace("head WitherBoss/canChangeDimensions()/block", "tail WitherBoss/canChangeDimensions()", """
                return super.canChangeDimensions() && canPortal; // Paper
        """);
        source.replace("head WitherBoss/canBeAffected(MobEffectInstance)/block", "tail WitherBoss/canBeAffected(MobEffectInstance)", """
                return effect.getEffect() == MobEffects.WITHER && this.level.paperConfig.witherImmuneToWitherEffect ? false : super.canBeAffected(effect); // Paper
        """);
    }
}
