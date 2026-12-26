package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBoneMeal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemBoneMeal/a(ItemActionContext)/world", """
                // CraftBukkit start - extract bonemeal application logic to separate, static method
                return applyBonemeal(itemactioncontext);
            }

            public static EnumInteractionResult applyBonemeal(ItemActionContext itemactioncontext) {
                // CraftBukkit end
        """);
    }
}
