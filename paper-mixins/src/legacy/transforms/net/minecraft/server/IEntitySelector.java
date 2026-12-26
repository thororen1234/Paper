package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IEntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after IEntitySelector/c", """
            public static final Predicate<Entity> isInventory() { return d; } // Paper - OBFHELPER
        """);
        source.insert("after IEntitySelector/d", """
            public static Predicate<Entity> canAITarget() { return e; } // Paper - OBFHELPER
        """);
        source.insert("after IEntitySelector/e", """
            public static Predicate<Entity> notSpectator() { return f; } // Paper - OBFHELPER
        """);
        //? if >= 1.15.2 {
        source.insert("after IEntitySelector/f", """
            public static Predicate<EntityHuman> isInsomniac = (player) -> MathHelper.clamp(((EntityPlayer) player).getStatisticManager().getStatisticValue(StatisticList.CUSTOM.get(StatisticList.TIME_SINCE_REST)), 1, Integer.MAX_VALUE) >= 72000; // Paper
        """);
        //?}
    }
}
