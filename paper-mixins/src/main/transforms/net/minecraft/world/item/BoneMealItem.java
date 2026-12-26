package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BoneMealItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BoneMealItem/useOn(UseOnContext)/call getLevel", """
                // CraftBukkit start - extract bonemeal application logic to separate, static method
                return BoneMealItem.applyBonemeal(context);
            }
            public static InteractionResult applyBonemeal(final UseOnContext context) {
                // CraftBukkit end
        """);
        source.replace("BoneMealItem/useOn(UseOnContext)/call getPlayer [1/2]", """
                        if (context.getPlayer() != null) boneMealStack.causeUseVibration(context.getPlayer(), GameEvent.ITEM_INTERACT_FINISH); // CraftBukkit - SPIGOT-7518
        """);
        source.replace("BoneMealItem/useOn(UseOnContext)/call getPlayer [2/2]", """
                            if (context.getPlayer() != null) boneMealStack.causeUseVibration(context.getPlayer(), GameEvent.ITEM_INTERACT_FINISH); // CraftBukkit - SPIGOT-7518
        """);
    }
}
