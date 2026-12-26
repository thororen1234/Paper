package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLiving implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access base", """
        import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent; // Paper
        """);
        source.insert("after access DynamicOps", """
        import io.papermc.paper.event.entity.EntityMoveEvent;
        """);
        source.insert("before access Vec3D", """
        import net.minecraft.world.phys.MovingObjectPositionEntity;
        """);
        source.insert("after use org", """

        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.HashSet;
        import java.util.Set;
        import com.google.common.base.Function;
        import net.minecraft.nbt.NBTTagFloat;
        import net.minecraft.nbt.NBTTagInt;
        import net.minecraft.world.entity.animal.EntityAnimal;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.attribute.CraftAttributeMap;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.LivingEntity;
        import org.bukkit.entity.Player;
        import org.bukkit.event.entity.ArrowBodyCountChangeEvent;
        import org.bukkit.event.entity.EntityDamageEvent;
        import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
        import org.bukkit.event.entity.EntityPotionEffectEvent;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.EntityResurrectEvent;
        import org.bukkit.event.entity.EntityTeleportEvent;
        import org.bukkit.event.player.PlayerItemConsumeEvent;
        // CraftBukkit end

        """);
        source.replace("EntityLiving/ap", """
            public float ap; public final float getHurtDirection() { return ap; } public final void setHurtDirection(float hurtDirection) { this.ap = hurtDirection; } // Paper - OBFHELPER
        """);
        source.replace("after EntityLiving/killer", "before EntityLiving/killed", """
            public int lastDamageByPlayerTime; // Paper - protected -> public
        """);
        source.replace("after EntityLiving/aN", "after EntityLiving/aO", """
            protected int aO;protected int getKillCount() { return this.aO; } // Paper - OBFHELPER
        """);
        source.replace("before EntityLiving/jumping", "before EntityLiving/aR", """
            public boolean jumping; // Paper protected -> public
        """);
        source.replace("after EntityLiving/bw", "after EntityLiving/bd", """
            public ItemStack activeItem; // Paper - public
            protected int bd; protected final int getEatTimeTicks() { return this.bd; } protected final void setEatTimeTicks(int value) { this.bd = value; } // Paper - OBFHELPER
        """);
        source.insert("after EntityLiving/bg", """
            // CraftBukkit start
            public int expToDrop;
            public int maxAirTicks = 300;
            public boolean forceDrops;
            public ArrayList<org.bukkit.inventory.ItemStack> drops = new ArrayList<org.bukkit.inventory.ItemStack>();
            public final org.bukkit.craftbukkit.attribute.CraftAttributeMap craftAttributes;
            public boolean collides = true;
            public Set<UUID> collidableExemptions = new HashSet<>();
            public boolean canPickUpLoot;
            public org.bukkit.craftbukkit.entity.CraftLivingEntity getBukkitLivingEntity() { return (org.bukkit.craftbukkit.entity.CraftLivingEntity) super.getBukkitEntity(); } // Paper
            public boolean silentDeath = false; // Paper - mark entity as dying silently for cancellable death event

            @Override
            public float getBukkitYaw() {
                return getHeadRotation();
            }
            // CraftBukkit end
            // Spigot start
            public void inactiveTick()
            {
                super.inactiveTick();
                ++this.ticksFarFromPlayer; // Above all the floats
            }
            // Spigot end
        """);
        source.replace("EntityLiving/<init>(EntityTypes<? extends EntityLiving>, World)/call setHealth", """
                this.craftAttributes = new CraftAttributeMap(attributeMap); // CraftBukkit
                // CraftBukkit - setHealth(getMaxHealth()) inlined and simplified to skip the instanceof check for EntityPlayer, as getBukkitEntity() is not initialized in constructor
                this.datawatcher.set(EntityLiving.HEALTH, (float) this.getAttributeInstance(GenericAttributes.MAX_HEALTH).getValue());
        """);
        source.replace("EntityLiving/a(double, boolean, IBlockData, BlockPosition)/call locX", """
                        // CraftBukkit start - visiblity api
                        if (this instanceof EntityPlayer) {
                            ((WorldServer) this.world).sendParticles((EntityPlayer) this, new ParticleParamBlock(Particles.BLOCK, iblockdata), this.locX(), this.locY(), this.locZ(), i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D, false);
                        } else {
                            ((WorldServer) this.world).a(new ParticleParamBlock(Particles.BLOCK, iblockdata), this.locX(), this.locY(), this.locZ(), i, 0.0D, 0.0D, 0.0D, 0.15000000596046448D);
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/cM()", """
            public boolean canBreatheUnderwater() { return this.cM(); } // Paper - OBFHELPER
        """);
        source.replace("EntityLiving/entityBaseTick()/call cM", """
                        if (!this.canBreatheUnderwater() && !MobEffectUtil.c(this) && !flag1) {  // Paper - use OBFHELPER so it can be overridden
        """);
        source.replace("before EntityLiving/cU()/if", "after EntityLiving/cU()/equal_to", """
                if (this.deathTicks >= 20 && !this.dead) { // CraftBukkit - (this.deathTicks == 20) -> (this.deathTicks >= 20 && !this.dead)
        """);
        source.replace("head EntityLiving/playEquipSound(ItemStack)", "after EntityLiving/playEquipSound(ItemStack)/call isEmpty", """
                // CraftBukkit start
                this.playEquipSound(itemstack, false);
            }

            protected void playEquipSound(ItemStack itemstack, boolean silent) {
                if (!itemstack.isEmpty() && !silent) {
                    // CraftBukkit end
        """);
        source.replace("after EntityLiving/loadData(NBTTagCompound)/modifiers", "after EntityLiving/loadData(NBTTagCompound)/call setAbsorptionHearts", """
                // Paper start - jvm keeps optimizing the setter
                float absorptionAmount = nbttagcompound.getFloat("AbsorptionAmount");
                if (Float.isNaN(absorptionAmount)) {
                    absorptionAmount = 0;
                }
                this.setAbsorptionHearts(absorptionAmount);
                // Paper end
        """);
        source.insert("before EntityLiving/loadData(NBTTagCompound)/if [4/10]", """
                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxHealth")) {
                    NBTBase nbtbase = nbttagcompound.get("Bukkit.MaxHealth");
                    if (nbtbase.getTypeId() == 5) {
                        this.getAttributeInstance(GenericAttributes.MAX_HEALTH).setValue(((NBTTagFloat) nbtbase).asDouble());
                    } else if (nbtbase.getTypeId() == 3) {
                        this.getAttributeInstance(GenericAttributes.MAX_HEALTH).setValue(((NBTTagInt) nbtbase).asDouble());
                    }
                }
                // CraftBukkit end

        """);
        source.insert("before EntityLiving/loadData(NBTTagCompound)/flag", """
                    if (!world.paperConfig.nonPlayerEntitiesOnScoreboards && !(this instanceof EntityHuman)) { scoreboardteam = null; } // Paper
        """);
        source.insert("before EntityLiving/tickPotionEffects()", """
            // CraftBukkit start
            private boolean isTickingEffects = false;
            private List<ProcessableEffect> effectsToProcess = Lists.newArrayList();

            private static class ProcessableEffect {

                private MobEffectList type;
                private MobEffect effect;
                private final EntityPotionEffectEvent.Cause cause;

                private ProcessableEffect(MobEffect effect, EntityPotionEffectEvent.Cause cause) {
                    this.effect = effect;
                    this.cause = cause;
                }

                private ProcessableEffect(MobEffectList type, EntityPotionEffectEvent.Cause cause) {
                    this.type = type;
                    this.cause = cause;
                }
            }
            // CraftBukkit end

        """);
        source.insert("before EntityLiving/tickPotionEffects()/try", """
                isTickingEffects = true; // CraftBukkit
        """);
        source.insert("before EntityLiving/tickPotionEffects()/call remove", """
                                // CraftBukkit start
                                EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, mobeffect, null, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.EXPIRATION);
                                if (event.isCancelled()) {
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.insert("after EntityLiving/tickPotionEffects()/try", """
                // CraftBukkit start
                isTickingEffects = false;
                for (ProcessableEffect e : effectsToProcess) {
                    if (e.effect != null) {
                        addEffect(e.effect, e.cause);
                    } else {
                        removeEffect(e.type, e.cause);
                    }
                }
                effectsToProcess.clear();
                // CraftBukkit end
        """);
        source.insert("before EntityLiving/removeAllEffects()", """
            // CraftBukkit start
        """);
        source.insert("head EntityLiving/removeAllEffects()", """
                return removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public boolean removeAllEffects(EntityPotionEffectEvent.Cause cause) {
                // CraftBukkit end
        """);
        source.replace("EntityLiving/removeAllEffects()/call b", """
                        // CraftBukkit start
                        MobEffect effect = (MobEffect) iterator.next();
                        EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, effect, null, cause, EntityPotionEffectEvent.Action.CLEARED);
                        if (event.isCancelled()) {
                            continue;
                        }
                        this.b(effect);
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/addEffect(MobEffect)", """
            // CraftBukkit start
        """);
        source.insert("head EntityLiving/addEffect(MobEffect)", """
                return addEffect(mobeffect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public boolean addEffect(MobEffect mobeffect, EntityPotionEffectEvent.Cause cause) {
                org.spigotmc.AsyncCatcher.catchOp("effect add"); // Spigot
                if (isTickingEffects) {
                    effectsToProcess.add(new ProcessableEffect(mobeffect, cause));
                    return true;
                }
                // CraftBukkit end

        """);
        source.insert("before EntityLiving/addEffect(MobEffect)/equal_to", """
                    // CraftBukkit start
                    boolean override = false;
                    if (mobeffect1 != null) {
                        override = new MobEffect(mobeffect1).b(mobeffect);
                    }

                    EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, mobeffect1, mobeffect, cause, override);
                    if (event.isCancelled()) {
                        return false;
                    }
                    // CraftBukkit end

        """);
        source.replace("EntityLiving/addEffect(MobEffect)/call b", """
                        // CraftBukkit start
                    } else if (event.isOverride()) {
                        mobeffect1.b(mobeffect);
        """);
        source.insert("after EntityLiving/addEffect(MobEffect)/call a [2/2]", """
                        // CraftBukkit end
        """);
        source.insert("before EntityLiving/c(MobEffectList)", """
            // CraftBukkit start
        """);
        source.insert("head EntityLiving/c(MobEffectList)/block", """
                return c(mobeffectlist, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            @Nullable
            public MobEffect c(@Nullable MobEffectList mobeffectlist, EntityPotionEffectEvent.Cause cause) {
                if (isTickingEffects) {
                    effectsToProcess.add(new ProcessableEffect(mobeffectlist, cause));
                    return null;
                }

                MobEffect effect = this.effects.get(mobeffectlist);
                if (effect == null) {
                    return null;
                }

                EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, effect, null, cause);
                if (event.isCancelled()) {
                    return null;
                }

        """);
        source.replace("head EntityLiving/removeEffect(MobEffectList)", "after EntityLiving/removeEffect(MobEffectList)/call c", """
                return removeEffect(mobeffectlist, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public boolean removeEffect(MobEffectList mobeffectlist, EntityPotionEffectEvent.Cause cause) {
                MobEffect mobeffect = this.c(mobeffectlist, cause);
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
                    EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), f, regainReason, isFastRegen); // Paper
                    // Suppress during worldgen
                    if (this.valid) {
                        this.world.getServer().getPluginManager().callEvent(event);
                    }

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

                    player.updateScaledHealth(false);
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/if [3/33]", "head EntityLiving/damageEntity(DamageSource, float)/block [4/42]", """
                } else if (this.dead || this.killed || this.getHealth() <= 0.0F) { // CraftBukkit - Don't allow entities that got set to dead/killed elsewhere to get damaged and die
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/call isEmpty", """
                    // CraftBukkit - Moved into damageEntity0(DamageSource, float)
                    if (false && (damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && !this.getEquipment(EnumItemSlot.HEAD).isEmpty()) {
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/flag", "before EntityLiving/damageEntity(DamageSource, float)/f2", """
                    boolean flag = f > 0.0F && this.applyBlockingModifier(damagesource); // Copied from below
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/call applyBlockingModifier", "before EntityLiving/damageEntity(DamageSource, float)/call damageShield", """
                    // CraftBukkit - Moved into damageEntity0(DamageSource, float)
                    if (false && f > 0.0F && this.applyBlockingModifier(damagesource)) {
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/if [10/33]", "before EntityLiving/damageEntity(DamageSource, float)/less_than_equal", """
                    if ((float) this.noDamageTicks > (float) this.maxNoDamageTicks / 2.0F) { // CraftBukkit - restore use of maxNoDamageTicks
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/less_than_equal", """
                            this.forceExplosionKnockback = true; // CraftBukkit - SPIGOT-949 - for vanilla consistency, cooldown does not prevent explosion knockback
        """);
        source.replace("EntityLiving/damageEntity(DamageSource, float)/minus [1/5]", """
                        // CraftBukkit start
                        if (!this.damageEntity0(damagesource, f - this.lastDamage)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.insert("head EntityLiving/damageEntity(DamageSource, float)/block [15/42]", """
                        // CraftBukkit start
                        if (!this.damageEntity0(damagesource, f)) {
                            return false;
                        }
        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/assignment [8/27]", "before EntityLiving/damageEntity(DamageSource, float)/assignment [10/27]", """
                        this.noDamageTicks = this.maxNoDamageTicks; // CraftBukkit - restore use of maxNoDamageTicks
                        // this.damageEntity0(damagesource, f);
                        // CraftBukkit end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/if [7/26]", """

                    // CraftBukkit start
                    if (this instanceof EntityAnimal) {
                        ((EntityAnimal) this).resetLove();
                        if (this instanceof EntityTameableAnimal) {
                            ((EntityTameableAnimal) this).setWillSit(false);
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/if [18/33]", """
                    boolean knockbackCancelled = world.paperConfig.disableExplosionKnockback && damagesource.isExplosion() && this instanceof EntityHuman; // Paper - Disable explosion knockback
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/expression_statement [33/47]", """
                            if (!knockbackCancelled) // Paper - Disable explosion knockback
        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/call d", "tail EntityLiving/damageEntity(DamageSource, float)/block [32/42]", """
                            this.doKnockback(0.4F, d0, d1, entity1); // Paper
        """);
        source.insert("before EntityLiving/damageEntity(DamageSource, float)/if [26/33]", """
                    if (knockbackCancelled) this.world.broadcastEntityEffect(this, (byte) 2); // Paper - Disable explosion knockback
        """);
        source.replace("after EntityLiving/damageEntity(DamageSource, float)/call f", "after EntityLiving/damageEntity(DamageSource, float)/soundeffect", """
                            // Paper start - moved into CraftEventFactory event caller for cancellable death event
                            //SoundEffect soundeffect = this.getSoundDeath();
        """);
        source.replace("before EntityLiving/damageEntity(DamageSource, float)/if [28/33]", "after EntityLiving/damageEntity(DamageSource, float)/if [21/26]", """
        //                    if (flag1 && soundeffect != null) {
        //                        this.playSound(soundeffect, this.getSoundVolume(), this.dH());
        //                    }
                            this.silentDeath = !flag1; // mark entity as dying silently
                            // Paper end
        """);
        source.insert("after EntityLiving/damageEntity(DamageSource, float)/call die", """
                            this.silentDeath = false; // Paper - cancellable death event - reset to default
        """);
        source.replace("head EntityLiving/e(EntityLiving)", "tail EntityLiving/e(EntityLiving)", """
                entityliving.doKnockback(0.5F, entityliving.locX() - this.locX(), entityliving.locZ() - this.locZ(), this); // Paper
        """);
        source.insert("before EntityLiving/f(DamageSource)/j", """
                    // CraftBukkit start
                    ItemStack itemstack1 = ItemStack.b;
        """);
        source.replace("after EntityLiving/f(DamageSource)/enumhand", "after EntityLiving/f(DamageSource)/itemstack1", """
                        itemstack1 = this.b(enumhand);
        """);
        source.replace("after EntityLiving/f(DamageSource)/assignment", "before EntityLiving/f(DamageSource)/break", """
                            // itemstack1.subtract(1); // CraftBukkit
        """);
        source.replace("before EntityLiving/f(DamageSource)/if [3/4]", "after EntityLiving/f(DamageSource)/instance_of", """
                    EntityResurrectEvent event = new EntityResurrectEvent((LivingEntity) this.getBukkitEntity());
                    event.setCancelled(itemstack == null);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        if (!itemstack1.isEmpty()) {
                            itemstack1.subtract(1);
                        }
                        if (itemstack != null && this instanceof EntityPlayer) {
                            // CraftBukkit end
        """);
        source.replace("after EntityLiving/f(DamageSource)/float_literal", "before EntityLiving/f(DamageSource)/call broadcastEntityEffect", """
                        // CraftBukkit start
                        this.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM);
                        this.addEffect(new MobEffect(MobEffects.REGENERATION, 900, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM);
                        this.addEffect(new MobEffect(MobEffects.ABSORBTION, 100, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM);
                        this.addEffect(new MobEffect(MobEffects.FIRE_RESISTANCE, 800, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM);
                        // CraftBukkit end
        """);
        source.replace("before EntityLiving/f(DamageSource)/return [2/2]", "tail EntityLiving/f(DamageSource)/block [3/7]", """
                    return !event.isCancelled();
        """);
        source.insert("before EntityLiving/die(DamageSource)/greater_than_equal", """
                    /* // Paper - move down to make death event cancellable - this is the runKillTrigger below
        """);
        source.insert("after EntityLiving/die(DamageSource)/if [3/5]", """
                    */ // Paper
        """);
        source.replace("EntityLiving/die(DamageSource)/call g", """
                    // this.getCombatTracker().g(); // Paper - moved into if below as .reset()
        """);
        source.replace("head EntityLiving/die(DamageSource)/block [6/6]", "tail EntityLiving/die(DamageSource)/block [6/6]", """
                            // entity.a((WorldServer) this.world, this); // Paper - move below into if for onKill
        """);
        source.replace("EntityLiving/die(DamageSource)/call d", """
                        // Paper start
                        org.bukkit.event.entity.EntityDeathEvent deathEvent = this.d(damagesource);
                        if (deathEvent == null || !deathEvent.isCancelled()) {
                            if (this.getKillCount() >= 0 && entityliving != null) {
                                entityliving.runKillTrigger(this, this.getKillCount(), damagesource);
                            }
                            if (this.isSleeping()) {
                                this.entityWakeup();
                            }
                            this.getCombatTracker().reset();
                            if (entity != null) {
                                entity.onKill((WorldServer) this.world, this);
                            }
                        } else {
                            this.killed = false;
                            this.setHealth((float) deathEvent.getReviveHealth());
                        }
                        // Paper end
        """);
        source.insert("before EntityLiving/die(DamageSource)/call broadcastEntityEffect", """
                    if (this.killed) { // Paper
        """);
        source.insert("after EntityLiving/die(DamageSource)/call setPose", """
                    } // Paper
        """);
        source.replace("EntityLiving/f(EntityLiving)/instance_of", """
                    if (this.killed && entityliving instanceof EntityWither) { // Paper
        """);
        source.insert("before EntityLiving/f(EntityLiving)/call addEntity", """
                            // CraftBukkit start
                            org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(this.getBukkitEntity(), (org.bukkit.entity.Item) entityitem.getBukkitEntity());
                            CraftEventFactory.callEvent(event);
                            if (event.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("before EntityLiving/d(DamageSource)", "head EntityLiving/d(DamageSource)", """
            protected org.bukkit.event.entity.EntityDeathEvent processDeath(DamageSource damagesource) { return d(damagesource); } // Paper - OBFHELPER
            protected org.bukkit.event.entity.EntityDeathEvent d(DamageSource damagesource) { // Paper
        """);
        source.insert("before EntityLiving/d(DamageSource)/call cW", """
                this.dropInventory(); // CraftBukkit - from below
        """);
        source.insert("after EntityLiving/d(DamageSource)/if [2/2]", """
                // CraftBukkit start - Call death event
                org.bukkit.event.entity.EntityDeathEvent deathEvent = CraftEventFactory.callEntityDeathEvent(this, this.drops); // Paper
                this.postDeathDropItems(deathEvent); // Paper
                this.drops = new ArrayList<>();
                // CraftBukkit end
        """);
        source.replace("EntityLiving/d(DamageSource)/call dropInventory", """
                // this.dropInventory();// CraftBukkit - moved up
        """);
        source.insert("tail EntityLiving/d(DamageSource)", """
                return deathEvent; // Paper
        """);
        source.insert("head EntityLiving/dropInventory()", """
            protected void postDeathDropItems(org.bukkit.event.entity.EntityDeathEvent event) {} // Paper - method for post death logic that cannot be ran before the event is potentially cancelled

            // CraftBukkit start
            public int getExpReward() {
                if (!this.world.isClientSide && (this.alwaysGivesExp() || this.lastDamageByPlayerTime > 0 && this.isDropExperience() && this.world.getGameRules().getBoolean(GameRules.DO_MOB_LOOT))) {
                    int i = this.getExpValue(this.killer);
                    return i;
                } else {
                    return 0;
                }
            }
            // CraftBukkit end
        """);
        source.replace("head EntityLiving/dropExperience()", "before EntityLiving/dropExperience()/while_loop", """
                // CraftBukkit start - Update getExpReward() above if the removed if() changes!
                if (true) {
                    int i = this.expToDrop;
        """);
        source.replace("EntityLiving/dropExperience()/call locX", """
                        EntityLiving attacker = killer != null ? killer : lastDamager; // Paper
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX(), this.locY(), this.locZ(), j, this instanceof EntityPlayer ? org.bukkit.entity.ExperienceOrb.SpawnReason.PLAYER_DEATH : org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, attacker, this)); // Paper
        """);
        source.insert("after EntityLiving/dropExperience()/while_loop", """
                    this.expToDrop = 0;
        """);
        source.insert("after EntityLiving/dropExperience()/if", """
                // CraftBukkit end
        """);
        source.insert("head EntityLiving/a(float, double, double)", """
                // Paper start - add knockbacking entity parameter
                this.doKnockback(f, d0, d1, null);
            }
            public void doKnockback(float f, double d0, double d1, Entity knockingBackEntity) {
                // Paper end - add knockbacking entity parameter
        """);
        source.insert("after EntityLiving/a(float, double, double)/plus", """

                    // Paper start - call EntityKnockbackByEntityEvent
                    Vec3D currentMot = this.getMot();
                    org.bukkit.util.Vector delta = new org.bukkit.util.Vector(currentMot.x - vec3d.x, currentMot.y - vec3d.y, currentMot.z - vec3d.z);
                    // Restore old velocity to be able to access it in the event
                    this.setMot(vec3d);
                    if (knockingBackEntity == null || new com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent((LivingEntity) getBukkitEntity(), knockingBackEntity.getBukkitEntity(), f, delta).callEvent()) {
                        this.setMot(vec3d.x + delta.getX(), vec3d.y + delta.getY(), vec3d.z + delta.getZ());
                    }
                    // Paper end
        """);
        source.insert("before EntityLiving/getSoundDeath()", """
            public final SoundEffect getDeathSoundEffect() { return this.getSoundDeath(); } // Paper - OBFHELPER
        """);
        source.insert("after EntityLiving/b(float, float)/int_literal", """
                    // CraftBukkit start
                    if (!this.damageEntity(DamageSource.FALL, (float) i)) {
                        return true;
                    }
                    // CraftBukkit end
        """);
        source.replace("EntityLiving/b(float, float)/type_cast", """
                    // this.damageEntity(DamageSource.FALL, (float) i); // CraftBukkit - moved up
        """);
        source.replace("after EntityLiving/applyArmorModifier(DamageSource, float)/parenthesized", "before EntityLiving/applyArmorModifier(DamageSource, float)/call a", """
                    // this.damageArmor(damagesource, f); // CraftBukkit - Moved into damageEntity0(DamageSource, float)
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
        source.replace("before EntityLiving/damageEntity0(DamageSource, float)/call max", "after EntityLiving/damageEntity0(DamageSource, float)/f2", """
                            }
                            return -0.0;
                        }
                    };
                    float hardHatModifier = hardHat.apply((double) f).floatValue();
                    f += hardHatModifier;
        """);
        source.insert("before EntityLiving/damageEntity0(DamageSource, float)/less_than", """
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
                    if (damagesource.getEntity() instanceof EntityHuman) {
                        // Paper start - PlayerAttackEntityCooldownResetEvent
                        if (damagesource.getEntity() instanceof EntityPlayer) {
                            EntityPlayer player = (EntityPlayer) damagesource.getEntity();
                            if (new com.destroystokyo.paper.event.player.PlayerAttackEntityCooldownResetEvent(player.getBukkitEntity(), this.getBukkitEntity(), player.getAttackCooldown(0F)).callEvent()) {
                                player.resetAttackCooldown();
                            }
                        } else {
                            ((EntityHuman) damagesource.getEntity()).resetAttackCooldown();
                        }
                        // Paper end
                    }
                    if (event.isCancelled()) {
                        return false;
                    }

                    f = (float) event.getFinalDamage();

                    // Resistance
                    if (event.getDamage(DamageModifier.RESISTANCE) < 0) {
                        float f3 = (float) -event.getDamage(DamageModifier.RESISTANCE);
                        if (f3 > 0.0F && f3 < 3.4028235E37F) {
                            if (this instanceof EntityPlayer) {
                                ((EntityPlayer) this).a(StatisticList.DAMAGE_RESISTED, Math.round(f3 * 10.0F));
                            } else if (damagesource.getEntity() instanceof EntityPlayer) {
                                ((EntityPlayer) damagesource.getEntity()).a(StatisticList.DAMAGE_DEALT_RESISTED, Math.round(f3 * 10.0F));
                            }
                        }
                    }

                    // Apply damage to helmet
                    if ((damagesource == DamageSource.ANVIL || damagesource == DamageSource.FALLING_BLOCK) && this.getEquipment(EnumItemSlot.HEAD) != null) {
                        this.getEquipment(EnumItemSlot.HEAD).damage((int) (event.getDamage() * 4.0F + this.random.nextFloat() * event.getDamage() * 2.0F), this, (entityliving) -> {
                            entityliving.broadcastItemBreak(EnumItemSlot.HEAD);
                        });
                    }

                    // Apply damage to armor
                    if (!damagesource.ignoresArmor()) {
                        float armorDamage = (float) (event.getDamage() + event.getDamage(DamageModifier.BLOCKING) + event.getDamage(DamageModifier.HARD_HAT));
                        this.damageArmor(damagesource, armorDamage);
                    }

                    // Apply blocking code // PAIL: steal from above
                    if (event.getDamage(DamageModifier.BLOCKING) < 0) {
                        this.world.broadcastEntityEffect(this, (byte) 29); // SPIGOT-4635 - shield damage sound
                        this.damageShield((float) -event.getDamage(DamageModifier.BLOCKING));
                        Entity entity = damagesource.j();

                        if (entity instanceof EntityLiving) {
                            this.shieldBlock((EntityLiving) entity);
                        }
                    }

                    absorptionModifier = (float) -event.getDamage(DamageModifier.ABSORPTION);
                    this.setAbsorptionHearts(Math.max(this.getAbsorptionHearts() - absorptionModifier, 0.0F));
                    float f2 = absorptionModifier;

                    if (f2 > 0.0F && f2 < 3.4028235E37F && this instanceof EntityHuman) {
                        ((EntityHuman) this).a(StatisticList.DAMAGE_ABSORBED, Math.round(f2 * 10.0F));
                    }
        """);
        source.replace("before EntityLiving/damageEntity0(DamageSource, float)/not_equal_to", "before EntityLiving/damageEntity0(DamageSource, float)/f3", """
                    if (f > 0 || !human) {
                        if (human) {
                            // PAIL: Be sure to drag all this code from the EntityHuman subclass each update.
                            ((EntityHuman) this).applyExhaustion(damagesource.getExhaustionCost(), org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.DAMAGED); // CraftBukkit - EntityExhaustionEvent
                            if (f < 3.4028235E37F) {
                                ((EntityHuman) this).a(StatisticList.DAMAGE_TAKEN, Math.round(f * 10.0F));
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("after EntityLiving/damageEntity0(DamageSource, float)/call trackDamage", "tail EntityLiving/damageEntity0(DamageSource, float)/block [4/4]", """
                        // CraftBukkit start
                        if (!human) {
                            this.setAbsorptionHearts(this.getAbsorptionHearts() - f);
                        }

                        return true;
                    } else {
                        // Duplicate triggers if blocking
                        if (event.getDamage(DamageModifier.BLOCKING) < 0) {
                            if (this instanceof EntityPlayer) {
                                CriterionTriggers.h.a((EntityPlayer) this, damagesource, f, originalDamage, true);
                                f2 = (float) -event.getDamage(DamageModifier.BLOCKING);
                                if (f2 > 0.0F && f2 < 3.4028235E37F) {
                                    ((EntityPlayer) this).a(StatisticList.DAMAGE_BLOCKED_BY_SHIELD, Math.round(originalDamage * 10.0F));
                                }
                            }

                            if (damagesource.getEntity() instanceof EntityPlayer) {
                                CriterionTriggers.g.a((EntityPlayer) damagesource.getEntity(), this, damagesource, f, originalDamage, true);
                            }

                            return false;
                        } else {
                            return originalDamage > 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("tail EntityLiving/damageEntity0(DamageSource, float)", """
                return false; // CraftBukkit
        """);
        source.replace("head EntityLiving/setArrowCount(int)", "tail EntityLiving/setArrowCount(int)", """
                // CraftBukkit start
                setArrowCount(i, false);
        """);
        source.insert("after EntityLiving/setArrowCount(int)", """

            public final void setArrowCount(int i, boolean flag) {
                ArrowBodyCountChangeEvent event = CraftEventFactory.callArrowBodyCountChangeEvent(this, getArrowCount(), i, flag);
                if (event.isCancelled()) {
                    return;
                }
                this.datawatcher.set(EntityLiving.ARROWS_IN_BODY, event.getNewAmount());
            }
            // CraftBukkit end
        """);
        source.insert("before EntityLiving/b(EnumHand)", """
            public final ItemStack getItemInHand(EnumHand enumhand) { return this.b(enumhand); } // Paper - OBFHELPER
        """);
        source.insert("head EntityLiving/getEquipment(EnumItemSlot)", """

            // CraftBukkit start
            public void setSlot(EnumItemSlot enumitemslot, ItemStack itemstack, boolean silent) {
                this.setSlot(enumitemslot, itemstack);
            }
            // CraftBukkit end
        """);
        source.insert("before EntityLiving/getSoundVolume()", """
            public final float getDeathSoundVolume() { return this.getSoundVolume(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/dH()", """
            public float getSoundPitch() { return dH();} // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/g(Vec3D)/call setFlag", """
                            if (getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) // CraftBukkit
        """);
        source.replace("after EntityLiving/tick()/if [17/17]", "tail EntityLiving/tick()", "");
        source.insert("before EntityLiving/q()/equal_to", """
                        // Paper start - PlayerArmorChangeEvent
                        if (this instanceof EntityPlayer && enumitemslot.getType() == EnumItemSlot.Function.ARMOR) {
                            final org.bukkit.inventory.ItemStack oldItem = CraftItemStack.asBukkitCopy(itemstack);
                            final org.bukkit.inventory.ItemStack newItem = CraftItemStack.asBukkitCopy(itemstack1);
                            new PlayerArmorChangeEvent((Player) this.getBukkitEntity(), PlayerArmorChangeEvent.SlotType.valueOf(enumitemslot.name()), oldItem, newItem).callEvent();
                        }
                        // Paper end
        """);
        source.insert("after EntityLiving/movementTick()/equal_to", """
                        if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper
        """);
        source.insert("tail EntityLiving/movementTick()/block [17/20]", """
                        } else { this.setJumping(false); } // Paper - setJumping(false) stops a potential loop
        """);
        source.insert("before EntityLiving/movementTick()/new Vec3D", """
                // SpigotTimings.timerEntityAIMove.startTiming(); // Spigot // Paper
        """);
        source.insert("after EntityLiving/movementTick()/new Vec3D", """
                // SpigotTimings.timerEntityAIMove.stopTiming(); // Spigot // Paper
        """);
        source.insert("before EntityLiving/movementTick()/call dO", """
                // Paper start
                if (((WorldServer) world).hasEntityMoveEvent) {
                    if (lastX != locX() || lastY != locY() || lastZ != locZ() || lastYaw != yaw || lastPitch != pitch) {
                        Location from = new Location(world.getWorld(), lastX, lastY, lastZ, lastYaw, lastPitch);
                        Location to = new Location (world.getWorld(), locX(), locY(), locZ(), yaw, pitch);
                        EntityMoveEvent event = new EntityMoveEvent(getBukkitLivingEntity(), from, to.clone());
                        if (!event.callEvent()) {
                            setLocation(from.getX(), from.getY(), from.getZ(), from.getYaw(), from.getPitch());
                        } else if (!to.equals(event.getTo())) {
                            setLocation(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ(), event.getTo().getYaw(), event.getTo().getPitch());
                        }
                    }
                }
                // Paper end
        """);
        source.insert("before EntityLiving/r()/call setFlag", """
                    if (flag != this.getFlag(7) && !CraftEventFactory.callToggleGlideEvent(this, flag).isCancelled()) // CraftBukkit
        """);
        source.replace("head EntityLiving/collideNearby()", "after EntityLiving/collideNearby()/list", """
                // Paper - start don't run getEntities if we're not going to use its result
                int i = this.world.getGameRules().getInt(GameRules.MAX_ENTITY_CRAMMING);
                if (i <= 0 && world.paperConfig.maxCollisionsPerEntity <= 0) {
                    return;
                }
                // Paper - end don't run getEntities if we're not going to use its result
                List<Entity> list = this.world.getEntities(this, this.getBoundingBox(), IEntitySelector.pushable(this, world.paperConfig.fixClimbingBypassingCrammingRule)); // Paper - fix climbing bypassing cramming rule
        """);
        source.replace("EntityLiving/collideNearby()/i", """
                    // Paper - move up
        """);
        source.replace("before EntityLiving/collideNearby()/block [7/7]", "before EntityLiving/collideNearby()/entity", """
                    numCollisions = Math.max(0, numCollisions - world.paperConfig.maxCollisionsPerEntity); // Paper
                    for (j = 0; j < list.size() && numCollisions < world.paperConfig.maxCollisionsPerEntity; ++j) { // Paper
        """);
        source.insert("after EntityLiving/collideNearby()/entity", """
                        entity.numCollisions++; // Paper
                        numCollisions++; // Paper
        """);
        source.replace("before EntityLiving/stopRiding()", "before EntityLiving/stopRiding()/entity", """
            // Paper start
            @Override public void stopRiding() { stopRiding(false); }
            @Override public void stopRiding(boolean suppressCancellation) {
                // Paper end
        """);
        source.replace("before EntityLiving/stopRiding()/call stopRiding", "before EntityLiving/stopRiding()/call a", """
                super.stopRiding(suppressCancellation); // Paper - suppress
                if (entity != null && entity != this.getVehicle() && !this.world.isClientSide && entity.valid) { // Paper - don't process on world gen
        """);
        source.insert("head EntityLiving/hasLineOfSight(Entity)", """
                if (this.world != entity.world) return false; // CraftBukkit - SPIGOT-5675, SPIGOT-5798, MC-149563
        """);
        source.insert("before EntityLiving/hasLineOfSight(Entity)/return", """
                // Paper - diff on change - used in CraftLivingEntity#hasLineOfSight(Location) and CraftWorld#lineOfSightExists
        """);
        source.replace("head EntityLiving/isInteractable()/block", "tail EntityLiving/isInteractable()", """
                return !this.dead && this.collides; // CraftBukkit
            }

            // Paper start
            @Override
            public boolean isCollidable() {
                return this.isCollidable(world.paperConfig.fixClimbingBypassingCrammingRule);
        """);
        source.replace("head EntityLiving/isCollidable()", "tail EntityLiving/isCollidable()", """
            public boolean isCollidable(boolean ignoreClimbing) {
                return this.isAlive() && !this.isSpectator() && (ignoreClimbing || !this.isClimbing()) && this.collides; // CraftBukkit
                // Paper end
        """);
        source.insert("after EntityLiving/isCollidable()", """

            // CraftBukkit start - collidable API
            @Override
            public boolean canCollideWith(Entity entity) {
                return isCollidable() && this.collides != this.collidableExemptions.contains(entity.getUniqueID());
            }
            // CraftBukkit end
        """);
        source.replace("head EntityLiving/setAbsorptionHearts(float)", "after EntityLiving/setAbsorptionHearts(float)/less_than", """
                if (f < 0.0F || Float.isNaN(f)) { // Paper
        """);
        source.insert("before EntityLiving/t()", """
            // Paper start - lag compensate eating
            protected long eatStartTime;
            protected int totalEatTimeTicks;
            // Paper end

        """);
        source.replace("EntityLiving/t()/call m", """
                        // Paper start - lag compensate eating
                        // we add 1 to the expected time to avoid lag compensating when we should not
                        boolean shouldLagCompensate = this.activeItem.getItem().isFood() && this.eatStartTime != -1 && (System.nanoTime() - this.eatStartTime) > ((1 + this.totalEatTimeTicks) * 50 * (1000 * 1000));
                        if ((--this.bd == 0 || shouldLagCompensate) && !this.world.isClientSide && !this.activeItem.m()) {
                            this.setEatTimeTicks(0);
                            // Paper end
        """);
        source.replace("before EntityLiving/c(EnumHand)", "head EntityLiving/c(EnumHand)", """
            // Paper start -- OBFHELPER and forwarder to method with forceUpdate parameter
            public void c(EnumHand enumhand) { this.updateActiveItem(enumhand, false); }
            public void updateActiveItem(EnumHand enumhand, boolean forceUpdate) {
            // Paper end
        """);
        source.replace("EntityLiving/c(EnumHand)/call isEmpty", """
                if (!itemstack.isEmpty() && !this.isHandRaised() || forceUpdate) { // Paper use override flag
        """);
        source.replace("EntityLiving/c(EnumHand)/call k", """
                    // Paper start - lag compensate eating
                    this.bd = this.totalEatTimeTicks = itemstack.k();
                    this.eatStartTime = System.nanoTime();
                    // Paper end
        """);
        source.replace("EntityLiving/a(DataWatcherObject<?>)/int_literal", """
                        // Paper start - lag compensate eating
                        this.bd = this.totalEatTimeTicks = 0;
                        this.eatStartTime = -1L;
                        // Paper end
        """);
        source.insert("after EntityLiving/s()/call isEmpty", """
                        this.updateActiveItem(this.getRaisedHand(), true); // Paper
        """);
        source.replace("EntityLiving/s()/itemstack", """
                        // CraftBukkit start - fire PlayerItemConsumeEvent
                        ItemStack itemstack;
                        PlayerItemConsumeEvent event = null; // Paper
                        if (this instanceof EntityPlayer) {
                            org.bukkit.inventory.ItemStack craftItem = CraftItemStack.asBukkitCopy(this.activeItem);
                            event = new PlayerItemConsumeEvent((Player) this.getBukkitEntity(), craftItem); // Paper
                            world.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                this.clearActiveItem(); // Paper - event is using an item, clear active item to reset its use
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
                        // CraftBukkit end
        """);
        source.insert("after EntityLiving/s()/call clearActiveItem", """
                        // Paper start
                        if (this instanceof EntityPlayer) {
                            ((EntityPlayer) this).getBukkitEntity().updateInventory();
                        }
                        // Paper end
        """);
        source.insert("before EntityLiving/dZ()", """
            public int getItemUseRemainingTime() { return this.dZ(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityLiving/ea()", """
            public int getHandRaisedTime() { return this.ea(); } // Paper - OBFHELPER
        """);
        source.replace("after EntityLiving/clearActiveItem()/access b", "tail EntityLiving/clearActiveItem()", """
                // Paper start - lag compensate eating
                this.bd = this.totalEatTimeTicks = 0;
                this.eatStartTime = -1L;
                // Paper end
        """);
        source.replace("EntityLiving/isBlocking()/minus", """
                    return item.d_(this.activeItem) != EnumAnimation.BLOCK ? false : item.e_(this.activeItem) - this.bd >= getShieldBlockingDelay(); // Paper - shieldBlockingDelay
        """);
        source.insert("head EntityLiving/a(double, double, double, boolean)", """
                // CraftBukkit start
                return safeTeleport(d0, d1, d2, flag, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN).orElse(false);
            }

            public Optional<Boolean> safeTeleport(double d0, double d1, double d2, boolean flag, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause) {
                // CraftBukkit end
        """);
        source.replace("head EntityLiving/a(double, double, double, boolean)/block [6/11]", "before EntityLiving/a(double, double, double, boolean)/call getCubes", """
                        // CraftBukkit start - Teleport event
                        // this.enderTeleportTo(d0, d6, d2);

                        // first set position, to check if the place to teleport is valid
                        this.setPosition(d0, d6, d2);
        """);
        source.insert("after EntityLiving/a(double, double, double, boolean)/if [4/7]", """
                        // now revert and call event if the teleport place is valid
                        this.setPosition(d3, d4, d5);

                        if (flag1) {
                            if (!(this instanceof EntityPlayer)) {
                                EntityTeleportEvent teleport = new EntityTeleportEvent(this.getBukkitEntity(), new Location(this.world.getWorld(), d3, d4, d5), new Location(this.world.getWorld(), d0, d6, d2));
                                this.world.getServer().getPluginManager().callEvent(teleport);
                                if (!teleport.isCancelled()) {
                                    Location to = teleport.getTo();
                                    this.enderTeleportTo(to.getX(), to.getY(), to.getZ());
                                } else {
                                    return Optional.empty();
                                }
                            } else {
                                // player teleport event is called in the underlining code
                                if (((EntityPlayer) this).playerConnection.a(d0, d6, d2, this.yaw, this.pitch, java.util.Collections.emptySet(), cause)) {
                                    return Optional.empty();
                                }
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("before EntityLiving/a(double, double, double, boolean)/use d3", "tail EntityLiving/a(double, double, double, boolean)/block [8/11]", """
                    // this.enderTeleportTo(d3, d4, d5); // CraftBukkit - already set the location back
                    return Optional.of(false); // CraftBukkit
        """);
        source.replace("before EntityLiving/a(double, double, double, boolean)/return [2/2]", "tail EntityLiving/a(double, double, double, boolean)/block [9/11]", """
                    return Optional.of(true); // CraftBukkit
        """);
        source.replace("head EntityLiving/entityWakeup()", "before EntityLiving/entityWakeup()/world", """
                Optional<BlockPosition> optional = this.getBedPosition(); // CraftBukkit - decompile error
        """);
        source.replace("after EntityLiving/a(ItemStack, World, EntityLiving)/less_than", "after EntityLiving/a(ItemStack, World, EntityLiving)/new MobEffect", """
                            entityliving.addEffect(new MobEffect((MobEffect) pair.getFirst()), EntityPotionEffectEvent.Cause.FOOD); // CraftBukkit
        """);
        source.insert("tail EntityLiving", """
            // Paper start
            public MovingObjectPosition getRayTrace(int maxDistance) {
                return getRayTrace(maxDistance, RayTrace.FluidCollisionOption.NONE);
            }

            public MovingObjectPosition getRayTrace(int maxDistance, RayTrace.FluidCollisionOption fluidCollisionOption) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3D start = new Vec3D(locX(), locY() + getHeadHeight(), locZ());
                org.bukkit.util.Vector dir = getBukkitEntity().getLocation().getDirection().multiply(maxDistance);
                Vec3D end = new Vec3D(start.x + dir.getX(), start.y + dir.getY(), start.z + dir.getZ());
                RayTrace raytrace = new RayTrace(start, end, RayTrace.BlockCollisionOption.OUTLINE, fluidCollisionOption, this);

                return world.rayTrace(raytrace);
            }

            public MovingObjectPositionEntity getTargetEntity(int maxDistance) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3D start = this.getEyePosition(1.0F);
                Vec3D direction = this.getLookDirection();
                Vec3D end = start.add(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance);

                List<Entity> entityList = world.getEntities(this, getBoundingBox().expand(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance).grow(1.0D, 1.0D, 1.0D), IEntitySelector.canAITarget().and(Entity::isInteractable));

                double distance = 0.0D;
                MovingObjectPositionEntity result = null;

                for (Entity entity : entityList) {
                    AxisAlignedBB aabb = entity.getBoundingBox().grow((double) entity.getCollisionBorderSize());
                    Optional<Vec3D> rayTraceResult = aabb.calculateIntercept(start, end);

                    if (rayTraceResult.isPresent()) {
                        Vec3D rayTrace = rayTraceResult.get();
                        double distanceTo = start.distanceSquared(rayTrace);
                        if (distanceTo < distance || distance == 0.0D) {
                            result = new MovingObjectPositionEntity(entity, rayTrace);
                            distance = distanceTo;
                        }
                    }
                }

                return result;
            }

            public int shieldBlockingDelay = world.paperConfig.shieldBlockingDelay;

            public int getShieldBlockingDelay() {
                return shieldBlockingDelay;
            }

            public void setShieldBlockingDelay(int shieldBlockingDelay) {
                this.shieldBlockingDelay = shieldBlockingDelay;
            }
            // Paper end
        """);
    }
}
