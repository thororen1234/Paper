package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLiving implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import java.util.ArrayList;
        import com.google.common.base.Function;
        import com.google.common.collect.Lists;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.attribute.CraftAttributeMap;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.Player;
        import org.bukkit.event.entity.EntityDamageEvent;
        import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.EntityTeleportEvent;
        import org.bukkit.event.player.PlayerItemConsumeEvent;
        // CraftBukkit end

        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.insert("after EntityLiving/bG", """
            // CraftBukkit start
            public int expToDrop;
            public int maxAirTicks = 300;
            boolean forceDrops;
            ArrayList<org.bukkit.inventory.ItemStack> drops = new ArrayList<org.bukkit.inventory.ItemStack>();
            public org.bukkit.craftbukkit.attribute.CraftAttributeMap craftAttributes;
            public boolean collides = true;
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
                this.datawatcher.set(EntityLiving.HEALTH, (float) this.getAttributeInstance(GenericAttributes.maxHealth).getValue());
        """);
        source.replace("EntityLiving/a(double, boolean, IBlockData, BlockPosition)/new_array", """
                        // CraftBukkit start - visiblity api
                        if (this instanceof EntityPlayer) {
                            ((WorldServer) this.world).sendParticles((EntityPlayer) this, EnumParticle.BLOCK_DUST, false, this.locX, this.locY, this.locZ, i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D, new int[] { Block.getCombinedId(iblockdata)});
                        } else {
                            ((WorldServer) this.world).a(EnumParticle.BLOCK_DUST, this.locX, this.locY, this.locZ, i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D, new int[] { Block.getCombinedId(iblockdata)});
                        }
                        // CraftBukkit end
        """);
        source.replace("after EntityLiving/U()/block [9/26]", "tail EntityLiving/U()/block [14/26]", """
                        // CraftBukkit start - Only set if needed to work around a DataWatcher inefficiency
                        if (this.getAirTicks() != 300) {
                            this.setAirTicks(maxAirTicks);
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/b(BlockPosition)", """
            // CraftBukkit start
            public int getExpReward() {
                int exp = this.getExpValue(this.killer);

                if (!this.world.isClientSide && (this.lastDamageByPlayerTime > 0 || this.alwaysGivesExp()) && this.isDropExperience() && this.world.getGameRules().getBoolean("doMobLoot")) {
                    return exp;
                } else {
                    return 0;
                }
            }
            // CraftBukkit end

        """);
        source.replace("before EntityLiving/bF()/equal_to", "before EntityLiving/bF()/i", """
                if (this.deathTicks >= 20 && !this.dead) { // CraftBukkit - (this.deathTicks == 20) -> (this.deathTicks >= 20 && !this.dead)
        """);
        source.replace("before EntityLiving/bF()/conditional_or", "after EntityLiving/bF()/call getExpValue", """
                    // CraftBukkit start - Update getExpReward() above if the removed if() changes!
                    i = this.expToDrop;
                    while (i > 0) {
                        int j = EntityExperienceOrb.getOrbValue(i);
        """);
        source.replace("EntityLiving/bF()/while_loop", """
                        i -= j;
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY, this.locZ, j));
        """);
        source.insert("after EntityLiving/bF()/if [2/2]", """
                    this.expToDrop = 0;
                    // CraftBukkit end
        """);
        source.replace("head EntityLiving/a(NBTTagCompound)", "before EntityLiving/a(NBTTagCompound)/conditional_and", """
                // Paper start - jvm keeps optimizing the setter
                float absorptionAmount = nbttagcompound.getFloat("AbsorptionAmount");
                if (Float.isNaN(absorptionAmount)) {
                    absorptionAmount = 0;
                }
                this.setAbsorptionHearts(absorptionAmount);
                // Paper end
        """);
        source.insert("after EntityLiving/a(NBTTagCompound)/if [2/6]", """

                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxHealth")) {
                    NBTBase nbtbase = nbttagcompound.get("Bukkit.MaxHealth");
                    if (nbtbase.getTypeId() == 5) {
                        this.getAttributeInstance(GenericAttributes.maxHealth).setValue(((NBTTagFloat) nbtbase).h()); // PAIL: rename
                    } else if (nbtbase.getTypeId() == 3) {
                        this.getAttributeInstance(GenericAttributes.maxHealth).setValue(((NBTTagInt) nbtbase).h()); // PAIL: rename
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before EntityLiving/tickPotionEffects()", """
            // CraftBukkit start
            private boolean isTickingEffects = false;
            private List<Object> effectsToProcess = Lists.newArrayList();
            // CraftBukkit end

        """);
        source.insert("before EntityLiving/tickPotionEffects()/while_loop", """
                isTickingEffects = true; // CraftBukkit
        """);
        source.insert("after EntityLiving/tickPotionEffects()/while_loop", """
                // CraftBukkit start
                isTickingEffects = false;
                for (Object e : effectsToProcess) {
                    if (e instanceof MobEffect) {
                        addEffect((MobEffect) e);
                    } else {
                        removeEffect((MobEffectList) e);
                    }
                }
                // CraftBukkit end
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
        source.insert("head EntityLiving/c(MobEffectList)/block", """
                // CraftBukkit start
                if (isTickingEffects) {
                    effectsToProcess.add(mobeffectlist);
                    return null;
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
                // Paper start - Forward
                heal(f, regainReason, false);
            }

            public void heal(float f, EntityRegainHealthEvent.RegainReason regainReason, boolean isFastRegen) {
                // Paper end
        """);
        source.replace("EntityLiving/heal(float)/plus", """
                    EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), f, regainReason, isFastRegen); // Paper - Add isFastRegen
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
                // Paper start
                if (Float.isNaN(f)) { f = getMaxHealth(); if (this.valid) {
                    System.err.println("[NAN-HEALTH] " + getName() + " had NaN health set");
                } } // Paper end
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

                    this.datawatcher.set(EntityLiving.HEALTH, Float.valueOf(player.getScaledHealth()));
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/equal_to", """
                        // CraftBukkit - Moved into damageEntity0(DamageSource, float)
                        if (false && (damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && this.getEquipment(EnumItemSlot.HEAD) != null) {
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/flag", """
                        boolean flag = f > 0.0F && this.d(damagesource); // Copied from below
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/call d", """
                        // CraftBukkit - Moved into damageEntity0(DamageSource, float)
                        if (false && f > 0.0F && this.d(damagesource)) {
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [14/32]", """
                                this.forceExplosionKnockback = true; // CraftBukkit - SPIGOT-949 - for vanilla consistency, cooldown does not prevent explosion knockback
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/minus [2/6]", """
                            // CraftBukkit start
                            if (!this.damageEntity0(damagesource, f - this.lastDamage)) {
                                return false;
                            }
                            // CraftBukkit end
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [15/32]", """
                            // CraftBukkit start
                            if (!this.damageEntity0(damagesource, f)) {
                                return false;
                            }
        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/assignment [8/21]", "before EntityLiving/damageEntity(DamageSource, float)/assignment [9/21]", """
                            // this.damageEntity0(damagesource, f);
                            // CraftBukkit end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/if [7/20]", """

                        // CraftBukkit start
                        if(this instanceof EntityAnimal){
                            ((EntityAnimal)this).resetLove();\s
                            if(this instanceof EntityTameableAnimal){
                                ((EntityTameableAnimal)this).getGoalSit().setSitting(false);
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/if [16/24]", """
                        boolean knockbackCancelled = world.paperConfig.disableExplosionKnockback && damagesource.isExplosion() && this instanceof EntityHuman; // Paper - Disable explosion knockback
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [24/32]", """
                                if (!knockbackCancelled) // Paper - Disable explosion knockback
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/if [13/20]", """

                        if (knockbackCancelled) this.world.broadcastEntityEffect(this, (byte) 2); // Paper - Disable explosion knockback
        """);
        source.insert("after EntityLiving/die(DamageSource)/call a", """
                            // CraftBukkit start - Call death event
                            CraftEventFactory.callEntityDeathEvent(this, this.drops);
                            this.drops = new ArrayList<org.bukkit.inventory.ItemStack>();
                        } else {
                            CraftEventFactory.callEntityDeathEvent(this);
                            // CraftBukkit end
        """);
        source.insert("after EntityLiving/e(float, float)/greater_than", """
                    // CraftBukkit start
                    if (!this.damageEntity(DamageSource.FALL, (float) i)) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("before EntityLiving/e(float, float)/call damageEntity", "before EntityLiving/e(float, float)/j", """
                    // this.damageEntity(DamageSource.FALL, (float) i); // CraftBukkit - moved up
        """);
        source.replace("after EntityLiving/applyArmorModifier(DamageSource, float)/parenthesized", "before EntityLiving/applyArmorModifier(DamageSource, float)/call a", """
                    // this.damageArmor(f); // CraftBukkit - Moved into damageEntity0(DamageSource, float)
        """);
        source.replace("before EntityLiving/applyMagicModifier(DamageSource, float)/not_equal_to", "before EntityLiving/applyMagicModifier(DamageSource, float)/plus", """
                    // CraftBukkit - Moved to damageEntity0(DamageSource, float)
                    if (false && this.hasEffect(MobEffects.RESISTANCE) && damagesource != DamageSource.OUT_OF_WORLD) {
        """);
        source.replace("before EntityLiving/damageEntity0(DamageSource, float)", "after EntityLiving/damageEntity0(DamageSource, float)/f1", """
            // CraftBukkit start
            protected boolean damageEntity0(final DamageSource damagesource, float f) { // void -> boolean, add final
               if (!this.isInvulnerable(damagesource)) {
                    final boolean human = this instanceof EntityHuman;
                    float originalDamage = f;
                    Function<Double, Double> hardHat = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            if ((damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && EntityLiving.this.getEquipment(EnumItemSlot.HEAD) != null) {
                                return -(f - (f * 0.75F));
        """);
        source.replace("before EntityLiving/damageEntity0(DamageSource, float)/call max", "before EntityLiving/damageEntity0(DamageSource, float)/f2", """
                            }
                            return -0.0;
                        }
                    };
                    float hardHatModifier = hardHat.apply((double) f).floatValue();
                    f += hardHatModifier;

                    Function<Double, Double> blocking = new Function<Double, Double>() {
                        @Override
                        public Double apply(Double f) {
                            return -((EntityLiving.this.d(damagesource)) ? ((damagesource.a()) ? f : (f - (f * 0.33F))) : 0.0); // PAIL: rename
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
                            if (!damagesource.isStarvation() && EntityLiving.this.hasEffect(MobEffects.RESISTANCE) && damagesource != DamageSource.OUT_OF_WORLD) {
                                int i = (EntityLiving.this.getEffect(MobEffects.RESISTANCE).getAmplifier() + 1) * 5;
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
                    if ((damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && this.getEquipment(EnumItemSlot.HEAD) != null) {
                        this.getEquipment(EnumItemSlot.HEAD).damage((int) (event.getDamage() * 4.0F + this.random.nextFloat() * event.getDamage() * 2.0F), this);
                    }

                    // Apply damage to armor
                    if (!damagesource.ignoresArmor()) {
                        float armorDamage = (float) (event.getDamage() + event.getDamage(DamageModifier.BLOCKING) + event.getDamage(DamageModifier.HARD_HAT));
                        this.damageArmor(armorDamage);
                    }

                    // Apply blocking code
                    if (event.getDamage(DamageModifier.BLOCKING) < 0) {
                        this.k((float) event.getDamage()); // PAIL: rename
                        if (damagesource.i() instanceof EntityLiving) {// PAIL: rename
                            ((EntityLiving) damagesource.i()).a(EntityLiving.this, 0.5F, EntityLiving.this.locX - damagesource.i().locX, EntityLiving.this.locZ - damagesource.i().locZ);
                        }
                        if (f <= 0) {
                            return false;
                        }
                    }

                    absorptionModifier = (float) -event.getDamage(DamageModifier.ABSORPTION);
                    this.setAbsorptionHearts(Math.max(this.getAbsorptionHearts() - absorptionModifier, 0.0F));
                    if (f > 0) {
                        if (human) {
                            // PAIL: Be sure to drag all this code from the EntityHuman subclass each update.
                            ((EntityHuman) this).applyExhaustion(damagesource.getExhaustionCost());
                            if (f < 3.4028235E37F) {
                                ((EntityHuman) this).a(StatisticList.z, Math.round(f * 10.0F));
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("after EntityLiving/damageEntity0(DamageSource, float)/call trackDamage", "tail EntityLiving/damageEntity0(DamageSource, float)/block [3/3]", """
                        // CraftBukkit start
                        if (!human) {
                            this.setAbsorptionHearts(this.getAbsorptionHearts() - f);
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityLiving/damageEntity0(DamageSource, float)/if [2/2]", """
                    return true;
        """);
        source.insert("tail EntityLiving/damageEntity0(DamageSource, float)", """
                return false; // CraftBukkit
        """);
        source.insert("before EntityLiving/cb()", """
            public final int getStuckArrows() { return this.cb(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/f(int)", """
            public final void setStuckArrows(int arrows) { this.f(arrows); } // Paper - OBFHELPER
        """);
        source.insert("after EntityLiving/getAttributeMap()/assignment", """
                    this.craftAttributes = new CraftAttributeMap(br); // CraftBukkit // PAIL: rename
        """);
        source.insert("before EntityLiving/a(EnumHand, ItemStack)", """
            public void setHeldItem(EnumHand enumhand, @Nullable ItemStack itemstack) { a(enumhand, itemstack); } // Paper - OBFHELPER
        """);
        source.insert("after EntityLiving/g(float, float)/call cG", """
                        if(world.paperConfig.elytraHitWallDamage) { // Paper start - Toggleable Elytra Wall Damage
        """);
        source.insert("after EntityLiving/g(float, float)/if [16/30]", """
                        } // Paper end - Elyta Wall Damage if statement
        """);
        source.insert("before EntityLiving/g(float, float)/call setFlag", """
                            if (getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) // CraftBukkit
        """);
        source.replace("after EntityLiving/m()/if [14/14]", "tail EntityLiving/m()", "");
        source.insert("before EntityLiving/r()/call setFlag", """
                    if (flag != this.getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, flag).isCancelled()) // CraftBukkit
        """);
        source.replace("EntityLiving/cs()/i", """
                        numCollisions = Math.max(0, numCollisions - world.spigotConfig.maxCollisionsPerEntity); // Spigot
                        for (int i = 0; i < list.size() && numCollisions < world.spigotConfig.maxCollisionsPerEntity; ++i) {
        """);
        source.insert("before EntityLiving/cs()/call C", """
                        // Spigot start
                        entity.numCollisions++;
                        numCollisions++;
                        // Spigot end
        """);
        source.replace("head EntityLiving/isInteractable()", "tail EntityLiving/isInteractable()", """
                return !this.dead && this.collides; // CraftBukkit
        """);
        source.replace("head EntityLiving/isCollidable()", "tail EntityLiving/isCollidable()", """
                return !this.dead && this.collides; // CraftBukkit
        """);
        source.replace("head EntityLiving/setAbsorptionHearts(float)", "after EntityLiving/setAbsorptionHearts(float)/less_than", """
                if (f < 0.0F || Float.isNaN(f)) { // Paper
        """);
        source.replace("EntityLiving/v()/itemstack", """
                    // CraftBukkit start - fire PlayerItemConsumeEvent
                    org.bukkit.inventory.ItemStack craftItem = CraftItemStack.asBukkitCopy(this.bo); // PAIL: rename
                    PlayerItemConsumeEvent event = new PlayerItemConsumeEvent((Player) this.getBukkitEntity(), craftItem);
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        // Update client
                        if (this instanceof EntityPlayer) {
                            ((EntityPlayer) this).getBukkitEntity().updateInventory();
                            ((EntityPlayer) this).getBukkitEntity().updateScaledHealth();
                        }
                        return;
                    }

                    ItemStack itemstack = (craftItem.equals(event.getItem())) ? this.bo.a(this.world, this) : CraftItemStack.asNMSCopy(event.getItem()).a(world, this);
                    // CraftBukkit end

                    // Paper start - save the default replacement item and change it if necessary
                    final ItemStack defaultReplacement = itemstack;
                    if (event.getReplacement() != null) {
                        itemstack = CraftItemStack.asNMSCopy(event.getReplacement());
                    }
                    // Paper end
        """);
        source.insert("after EntityLiving/v()/call cE", """

                    // Paper start - if the replacement is anything but the default, update the client inventory
                    if (this instanceof EntityPlayer && !com.google.common.base.Objects.equal(defaultReplacement, itemstack)) {
                        ((EntityPlayer) this).getBukkitEntity().updateInventory();
                    }
        """);
        source.replace("head EntityLiving/k(double, double, double)/block [6/11]", "tail EntityLiving/k(double, double, double)/block [7/11]", """
                        // CraftBukkit start - Teleport event
                        // this.enderTeleportTo(this.locX, this.locY, this.locZ);
                        EntityTeleportEvent teleport = new EntityTeleportEvent(this.getBukkitEntity(), new Location(this.world.getWorld(), d3, d4, d5), new Location(this.world.getWorld(), this.locX, this.locY, this.locZ));
                        this.world.getServer().getPluginManager().callEvent(teleport);
                        if (!teleport.isCancelled()) {
                            Location to = teleport.getTo();
                            this.enderTeleportTo(to.getX(), to.getY(), to.getZ());
                            if (world.getCubes(this, this.getBoundingBox()).isEmpty() && !world.containsLiquid(this.getBoundingBox())) {
                                flag = true;
                            }
        """);
        source.insert("after EntityLiving/k(double, double, double)/if [4/6]", """
                        // CraftBukkit end
        """);
    }
}
