package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IEntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import net.minecraft.server.level.EntityPlayer;
        import net.minecraft.stats.StatisticList;
        import net.minecraft.util.MathHelper;
        """);
        source.insert("after IEntitySelector/c", """
            public static final Predicate<Entity> isInventory() { return d; } // Paper - OBFHELPER
        """);
        source.insert("after IEntitySelector/e", """
            public static Predicate<Entity> canAITarget() { return f; } // Paper - OBFHELPER
        """);
        source.insert("after IEntitySelector/f", """
            public static Predicate<Entity> notSpectator() { return g; } // Paper - OBFHELPER
        """);
        source.insert("after IEntitySelector/g", """
            public static Predicate<EntityHuman> isInsomniac = (player) -> MathHelper.clamp(((EntityPlayer) player).getStatisticManager().getStatisticValue(StatisticList.CUSTOM.get(StatisticList.TIME_SINCE_REST)), 1, Integer.MAX_VALUE) >= 72000; // Paper

            // Paper start
            public static final Predicate<Entity> affectsSpawning = (entity) -> {
                return !entity.isSpectator() && entity.isAlive() && (entity instanceof EntityPlayer) && ((EntityPlayer) entity).affectsSpawning;
            };
            // Paper end
        """);
        source.insert("head IEntitySelector/a(Entity)", """
                // Paper start - ignoreClimbing param
                return pushable(entity, false);
            }

            public static Predicate<Entity> pushable(Entity entity, boolean ignoreClimbing) {
                // Paper end
        """);
        source.replace("after IEntitySelector/a(Entity)/entity1", "after IEntitySelector/a(Entity)/call isCollidable", """
                    if (!entity1.isCollidable(ignoreClimbing) || !entity1.canCollideWith(entity) || !entity.canCollideWith(entity1)) { // CraftBukkit - collidable API // Paper - isCollidable
        """);
    }
}
