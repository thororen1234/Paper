package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class EntityLivingEdits {

    private EntityLivingEdits() {
    }

    public static void applyAbsorption(final Source source) {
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
    }

    public static void applyDamageModifiers(final Source source) {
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
    }

    public static void applyLegacyDamageModifiers(final Source source) {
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
    }

    public static void fireRegainHealthEvent(final Source source) {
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
    }
}
