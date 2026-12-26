package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSplashPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access EnumHand", """
        import net.minecraft.world.EnumInteractionResult;
        """);
        source.insert("head ItemSplashPotion/a(World, EntityHuman, EnumHand)/block", """
                // Paper start
                InteractionResultWrapper<ItemStack> wrapper = super.a(world, entityhuman, enumhand);
                if (wrapper.getResult() != EnumInteractionResult.FAIL) {
        """);
        source.replace("after ItemSplashPotion/a(World, EntityHuman, EnumHand)/plus", "tail ItemSplashPotion/a(World, EntityHuman, EnumHand)", """
                }
                return wrapper;
                // Paper end
        """);
    }
}
