package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSplashPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ItemSplashPotion/a(World, EntityHuman, EnumHand)/block", "tail ItemSplashPotion/a(World, EntityHuman, EnumHand)", """
                // Paper start
                InteractionResultWrapper<ItemStack> wrapper = super.a(world, entityhuman, enumhand);
                if (wrapper.getResult() != EnumInteractionResult.FAIL)
                    world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_SPLASH_POTION_THROW, SoundCategory.PLAYERS, 0.5F, 0.4F / (ItemSplashPotion.i.nextFloat() * 0.4F + 0.8F));
                return wrapper;
                // Paper end
        """);
    }
}
