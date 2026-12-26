package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLiving implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        // CraftBukkit start
        import java.util.ArrayList;
        import com.google.common.base.Function;
        import com.google.common.collect.Lists;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.attribute.CraftAttributeMap;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.LivingEntity;
        import org.bukkit.entity.Player;
        import org.bukkit.event.entity.EntityDamageEvent;
        import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.EntityResurrectEvent;
        import org.bukkit.event.entity.EntityTeleportEvent;
        import org.bukkit.event.player.PlayerItemConsumeEvent;
        // CraftBukkit end

        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.replace("after EntityLiving/killer", "before EntityLiving/aU", """
            public int lastDamageByPlayerTime; // Paper - public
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
        source.insert("before EntityLiving/bF()", """
            public boolean canBreatheUnderwater() { return this.bF(); } // Paper - OBFHELPER
        """);
        source.replace("EntityLiving/U()/call bF", """
                        if (!this.canBreatheUnderwater() && !this.hasEffect(MobEffects.WATER_BREATHING) && !flag1) { // Paper - Use obfhelper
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
        source.replace("before EntityLiving/bG()/equal_to", "before EntityLiving/bG()/i", """
                if (this.deathTicks >= 20 && !this.dead) { // CraftBukkit - (this.deathTicks == 20) -> (this.deathTicks >= 20 && !this.dead)
        """);
        source.replace("before EntityLiving/bG()/conditional_or", "after EntityLiving/bG()/call getExpValue", """
                    // CraftBukkit start - Update getExpReward() above if the removed if() changes!
                    i = this.expToDrop;
                    while (i > 0) {
                        int j = EntityExperienceOrb.getOrbValue(i);
        """);
        source.replace("EntityLiving/bG()/while_loop", """
                        i -= j;
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY, this.locZ, j));
        """);
        source.insert("after EntityLiving/bG()/if [2/2]", """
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
        source.insert("after EntityLiving/a(NBTTagCompound)/if [2/7]", """

                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxHealth")) {
                    NBTBase nbtbase = nbttagcompound.get("Bukkit.MaxHealth");
                    if (nbtbase.getTypeId() == 5) {
                        this.getAttributeInstance(GenericAttributes.maxHealth).setValue(((NBTTagFloat) nbtbase).asDouble());
                    } else if (nbtbase.getTypeId() == 3) {
                        this.getAttributeInstance(GenericAttributes.maxHealth).setValue(((NBTTagInt) nbtbase).asDouble());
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
        source.insert("before EntityLiving/tickPotionEffects()/try", """
                isTickingEffects = true; // CraftBukkit
        """);
        source.insert("after EntityLiving/tickPotionEffects()/try", """
                // CraftBukkit start
                isTickingEffects = false;
                for (Object e : effectsToProcess) {
                    if (e instanceof MobEffect) {
                        addEffect((MobEffect) e);
                    } else {
                        removeEffect((MobEffectList) e);
                    }
                }
                effectsToProcess.clear();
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
                        if (false && (damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && !this.getEquipment(EnumItemSlot.HEAD).isEmpty()) {
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/flag", """
                        boolean flag = f > 0.0F && this.applyBlockingModifier(damagesource); // Copied from below
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/call applyBlockingModifier", "before EntityLiving/damageEntity(DamageSource, float)/call damageShield", """
                        // CraftBukkit - Moved into damageEntity0(DamageSource, float)
                        if (false && f > 0.0F && this.applyBlockingModifier(damagesource)) {
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [13/32]", """
                                this.forceExplosionKnockback = true; // CraftBukkit - SPIGOT-949 - for vanilla consistency, cooldown does not prevent explosion knockback
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/minus [1/5]", """
                            // CraftBukkit start
                            if (!this.damageEntity0(damagesource, f - this.lastDamage)) {
                                return false;
                            }
                            // CraftBukkit end
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [14/32]", """
                            // CraftBukkit start
                            if (!this.damageEntity0(damagesource, f)) {
                                return false;
                            }
        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/assignment [8/21]", "before EntityLiving/damageEntity(DamageSource, float)/assignment [9/21]", """
                            // this.damageEntity0(damagesource, f);
                            // CraftBukkit end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/if [7/21]", """

                        // CraftBukkit start
                        if(this instanceof EntityAnimal){
                            ((EntityAnimal)this).resetLove();\s
                            if(this instanceof EntityTameableAnimal){
                                ((EntityTameableAnimal)this).getGoalSit().setSitting(false);
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/if [16/25]", """
                        boolean knockbackCancelled = world.paperConfig.disableExplosionKnockback && damagesource.isExplosion() && this instanceof EntityHuman; // Paper - Disable explosion knockback
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [23/32]", """
                                if (!knockbackCancelled) // Paper - Disable explosion knockback
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/if [13/21]", """

                        if (knockbackCancelled) this.world.broadcastEntityEffect(this, (byte) 2); // Paper - Disable explosion knockback
        """);
        source.insert("before EntityLiving/d(DamageSource)/j", """
                    // CraftBukkit start
                    ItemStack itemstack = ItemStack.a;
        """);
        source.replace("after EntityLiving/d(DamageSource)/enumhand", "after EntityLiving/d(DamageSource)/itemstack", """
                        itemstack = this.b(enumhand);
        """);
        source.replace("after EntityLiving/d(DamageSource)/equal_to", "before EntityLiving/d(DamageSource)/assignment", """
                            // itemstack.subtract(1);
        """);
        source.insert("before EntityLiving/d(DamageSource)/if [3/4]", """
                    EntityResurrectEvent event = new EntityResurrectEvent((LivingEntity) this.getBukkitEntity());
                    event.setCancelled(!flag);
                    this.world.getServer().getPluginManager().callEvent(event);
                    flag = !event.isCancelled();

        """);
        source.insert("before EntityLiving/d(DamageSource)/instance_of", """
                        itemstack.subtract(1);
                        // CraftBukkit end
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
                            if ((damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && !EntityLiving.this.getEquipment(EnumItemSlot.HEAD).isEmpty()) {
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
                            return -((EntityLiving.this.applyBlockingModifier(damagesource)) ? f : 0.0);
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

                    // Apply blocking code // PAIL: steal from above
                    if (event.getDamage(DamageModifier.BLOCKING) < 0) {
                        this.damageShield((float) -event.getDamage(DamageModifier.BLOCKING));
                        Entity entity = damagesource.i();

                        if (entity instanceof EntityLiving) {
                            this.c((EntityLiving) entity);
                        }
                    }

                    absorptionModifier = (float) -event.getDamage(DamageModifier.ABSORPTION);
                    this.setAbsorptionHearts(Math.max(this.getAbsorptionHearts() - absorptionModifier, 0.0F));
                    if (f > 0 || !human) {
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

                        return true;
                    } else {
                        return (event.getDamage(DamageModifier.BLOCKING) < 0) ? false : originalDamage > 0;
                        // CraftBukkit end
        """);
        source.insert("tail EntityLiving/damageEntity0(DamageSource, float)", """
                return false; // CraftBukkit
        """);
        source.insert("before EntityLiving/cc()", """
            public final int getStuckArrows() { return this.cc(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/f(int)", """
            public final void setStuckArrows(int arrows) { this.f(arrows); } // Paper - OBFHELPER
        """);
        source.insert("after EntityLiving/getAttributeMap()/assignment", """
                    this.craftAttributes = new CraftAttributeMap(attributeMap); // CraftBukkit
        """);
        source.insert("after EntityLiving/g(float, float)/call cH", """
                        if (world.paperConfig.elytraHitWallDamage) { // Paper start - Toggleable Elytra Wall Damage
        """);
        source.insert("after EntityLiving/g(float, float)/if [16/30]", """
                        } // Paper end - Elyta Wall Damage if statement
        """);
        source.insert("before EntityLiving/g(float, float)/call setFlag", """
                            if (getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) // CraftBukkit
        """);
        source.replace("after EntityLiving/A_()/if [14/14]", "tail EntityLiving/A_()", "");
        source.insert("before EntityLiving/r()/call setFlag", """
                    if (flag != this.getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, flag).isCancelled()) // CraftBukkit
        """);
        source.replace("before EntityLiving/ct()/block [7/7]", "before EntityLiving/ct()/entity", """
                    numCollisions = Math.max(0, numCollisions - world.paperConfig.maxCollisionsPerEntity); // Paper
                    for (j = 0; j < list.size() && numCollisions < world.paperConfig.maxCollisionsPerEntity; ++j) { // Paper
        """);
        source.insert("after EntityLiving/ct()/entity", """
                        entity.numCollisions++; // Paper
                        numCollisions++; // Paper
        """);
        source.replace("head EntityLiving/isInteractable()", "tail EntityLiving/isInteractable()", """
                return !this.dead && this.collides; // CraftBukkit
        """);
        source.replace("head EntityLiving/isCollidable()", "tail EntityLiving/isCollidable()", """
                return this.isAlive() && !this.m_() && this.collides; // CraftBukkit
        """);
        source.replace("head EntityLiving/setAbsorptionHearts(float)", "after EntityLiving/setAbsorptionHearts(float)/less_than", """
                if (f < 0.0F || Float.isNaN(f)) { // Paper
        """);
        source.insert("after EntityLiving/v()/call isEmpty", """
                    PlayerItemConsumeEvent event = null; // Paper
        """);
        source.replace("EntityLiving/v()/call cz", """
                    // CraftBukkit start - fire PlayerItemConsumeEvent
                    ItemStack itemstack;
                    if (this instanceof EntityPlayer) {
                        org.bukkit.inventory.ItemStack craftItem = CraftItemStack.asBukkitCopy(this.activeItem);
                        event = new PlayerItemConsumeEvent((Player) this.getBukkitEntity(), craftItem); // Paper
                        world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            // Update client
                            ((EntityPlayer) this).getBukkitEntity().updateInventory();
                            ((EntityPlayer) this).getBukkitEntity().updateScaledHealth();
                            return;
                        }

                        itemstack = (craftItem.equals(event.getItem())) ? this.activeItem.a(this.world, this) : CraftItemStack.asNMSCopy(event.getItem()).a(world, this);
                    } else {
                        itemstack = this.activeItem.a(this.world, this);
                    }

                    // Paper start - save the default replacement item and change it if necessary
                    final ItemStack defaultReplacement = itemstack;
                    if (event != null && event.getReplacement() != null) {
                        itemstack = CraftItemStack.asNMSCopy(event.getReplacement());
                    }
                    // Paper end

                    this.a(this.cz(), itemstack);
                    // CraftBukkit end
        """);
        source.insert("after EntityLiving/v()/call cF", """

                    // Paper start - if the replacement is anything but the default, update the client inventory
                    if (this instanceof EntityPlayer && !com.google.common.base.Objects.equal(defaultReplacement, itemstack)) {
                        ((EntityPlayer) this).getBukkitEntity().updateInventory();
                    }
        """);
        source.replace("head EntityLiving/j(double, double, double)/block [6/11]", "tail EntityLiving/j(double, double, double)/block [7/11]", """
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
        source.insert("after EntityLiving/j(double, double, double)/if [4/6]", """
                        // CraftBukkit end
        """);
    }
}
