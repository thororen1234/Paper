package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLiving implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityLiving", """
        // CraftBukkit start
        import java.util.ArrayList;
        import com.google.common.base.Function;
        import com.google.common.collect.Lists;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.LivingEntity;
        import org.bukkit.entity.Vehicle;
        import org.bukkit.event.entity.EntityDamageEvent;
        import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.vehicle.VehicleExitEvent;
        // CraftBukkit end

        import co.aikar.timings.SpigotTimings; // Spigot

        // PaperSpigot start
        import org.bukkit.Bukkit;
        import org.spigotmc.event.entity.EntityDismountEvent;
        // PaperSpigot end

        """);
        source.replace("after EntityLiving/c", "before EntityLiving/effects", """
            public CombatTracker combatTracker = new CombatTracker(this);
        """);
        source.insert("after EntityLiving/bo", """
            // CraftBukkit start
            public int expToDrop;
            public int maxAirTicks = 300;
            ArrayList<org.bukkit.inventory.ItemStack> drops = null;
            // CraftBukkit end
            // Spigot start
            public void inactiveTick()
            {
                super.inactiveTick();
                ++this.ticksFarFromPlayer; // Above all the floats
            }
            // Spigot end
        """);
        source.replace("EntityLiving/<init>(World)/call setHealth", """
                // CraftBukkit - setHealth(getMaxHealth()) inlined and simplified to skip the instanceof check for EntityPlayer, as getBukkitEntity() is not initialized in constructor
                this.datawatcher.watch(6, (float) this.getAttributeInstance(GenericAttributes.maxHealth).getValue());
        """);
        source.replace("EntityLiving/a(double, boolean, Block, BlockPosition)/new_array", """
                        // CraftBukkit start - visiblity api
                        if (this instanceof EntityPlayer) {
                            ((WorldServer) this.world).sendParticles((EntityPlayer) this, EnumParticle.BLOCK_DUST, false, this.locX, this.locY, this.locZ, i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D, new int[] { Block.getCombinedId(iblockdata)});
                        } else {
                            ((WorldServer) this.world).a(EnumParticle.BLOCK_DUST, this.locX, this.locY, this.locZ, i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D, new int[] { Block.getCombinedId(iblockdata)});
                        }
                        // CraftBukkit end
        """);
        source.replace("after EntityLiving/K()/block [8/23]", "tail EntityLiving/K()/block [13/23]", """
                        // CraftBukkit start - Only set if needed to work around a DataWatcher inefficiency
                        if (this.getAirTicks() != 300) {
                            this.setAirTicks(maxAirTicks);
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/isBaby()", """
            // CraftBukkit start
            public int getExpReward() {
                int exp = this.getExpValue(this.killer);

                if (!this.world.isClientSide && (this.lastDamageByPlayerTime > 0 || this.alwaysGivesExp()) && this.ba() && this.world.getGameRules().getBoolean("doMobLoot")) {
                    return exp;
                } else {
                    return 0;
                }
            }
            // CraftBukkit end

        """);
        source.replace("before EntityLiving/aZ()/equal_to", "before EntityLiving/aZ()/i", """
                if (this.deathTicks >= 20 && !this.dead) { // CraftBukkit - (this.deathTicks == 20) -> (this.deathTicks >= 20 && !this.dead)
        """);
        source.replace("before EntityLiving/aZ()/call ba", "after EntityLiving/aZ()/while_loop", """
                    // CraftBukkit start - Update getExpReward() above if the removed if() changes!
                    i = this.expToDrop;
                    while (i > 0) {
                        int j = EntityExperienceOrb.getOrbValue(i);
                        i -= j;
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY, this.locZ, j));
        """);
        source.insert("after EntityLiving/aZ()/if [2/2]", """
                    this.expToDrop = 0;
                    // CraftBukkit end
        """);
        source.insert("before EntityLiving/a(NBTTagCompound)/if [4/7]", """
                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxHealth")) {
                    NBTBase nbtbase = nbttagcompound.get("Bukkit.MaxHealth");
                    if (nbtbase.getTypeId() == 5) {
                        this.getAttributeInstance(GenericAttributes.maxHealth).setValue((double) ((NBTTagFloat) nbtbase).c());
                    } else if (nbtbase.getTypeId() == 3) {
                        this.getAttributeInstance(GenericAttributes.maxHealth).setValue((double) ((NBTTagInt) nbtbase).d());
                    }
                }
                // CraftBukkit end

        """);
        source.insert("before EntityLiving/bi()", """
            // CraftBukkit start
            private boolean isTickingEffects = false;
            private List<Object> effectsToProcess = Lists.newArrayList();
            // CraftBukkit end

        """);
        source.insert("before EntityLiving/bi()/while_loop", """
                isTickingEffects = true; // CraftBukkit
        """);
        source.insert("after EntityLiving/bi()/while_loop", """
                // CraftBukkit start
                isTickingEffects = false;
                for (Object e : effectsToProcess) {
                    if (e instanceof MobEffect) {
                        addEffect((MobEffect) e);
                    } else {
                        removeEffect((Integer) e);
                    }
                }
                // CraftBukkit end
        """);
        source.replace("head EntityLiving/hasEffect(int)", "tail EntityLiving/hasEffect(int)", """
                // CraftBukkit - Add size check for efficiency
                return this.effects.size() != 0 && this.effects.containsKey(Integer.valueOf(i));
        """);
        source.insert("head EntityLiving/addEffect(MobEffect)", """
                org.spigotmc.AsyncCatcher.catchOp( "effect add"); // Spigot
                // CraftBukkit start
                if (isTickingEffects) {
                    effectsToProcess.add(mobeffect);
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("head EntityLiving/removeEffect(int)", """
                // CraftBukkit start
                if (isTickingEffects) {
                    effectsToProcess.add(i);
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("before EntityLiving/heal(float)", """
            // CraftBukkit start - Delegate so we can handle providing a reason for health being regained
        """);
        source.insert("head EntityLiving/heal(float)", """
                heal(f, EntityRegainHealthEvent.RegainReason.CUSTOM);
            }

            public void heal(float f, EntityRegainHealthEvent.RegainReason regainReason) {
        """);
        source.replace("EntityLiving/heal(float)/plus", """
                    EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), f, regainReason);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        this.setHealth((float) (this.getHealth() + event.getAmount()));
                    }
                    // CraftBukkit end
        """);
        source.insert("head EntityLiving/getHealth()", """
                // CraftBukkit start - Use unscaled health
                if (this instanceof EntityPlayer) {
                    return (float) ((EntityPlayer) this).getBukkitEntity().getHealth();
                }
                // CraftBukkit end
        """);
        source.insert("head EntityLiving/setHealth(float)", """
                // CraftBukkit start - Handle scaled health
                if (this instanceof EntityPlayer) {
                    org.bukkit.craftbukkit.entity.CraftPlayer player = ((EntityPlayer) this).getBukkitEntity();
                    // Squeeze
                    if (f < 0.0F) {
                        player.setRealHealth(0.0D);
                    } else if (f > player.getMaxHealth()) {
                        player.setRealHealth(player.getMaxHealth());
                    } else {
                        player.setRealHealth(f);
                    }

                    this.datawatcher.watch(6, Float.valueOf(player.getScaledHealth()));
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/equal_to", """
                        // CraftBukkit - Moved into d(DamageSource, float)
                        if (false && (damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && this.getEquipment(4) != null) {
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [10/25]", """
                                this.forceExplosionKnockback = true; // CraftBukkit - SPIGOT-949 - for vanilla consistency, cooldown does not prevent explosion knockback
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/minus [1/5]", """
                            // CraftBukkit start
                            if (!this.d(damagesource, f - this.lastDamage)) {
                                return false;
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/block [9/25]", """
                            // CraftBukkit start
                            float previousHealth = this.getHealth();
                            if (!this.d(damagesource, f)) {
                                return false;
                            }
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/call d [2/2]", "before EntityLiving/damageEntity(DamageSource, float)/access av", """
                            // CraftBukkit end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/if [4/15]", """

                        // CraftBukkit start
                        if(this instanceof EntityAnimal){
                            ((EntityAnimal)this).cq();
                            if(this instanceof EntityTameableAnimal){
                                ((EntityTameableAnimal)this).getGoalSit().setSitting(false);
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/if [13/18]", "before EntityLiving/damageEntity(DamageSource, float)/call broadcastEntityEffect", """
                        // PaperSpigot start - Disable explosion knockback
                        boolean knockbackCancelled = false;
                        if (flag && !(knockbackCancelled = world.paperSpigotConfig.disableExplosionKnockback && damagesource.isExplosion() && this instanceof EntityHuman)) {
                        // PaperSpigot end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/if [10/15]", """

                        if (knockbackCancelled) this.world.broadcastEntityEffect(this, (byte) 2); // PaperSpigot
        """);
        source.insert("after EntityLiving/die(DamageSource)/call ba", """
                        this.drops = new ArrayList<org.bukkit.inventory.ItemStack>(); // CraftBukkit - Setup drop capture
        \s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s
        """);
        source.insert("after EntityLiving/die(DamageSource)/if [6/6]", """
                        // CraftBukkit start - Call death event
                        CraftEventFactory.callEntityDeathEvent(this, this.drops);
                        this.drops = null;
                    } else {
                        CraftEventFactory.callEntityDeathEvent(this);
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/e(float, float)/call n", """
                    // CraftBukkit start
                    if (!this.damageEntity(DamageSource.FALL, (float) i)) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("after EntityLiving/e(float, float)/call n", "before EntityLiving/e(float, float)/j", """
                    // this.damageEntity(DamageSource.FALL, (float) i); // CraftBukkit - moved up
        """);
        source.replace("before EntityLiving/applyArmorModifier(DamageSource, float)/call damageArmor", "before EntityLiving/applyArmorModifier(DamageSource, float)/divide", """
                    // this.damageArmor(f); // CraftBukkit - Moved into d(DamageSource, float)
        """);
        source.replace("after EntityLiving/applyMagicModifier(DamageSource, float)/f1", "before EntityLiving/applyMagicModifier(DamageSource, float)/plus", """
        \s\s\s\s\s\s\s\s\s\s\s\s
                    // CraftBukkit - Moved to d(DamageSource, float)
                    if (false && this.hasEffect(MobEffectList.RESISTANCE) && damagesource != DamageSource.OUT_OF_WORLD) {
        """);
        source.replace("before EntityLiving/d(DamageSource, float)", "after EntityLiving/d(DamageSource, float)/f1", """
            // CraftBukkit start
            protected boolean d(final DamageSource damagesource, float f) { // void -> boolean, add final
               if (!this.isInvulnerable(damagesource)) {
                    final boolean human = this instanceof EntityHuman;
                    float originalDamage = f;
                    Function<Double, Double> hardHat = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            if ((damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && EntityLiving.this.getEquipment(4) != null) {
                                return -(f - (f * 0.75F));
                            }
                            return -0.0;
                        }
                    };
                    float hardHatModifier = hardHat.apply((double) f).floatValue();
                    f += hardHatModifier;
        """);
        source.replace("before EntityLiving/d(DamageSource, float)/call max", "before EntityLiving/d(DamageSource, float)/not_equal_to", """
                    Function<Double, Double> blocking = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            if (human) {
                                if (!damagesource.ignoresArmor() && ((EntityHuman) EntityLiving.this).isBlocking() && f > 0.0F) {
                                    return -(f - ((1.0F + f) * 0.5F));
                                }
                            }
                            return -0.0;
                        }
                    };
                    float blockingModifier = blocking.apply((double) f).floatValue();
                    f += blockingModifier;

                    Function<Double, Double> armor = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            return -(f - EntityLiving.this.applyArmorModifier(damagesource, f.floatValue()));
                        }
                    };
                    float armorModifier = armor.apply((double) f).floatValue();
                    f += armorModifier;

                    Function<Double, Double> resistance = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            if (!damagesource.isStarvation() && EntityLiving.this.hasEffect(MobEffectList.RESISTANCE) && damagesource != DamageSource.OUT_OF_WORLD) {
                                int i = (EntityLiving.this.getEffect(MobEffectList.RESISTANCE).getAmplifier() + 1) * 5;
                                int j = 25 - i;
                                float f1 = f.floatValue() * (float) j;
                                return -(f - (f1 / 25.0F));
                            }
                            return -0.0;
                        }
                    };
                    float resistanceModifier = resistance.apply((double) f).floatValue();
                    f += resistanceModifier;

                    Function<Double, Double> magic = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            return -(f - EntityLiving.this.applyMagicModifier(damagesource, f.floatValue()));
                        }
                    };
                    float magicModifier = magic.apply((double) f).floatValue();
                    f += magicModifier;

                    Function<Double, Double> absorption = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            return -(Math.max(f - Math.max(f - EntityLiving.this.getAbsorptionHearts(), 0.0F), 0.0F));
                        }
                    };
                    float absorptionModifier = absorption.apply((double) f).floatValue();

                    EntityDamageEvent event = CraftEventFactory.handleLivingEntityDamageEvent(this, damagesource, originalDamage, hardHatModifier, blockingModifier, armorModifier, resistanceModifier, magicModifier, absorptionModifier, hardHat, blocking, armor, resistance, magic, absorption);
                    if (event.isCancelled()) {
                        return false;
                    }

                    f = (float) event.getFinalDamage();

                    // Apply damage to helmet
                    if ((damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && this.getEquipment(4) != null) {
                        this.getEquipment(4).damage((int) (event.getDamage() * 4.0F + this.random.nextFloat() * event.getDamage() * 2.0F), this);
                    }

                    // Apply damage to armor
                    if (!damagesource.ignoresArmor()) {
                        float armorDamage = (float) (event.getDamage() + event.getDamage(DamageModifier.BLOCKING) + event.getDamage(DamageModifier.HARD_HAT));
                        this.damageArmor(armorDamage);
                    }

                    absorptionModifier = (float) -event.getDamage(DamageModifier.ABSORPTION);
                    this.setAbsorptionHearts(Math.max(this.getAbsorptionHearts() - absorptionModifier, 0.0F));
        """);
        source.insert("before EntityLiving/d(DamageSource, float)/f2", """
                        if (human) {
                            // PAIL: Be sure to drag all this code from the EntityHuman subclass each update.
                            ((EntityHuman) this).applyExhaustion(damagesource.getExhaustionCost());
                            if (f < 3.4028235E37F) {
                                ((EntityHuman) this).a(StatisticList.x, Math.round(f * 10.0F));
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityLiving/d(DamageSource, float)/call a", """
                        // CraftBukkit start
                        if (human) {
                            return true;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityLiving/d(DamageSource, float)/if [2/2]", """
                    return true; // CraftBukkit
        """);
        source.insert("tail EntityLiving/d(DamageSource, float)", """
                return false; // CraftBukkit
        """);
        source.replace("EntityLiving/t_()/divide", """
                    // CraftBukkit - Math -> TrigMath
                    f1 = (float) org.bukkit.craftbukkit.TrigMath.atan2(d1, d0) * 180.0F / 3.1415927F - 90.0F;
        """);
        source.replace("before EntityLiving/bL()/if", "before EntityLiving/bL()/i", """
                if (this.ad() && !list.isEmpty()) { // Spigot: Add this.ad() condition
                    numCollisions -= world.spigotConfig.maxCollisionsPerEntity; // Spigot
        """);
        source.insert("after EntityLiving/bL()/i", """
                        if (numCollisions > world.spigotConfig.maxCollisionsPerEntity) { break; } // Spigot
        """);
        source.insert("before EntityLiving/bL()/call s", """
                        // TODO better check now?
                        // CraftBukkit start - Only handle mob (non-player) collisions every other tick
                        if (entity instanceof EntityLiving && !(this instanceof EntityPlayer) && this.ticksLived % 2 == 0) {
                            continue;
                        }
                        // CraftBukkit end

                        entity.numCollisions++; // Spigot
                        numCollisions++; // Spigot
        """);
        source.insert("after EntityLiving/bL()/for_loop", """
                    numCollisions = 0; // Spigot
        """);
        source.insert("after EntityLiving/mount(Entity)/equal_to", """
                    // CraftBukkit start
                    Entity originalVehicle = this.vehicle;
                    if ((this.bukkitEntity instanceof LivingEntity) && (this.vehicle.getBukkitEntity() instanceof Vehicle)) {
                        VehicleExitEvent event = new VehicleExitEvent((Vehicle) this.vehicle.getBukkitEntity(), (LivingEntity) this.bukkitEntity);
                        getBukkitEntity().getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled() || vehicle != originalVehicle) {
                            return;
                        }
                    }
                    // CraftBukkit end
                    // PaperSpigot start - make dismountEvent cancellable
                    EntityDismountEvent dismountEvent = new EntityDismountEvent(this.getBukkitEntity(), this.vehicle.getBukkitEntity()); // Spigot
                    Bukkit.getPluginManager().callEvent(dismountEvent);
                    if (dismountEvent.isCancelled()) return;
                    // PaperSpigot end

        """);
    }
}
