package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSourceStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Set", """
        import java.util.Map;
        """);
        source.insert("before access function", """
        import java.util.concurrent.ConcurrentHashMap;
        """);
        source.replace("before CommandSourceStack", "head CommandSourceStack", """
        public class CommandSourceStack implements SharedSuggestionProvider, com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource { // Paper
        """);
        source.replace("after CommandSourceStack/rotation", "after CommandSourceStack/currentCommand", """
            public Map<Thread, CommandNode> currentCommand = new ConcurrentHashMap<>(); // CraftBukkit // Paper
        """);
        source.insert("before CommandSourceStack/hasPermission(int)", """
            // Paper start
            @Override
            public org.bukkit.entity.Entity getBukkitEntity() {
                return getEntity() != null ? getEntity().getBukkitEntity() : null;
            }

            @Override
            public org.bukkit.World getBukkitWorld() {
                return getLevel() != null ? getLevel().getWorld() : null;
            }

            @Override
            public org.bukkit.Location getBukkitLocation() {
                Vec3 pos = getPosition();
                org.bukkit.World world = getBukkitWorld();
                return world != null && pos != null ? new org.bukkit.Location(world, pos.x, pos.y, pos.z) : null;
            }
            // Paper end

        """);
        source.replace("before CommandSourceStack/hasPermission(int)/currentCommand", "before CommandSourceStack/hasPermission(int)/if", """
                // Paper start - fix concurrency issue
                CommandNode currentCommand = this.currentCommand.get(Thread.currentThread());
        """);
        source.insert("after CommandSourceStack/hasPermission(int)/call hasPermission", """
                    // Paper end
        """);
    }
}
