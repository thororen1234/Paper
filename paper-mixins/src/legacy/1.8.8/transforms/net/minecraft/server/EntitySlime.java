package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySlime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.12.2 {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.event.entity.SlimeSplitEvent;
        // CraftBukkit end
        """);
        //?} else {
        /*source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.event.entity.SlimeSplitEvent;
        // CraftBukkit end
        """);
        *///?}
        source.insert("before EntitySlime/die()/k", """
                    // CraftBukkit start
                    SlimeSplitEvent event = new SlimeSplitEvent((org.bukkit.entity.Slime) this.getBukkitEntity(), j);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled() && event.getCount() > 0) {
                        j = event.getCount();
                    } else {
                        super.die();
                        return;
                    }
                    // CraftBukkit end

        """);
        source.replace("after EntitySlime/die()/double_literal", "after EntitySlime/die()/call addEntity", """
                        this.world.addEntity(entityslime, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SLIME_SPLIT); // CraftBukkit - SpawnReason
        """);
        //? if >= 1.12.2 {
        source.replace("after EntitySlime/P()/if [3/4]", "after EntitySlime/P()/call a", """
                        boolean isSlimeChunk = world.paperConfig.allChunksAreSlimeChunks || chunk.a(world.spigotConfig.slimeSeed).nextInt(10) == 0; // Spigot // Paper
                        if (this.random.nextInt(10) == 0 && isSlimeChunk && this.locY < 40.0D) { // Paper
        """);
        //?} else {
        /*source.replace("EntitySlime/bR()/call a", """
                        // PaperSpigot - Toggle to make all chunks spawn chunks
                        boolean isSlimeChunk = world.paperSpigotConfig.allChunksAreSlimeChunks || chunk.a(987234911L).nextInt(10) == 0;
                        if (this.random.nextInt(10) == 0 && isSlimeChunk && this.locY < 40.0D) {
        """);
        *///?}
    }
}
