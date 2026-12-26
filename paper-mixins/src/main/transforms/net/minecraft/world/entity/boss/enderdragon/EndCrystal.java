package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndCrystal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EndCrystal/time", "    public boolean generatedByDragonFight = false; // Paper - Fix invulnerable end crystals\n");
        source.insert("before EndCrystal/tick()/call getState", """
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(serverLevel, pos, this).isCancelled()) { // Paper
        """);
        source.insert("after EndCrystal/tick()/call getState", "                } // Paper\n");
        source.insert("tail EndCrystal/tick()", """

                // Paper start - Fix invulnerable end crystals
                if (this.level().paperConfig().unsupportedSettings.fixInvulnerableEndCrystalExploit && this.generatedByDragonFight && this.isInvulnerable()) {
                    if (!java.util.Objects.equals(((ServerLevel) this.level()).uuid, this.originWorld)
                        || ((ServerLevel) this.level()).getDragonFight() == null
                        || ((ServerLevel) this.level()).getDragonFight().respawnStage == null
                        || ((ServerLevel) this.level()).getDragonFight().respawnStage.ordinal() > net.minecraft.world.level.dimension.end.DragonRespawnStage.SUMMONING_DRAGON.ordinal()) {
                        this.setPermanentlyInvulnerable(false);
                        this.setBeamTarget(null);
                    }
                }
                // Paper end - Fix invulnerable end crystals
        """);
        source.insert("after EndCrystal/addAdditionalSaveData(ValueOutput)/call putBoolean", """
                output.putBoolean("Paper.GeneratedByDragonFight", this.generatedByDragonFight); // Paper - Fix invulnerable end crystals
        """);
        source.insert("after EndCrystal/readAdditionalSaveData(ValueInput)/call getBooleanOr", """
                this.generatedByDragonFight = input.getBooleanOr("Paper.GeneratedByDragonFight", false); // Paper - Fix invulnerable end crystals
        """);
        source.replace("EndCrystal/hurtServer(ServerLevel, DamageSource, float)/call remove", """
                    // CraftBukkit start - All non-living entities need this
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, source, damage, false)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.replace("EndCrystal/hurtServer(ServerLevel, DamageSource, float)/call getX", """
                        // CraftBukkit start
                        org.bukkit.event.entity.ExplosionPrimeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callExplosionPrimeEvent(this, 6.0F, false);
                        if (event.isCancelled()) {
                            return false;
                        }

                        this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.EXPLODE); // Paper - add Bukkit remove cause
                        level.explode(this, damageSource, null, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.BLOCK);
                    } else {
                        this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // Paper - add Bukkit remove cause
                        // CraftBukkit end
        """);
    }
}
