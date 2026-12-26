package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemLingeringPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ItemLingeringPotion/a(World, EntityHuman, EnumHand)/block", "tail ItemLingeringPotion/a(World, EntityHuman, EnumHand)", """
                // Paper start
                InteractionResultWrapper<ItemStack> wrapper = super.a(world, entityhuman, enumhand);
                if (wrapper.getResult() != EnumInteractionResult.FAIL)
                    world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_LINGERING_POTION_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemLingeringPotion.i.nextFloat() * 0.4F + 0.8F));
                return wrapper;
                // Paper end
        """);
    }
}
