package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalEatTile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Predicates", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.Material;
        // CraftBukkit end
        """);
        source.replace("after PathfinderGoalEatTile/e()/call apply", "before PathfinderGoalEatTile/e()/call setAir", """
                        // CraftBukkit
                        if (!CraftEventFactory.callEntityChangeBlockEvent(this.c, this.c.world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), Material.AIR, !this.d.getGameRules().getBoolean("mobGriefing")).isCancelled()) {
        """);
        source.replace("after PathfinderGoalEatTile/e()/call getBlock", "before PathfinderGoalEatTile/e()/call getId", """
                            // CraftBukkit
                            if (!CraftEventFactory.callEntityChangeBlockEvent(this.c, this.c.world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), Material.AIR, !this.d.getGameRules().getBoolean("mobGriefing")).isCancelled()) {
        """);
    }
}
