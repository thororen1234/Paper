package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access World", """
        import net.minecraft.world.level.GameRules;
        """);
        source.insert("before ItemPotion/a(ItemStack, World, EntityLiving)/use world", """
                List<MobEffect> instantLater = new java.util.ArrayList<>(); // Paper - Fix harming potion dupe
        """);
        source.replace("after ItemPotion/a(ItemStack, World, EntityLiving)/call isInstant", "after ItemPotion/a(ItemStack, World, EntityLiving)/double_literal", """
                            instantLater.add(mobeffect); // Paper - Fix harming potion dupe
        """);
        source.replace("ItemPotion/a(ItemStack, World, EntityLiving)/new MobEffect", """
                            entityliving.addEffect(new MobEffect(mobeffect), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.POTION_DRINK); // CraftBukkit
        """);
        source.insert("before ItemPotion/a(ItemStack, World, EntityLiving)/equal_to", """
                // Paper start - Fix harming potion dupe
                for (MobEffect mobeffect : instantLater) {
                    mobeffect.getMobEffect().applyInstantEffect(entityhuman, entityhuman, entityliving, mobeffect.getAmplifier(), 1.0D);
                }
                // Paper end

        """);
        source.insert("after ItemPotion/a(ItemStack, World, EntityLiving)/equal_to", """
                    // Paper start - Fix harming potion dupe
                    if (entityliving.getHealth() <= 0 && !entityliving.world.getGameRules().getBoolean(GameRules.KEEP_INVENTORY)) {
                        entityliving.dropItem(new ItemStack(Items.GLASS_BOTTLE), 0);
                        return ItemStack.NULL_ITEM;
                    }
                    // Paper end

        """);
    }
}
