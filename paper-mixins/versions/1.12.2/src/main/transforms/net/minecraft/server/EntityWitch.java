package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWitch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityWitch/n()/list", """
                                // Paper start
                                com.destroystokyo.paper.event.entity.WitchConsumePotionEvent event = new com.destroystokyo.paper.event.entity.WitchConsumePotionEvent((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack));

                                List list = event.callEvent() ? PotionUtil.getEffects(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getPotion())) : null;
                                // Paper end
        """);
        source.replace("before EntityWitch/n()/new ItemStack", "before EntityWitch/n()/call m", """
                            // Paper start
                            ItemStack potion = PotionUtil.a(new ItemStack(Items.POTION), potionregistry);
                            org.bukkit.inventory.ItemStack bukkitStack = com.destroystokyo.paper.event.entity.WitchReadyPotionEvent.process((org.bukkit.entity.Witch) this.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(potion));
                            this.setSlot(EnumItemSlot.MAINHAND, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(bukkitStack));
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
