package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderCrystal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityEnderCrystal", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end

        """);
        source.insert("after EntityEnderCrystal/b", """
            public boolean generatedByDragonFight = false; // Paper - Fix invulnerable end crystals
        """);
        source.replace("EntityEnderCrystal/tick()/call a", """
                        // CraftBukkit start
                        if (!CraftEventFactory.callBlockIgniteEvent(this.world, blockposition, this).isCancelled()) {
                            this.world.setTypeUpdate(blockposition, BlockFireAbstract.a((IBlockAccess) this.world, blockposition));
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityEnderCrystal/tick()/if [2/2]", """
                    // Paper start - Fix invulnerable end crystals
                    if (this.world.paperConfig.fixInvulnerableEndCrystalExploit && this.generatedByDragonFight && this.isInvulnerable()) {
                        if ((this.origin.getWorld() != null && !((WorldServer) this.world).uuid.equals(this.origin.getWorld().getUID()))
                            || ((WorldServer) this.world).getDragonBattle() == null
                            || ((WorldServer) this.world).getDragonBattle().respawnPhase == null
                            || ((WorldServer) this.world).getDragonBattle().respawnPhase.ordinal() > net.minecraft.world.level.dimension.end.EnumDragonRespawn.SUMMONING_DRAGON.ordinal()) {
                            this.setInvulnerable(false);
                            this.setBeamTarget(null);
                        }
                    }
                    // Paper end
        """);
        source.insert("tail EntityEnderCrystal/saveData(NBTTagCompound)", """
                if (this.generatedByDragonFight) nbttagcompound.setBoolean("Paper.GeneratedByDragonFight", this.generatedByDragonFight); // Paper - Fix invulnerable end crystals
        """);
        source.insert("after EntityEnderCrystal/loadData(NBTTagCompound)/if [2/2]", """
                if (nbttagcompound.hasKeyOfType("Paper.GeneratedByDragonFight", 1)) this.generatedByDragonFight = nbttagcompound.getBoolean("Paper.GeneratedByDragonFight"); // Paper - Fix invulnerable end crystals
        """);
        source.insert("before EntityEnderCrystal/damageEntity(DamageSource, float)/call die", """
                        // CraftBukkit start - All non-living entities need this
                        if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f, false)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityEnderCrystal/damageEntity(DamageSource, float)/type_cast", """
                            // CraftBukkit start
                            ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 6.0F, false);
                            this.world.getServer().getPluginManager().callEvent(event);
                            if (event.isCancelled()) {
                                this.dead = false;
                                return false;
                            }
                            this.world.createExplosion(this, this.locX(), this.locY(), this.locZ(), event.getRadius(), event.getFire(), Explosion.Effect.DESTROY);
                            // CraftBukkit end
        """);
    }
}
