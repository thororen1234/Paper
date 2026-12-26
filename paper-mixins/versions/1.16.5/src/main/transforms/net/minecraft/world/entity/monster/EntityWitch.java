package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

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
        source.replace("after EntityWitch/bp", "after EntityWitch/bq", """
            private int bq; public int getPotionUseTimeLeft() { return bq; } public void setPotionUseTimeLeft(int timeLeft) { bq = timeLeft; } // Paper - OBFHELPER
        """);
        source.insert("before EntityWitch/v(boolean)", """
            public void setDrinkingPotion(boolean drinkingPotion) { v(drinkingPotion); } // Paper - OBFHELPER
        """);
        source.insert("before EntityWitch/m()", """
            public boolean isDrinkingPotion() { return m(); } // Paper - OBFHELPER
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
        source.replace("before EntityWitch/movementTick()/new ItemStack", "after EntityWitch/movementTick()/if [9/10]", """
                            ItemStack potion = PotionUtil.a(new ItemStack(Items.POTION), potionregistry);
                            // Paper start - logic moved into setDrinkingPotion, copy exact impl into the method and then comment out
                            this.setDrinkingPotion(potion);
        //                    org.bukkit.inventory.ItemStack bukkitStack = com.destroystokyo.paper.event.entity.WitchReadyPotionEvent.process((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(potion));
        //                    this.setSlot(EnumItemSlot.MAINHAND, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(bukkitStack));
        //                    // Paper end
        //                    this.bq = this.getItemInMainHand().k();
        //                    this.v(true);
        //                    if (!this.isSilent()) {
        //                        this.world.playSound((EntityHuman) null, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_WITCH_DRINK, this.getSoundCategory(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
        //                    }
        //
        //                    AttributeModifiable attributemodifiable = this.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED);
        //
        //                    attributemodifiable.removeModifier(EntityWitch.bo);
        //                    attributemodifiable.b(EntityWitch.bo);
                            // Paper end
        """);
        source.replace("before EntityWitch/movementTick()/attributemodifiable", "after EntityWitch/movementTick()/call b", "");
        source.insert("after EntityWitch/movementTick()", """

            // Paper start - moved to its own method
            public void setDrinkingPotion(ItemStack potion) {
                org.bukkit.inventory.ItemStack bukkitStack = com.destroystokyo.paper.event.entity.WitchReadyPotionEvent.process((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(potion));
                this.setSlot(EnumItemSlot.MAINHAND, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(bukkitStack));
                // Paper end
                this.bq = this.getItemInMainHand().k();
                this.v(true);
                if (!this.isSilent()) {
                    this.world.playSound((EntityHuman) null, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_WITCH_DRINK, this.getSoundCategory(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
                }

                AttributeModifiable attributemodifiable = this.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED);

                attributemodifiable.removeModifier(EntityWitch.bo);
                attributemodifiable.b(EntityWitch.bo);
            }
            // Paper end
        """);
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
