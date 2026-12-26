package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Witch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.19.4 {
        /*source.insert("before access Iterator", """
        // Paper start
        import com.destroystokyo.paper.event.entity.WitchReadyPotionEvent;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        """);
        *///?}
        source.replace("Witch/aiStep()/list", """
                                // Paper start
                                com.destroystokyo.paper.event.entity.WitchConsumePotionEvent event = new com.destroystokyo.paper.event.entity.WitchConsumePotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack));

                                List<MobEffectInstance> list = event.callEvent() ? PotionUtils.getMobEffects(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getPotion())) : null;
                                // Paper end
        """);
        source.replace("before Witch/aiStep()/new ItemStack", "after Witch/aiStep()/if [9/10]", """
                            ItemStack potion = PotionUtils.setPotion(new ItemStack(Items.POTION), potionregistry);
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
        source.replace("before Witch/aiStep()/attributemodifiable", "after Witch/aiStep()/call addTransientModifier", "");
        source.insert("after Witch/aiStep()", """

            // Paper start - moved to its own method
            public void setDrinkingPotion(ItemStack potion) {
                org.bukkit.inventory.ItemStack bukkitStack = com.destroystokyo.paper.event.entity.WitchReadyPotionEvent.process((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(potion));
                this.setItemSlot(EquipmentSlot.MAINHAND, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(bukkitStack));
                // Paper end
                this.usingTime = this.getMainHandItem().getUseDuration();
                this.setUsingItem(true);
                if (!this.isSilent()) {
                    this.level.playSound((Player) null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_DRINK, this.getSoundSource(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
                }

                AttributeInstance attributemodifiable = this.getAttribute(Attributes.MOVEMENT_SPEED);

                attributemodifiable.removeModifier(Witch.SPEED_MODIFIER_DRINKING);
                attributemodifiable.addTransientModifier(Witch.SPEED_MODIFIER_DRINKING);
            }
            // Paper end
        """);
        source.insert("before Witch/performRangedAttack(LivingEntity, float)/entitypotion", """
                    // Paper start
                    ItemStack potion = PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potionregistry);
                    com.destroystokyo.paper.event.entity.WitchThrowPotionEvent event = new com.destroystokyo.paper.event.entity.WitchThrowPotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), (org.bukkit.entity.LivingEntity) target.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(potion));
                    if (!event.callEvent()) {
                        return;
                    }
                    potion = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getPotion());
        """);
        source.replace("after Witch/performRangedAttack(LivingEntity, float)/entitypotion", "after Witch/performRangedAttack(LivingEntity, float)/call setItem", """
                    entitypotion.setItem(potion);
                    // Paper end
        """);
    }
}
