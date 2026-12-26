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
        //? if >= 1.15.2 {
        source.replace("after EntityWitch/b", "after EntityWitch/bw", """
            private static final AttributeModifier bw = (new AttributeModifier(EntityWitch.b, "Drinking speed penalty", -0.25D, AttributeModifier.Operation.ADDITION)).a(false); private static final AttributeModifier DRINKING_SPEED = bw; // Paper - OBFHELPER
        """);
        source.replace("after EntityWitch/bx", "after EntityWitch/by", """
            private int by; public int getPotionUseTimeLeft() { return by; } public void setPotionUseTimeLeft(int timeLeft) { by = timeLeft; } // Paper - OBFHELPER
        """);
        source.insert("before EntityWitch/t(boolean)", """
            public void setDrinkingPotion(boolean drinkingPotion) { t(drinkingPotion); } // Paper - OBFHELPER
        """);
        //?} else {
        /*source.replace("after EntityWitch/b", "after EntityWitch/bz", """
            private static final AttributeModifier bz = (new AttributeModifier(EntityWitch.b, "Drinking speed penalty", -0.25D, AttributeModifier.Operation.ADDITION)).a(false); private static final AttributeModifier DRINKING_SPEED = bz; // Paper - OBFHELPER
        """);
        source.replace("after EntityWitch/bA", "after EntityWitch/bB", """
            private int bB; public int getPotionUseTimeLeft() { return bB; } public void setPotionUseTimeLeft(int timeLeft) { bB = timeLeft; } // Paper - OBFHELPER
        """);
        source.insert("before EntityWitch/s(boolean)", """
            public void setDrinkingPotion(boolean drinkingPotion) { s(drinkingPotion); } // Paper - OBFHELPER
        """);
        *///?}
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
        source.replace("before EntityWitch/movementTick()/new ItemStack", "after EntityWitch/movementTick()/call addModifier", """
                            // Paper start - move all this down into its own method
        //                    ItemStack potion = PotionUtil.a(new ItemStack(Items.POTION), potionregistry);
        //                    org.bukkit.inventory.ItemStack bukkitStack = com.destroystokyo.paper.event.entity.WitchReadyPotionEvent.process((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(potion));
        //                    this.setSlot(EnumItemSlot.MAINHAND, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(bukkitStack));
        //                    // Paper end
        //                    this.bB = this.getItemInMainHand().k();
        //                    this.s(true);
        //                    this.world.playSound((EntityHuman) null, this.locX, this.locY, this.locZ, SoundEffects.ENTITY_WITCH_DRINK, this.getSoundCategory(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
        //                    AttributeInstance attributeinstance = this.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED);
        //
        //                    attributeinstance.removeModifier(EntityWitch.bz);
        //                    attributeinstance.addModifier(EntityWitch.bz);
                            this.setDrinkingPotion(PotionUtil.addPotionToItemStack(new ItemStack(Items.POTION), potionregistry));
                            // Paper end
        """);
        source.insert("after EntityWitch/movementTick()",
        //? if >= 1.15.2 {
            """

            // Paper start
            public void setDrinkingPotion(ItemStack potion) {
                setSlot(EnumItemSlot.MAINHAND, CraftItemStack.asNMSCopy(WitchReadyPotionEvent.process((Witch) getBukkitEntity(), CraftItemStack.asCraftMirror(potion))));
                setPotionUseTimeLeft(getItemInMainHand().getItemUseMaxDuration());
                setDrinkingPotion(true);
                world.sendSoundEffect(null, locX(), locY(), locZ(), SoundEffects.ENTITY_WITCH_DRINK, getSoundCategory(), 1.0F, 0.8F + random.nextFloat() * 0.4F);
                AttributeInstance attributeinstance = getAttributeInstance(GenericAttributes.MOVEMENT_SPEED);
                attributeinstance.removeModifier(EntityWitch.DRINKING_SPEED);
                attributeinstance.addModifier(EntityWitch.DRINKING_SPEED);
            }
            // Paper end
        """);
        //?} else {
        /*    """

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
        *///?}
        source.insert("before EntityWitch/a(EntityLiving, float)/entitypotion", """
                    // Paper start
                    ItemStack potion = PotionUtil.a(new ItemStack(Items.SPLASH_POTION), potionregistry);
                    com.destroystokyo.paper.event.entity.WitchThrowPotionEvent event = new com.destroystokyo.paper.event.entity.WitchThrowPotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(potion));
                    if (!event.callEvent()) {
                        return;
                    }
                    potion = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getPotion());
        """);
        source.replace("after EntityWitch/a(EntityLiving, float)/entitypotion", "after EntityWitch/a(EntityLiving, float)/call a", """
                    entitypotion.setItem(potion);
                    // Paper end
        """);
    }
}
