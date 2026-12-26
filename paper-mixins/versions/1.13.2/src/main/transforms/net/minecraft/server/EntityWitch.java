package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWitch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // Paper start
        import com.destroystokyo.paper.event.entity.WitchReadyPotionEvent;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.Witch;
        // Paper end
        """);
        source.replace("after EntityWitch/a", "after EntityWitch/b", """
            private static final AttributeModifier b = (new AttributeModifier(EntityWitch.a, "Drinking speed penalty", -0.25D, 0)).a(false); private static final AttributeModifier DRINKING_SPEED = b; // Paper - OBFHELPER
        """);
        source.replace("after EntityWitch/c", "after EntityWitch/bC", """
            private int bC; public int getPotionUseTimeLeft() { return bC; } public void setPotionUseTimeLeft(int timeLeft) { bC = timeLeft; } // Paper - OBFHELPER
        """);
        source.insert("before EntityWitch/a(boolean)", """
            public void setDrinkingPotion(boolean drinkingPotion) { a(drinkingPotion); } // Paper - OBFHELPER
        """);
        source.insert("before EntityWitch/l()", """
            public boolean isDrinkingPotion() { return l(); } // Paper - OBFHELPER
        """);
        source.replace("EntityWitch/movementTick()/list", """
                                // Paper start
                                com.destroystokyo.paper.event.entity.WitchConsumePotionEvent event = new com.destroystokyo.paper.event.entity.WitchConsumePotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack));

                                List<MobEffect> list = event.callEvent() ? PotionUtil.getEffects(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getPotion())) : null;
                                // Paper end
        """);
        source.replace("EntityWitch/movementTick()/new MobEffect", """
                                        this.addEffect(new MobEffect(mobeffect), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("before EntityWitch/movementTick()/new ItemStack", "after EntityWitch/movementTick()/attributeinstance", """
                            // Paper start - moved all this down into its own method
                            //this.setSlot(EnumItemSlot.MAINHAND, PotionUtil.a(new ItemStack(Items.POTION), potionregistry));
                            //this.bC = this.getItemInMainHand().k();
                            //this.a(true);
                            //this.world.a((EntityHuman) null, this.locX, this.locY, this.locZ, SoundEffects.ENTITY_WITCH_DRINK, this.bV(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
                            //AttributeInstance attributeinstance = this.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED);
                            //attributeinstance.c(EntityWitch.b);
                            //attributeinstance.b(EntityWitch.b);
        """);
        source.replace("before EntityWitch/movementTick()/call c [2/2]", "after EntityWitch/movementTick()/call b", """
                            setDrinkingPotion(PotionUtil.addPotionToItemStack(new ItemStack(Items.POTION), potionregistry));
                            // Paper end
        """);
        source.insert("after EntityWitch/movementTick()", """

            // Paper start
            public void setDrinkingPotion(ItemStack potion) {
                setSlot(EnumItemSlot.MAINHAND, CraftItemStack.asNMSCopy(WitchReadyPotionEvent.process((Witch) getBukkitEntity(), CraftItemStack.asCraftMirror(potion))));
                setPotionUseTimeLeft(getItemInMainHand().getItemUseMaxDuration());
                setDrinkingPotion(true);
                world.sendSoundEffect(null, locX, locY, locZ, SoundEffects.ENTITY_WITCH_DRINK, getSoundCategory(), 1.0F, 0.8F + random.nextFloat() * 0.4F);
                AttributeInstance attributeinstance = getAttributeInstance(GenericAttributes.MOVEMENT_SPEED);
                attributeinstance.removeModifier(EntityWitch.DRINKING_SPEED);
                attributeinstance.addModifier(EntityWitch.DRINKING_SPEED);
            }
            // Paper end
        """);
        source.replace("EntityWitch/a(EntityLiving, float)/entitypotion", """
                    // Paper start
                    ItemStack potion = PotionUtil.a(new ItemStack(Items.SPLASH_POTION), potionregistry);
                    com.destroystokyo.paper.event.entity.WitchThrowPotionEvent event = new com.destroystokyo.paper.event.entity.WitchThrowPotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(potion));
                    if (!event.callEvent()) {
                        return;
                    }
                    potion = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getPotion());
                    EntityPotion entitypotion = new EntityPotion(this.world, this, potion);
                    // Paper end
        """);
    }
}
