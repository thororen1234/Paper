package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BoneMealItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BoneMealItem/useOn(UseOnContext)/level", """
                // CraftBukkit start - extract bonemeal application logic to separate, static method
                return BoneMealItem.applyBonemeal(context);
            }
            public static InteractionResult applyBonemeal(UseOnContext context) {
                // CraftBukkit end
        """);
        source.replace("head BoneMealItem/useOn(UseOnContext)/block [3/7]", "after BoneMealItem/useOn(UseOnContext)/use context [5/8]", """
                        if (context.getPlayer() != null) context.getPlayer().gameEvent(GameEvent.ITEM_INTERACT_FINISH); // CraftBukkit - SPIGOT-7518
        """);
        source.replace("head BoneMealItem/useOn(UseOnContext)/block [6/7]", "after BoneMealItem/useOn(UseOnContext)/use context [8/8]", """
                            if (context.getPlayer() != null) context.getPlayer().gameEvent(GameEvent.ITEM_INTERACT_FINISH); // CraftBukkit - SPIGOT-7518
        """);
    }
}
