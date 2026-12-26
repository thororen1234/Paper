package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndCrystal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EndCrystal/time", """
            public boolean generatedByDragonFight = false; // Paper - Fix invulnerable end crystals
        """);
        source.insert("before EndCrystal/tick()/call getState", """
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(this.level(), blockPos, this).isCancelled()) { // Paper
        """);
        source.insert("after EndCrystal/tick()/call getState", """
                        } // Paper
        """);
        source.insert("tail EndCrystal/tick()", """

                // Paper start - Fix invulnerable end crystals
                if (this.level().paperConfig().unsupportedSettings.fixInvulnerableEndCrystalExploit && this.generatedByDragonFight && this.isInvulnerable()) {
                    if (!java.util.Objects.equals(((ServerLevel) this.level()).uuid, this.getOriginWorld())
                        || ((ServerLevel) this.level()).getDragonFight() == null
                        || ((ServerLevel) this.level()).getDragonFight().respawnStage == null
                        || ((ServerLevel) this.level()).getDragonFight().respawnStage.ordinal() > net.minecraft.world.level.dimension.end.DragonRespawnAnimation.SUMMONING_DRAGON.ordinal()) {
                        this.setInvulnerable(false);
                        this.setBeamTarget(null);
                    }
                }
                // Paper end - Fix invulnerable end crystals
        """);
        source.insert("tail EndCrystal/addAdditionalSaveData(CompoundTag)", """
                if (this.generatedByDragonFight) compound.putBoolean("Paper.GeneratedByDragonFight", this.generatedByDragonFight); // Paper - Fix invulnerable end crystals
        """);
        source.insert("tail EndCrystal/readAdditionalSaveData(CompoundTag)", """
                if (compound.contains("Paper.GeneratedByDragonFight", 1)) this.generatedByDragonFight = compound.getBoolean("Paper.GeneratedByDragonFight"); // Paper - Fix invulnerable end crystals
        """);
        source.replace("EndCrystal/hurtServer(ServerLevel, DamageSource, float)/use Entity", """
                        // CraftBukkit start - All non-living entities need this
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, false)) {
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
                            level.explode(this, damageSource1, null, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.BLOCK);
                        } else {
                            this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // Paper - add Bukkit remove cause
                            // CraftBukkit end
        """);
    }
}
