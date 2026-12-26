package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySlime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.event.entity.SlimeSplitEvent;
        // CraftBukkit end
        """);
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
        //? if >= 1.11.2 {
        source.replace("EntitySlime/cM()/call a", """
                        boolean isSlimeChunk = world.paperConfig.allChunksAreSlimeChunks || chunk.a(world.spigotConfig.slimeSeed).nextInt(10) == 0; // Spigot // Paper
                        if (this.random.nextInt(10) == 0 && isSlimeChunk && this.locY < 40.0D) { // Paper
        """);
        //?} else if >= 1.10.2 {
        /*source.replace("EntitySlime/cK()/call a", """
                        boolean isSlimeChunk = world.paperConfig.allChunksAreSlimeChunks || chunk.a(987234911L).nextInt(10) == 0; // Paper
                        if (this.random.nextInt(10) == 0 && isSlimeChunk && this.locY < 40.0D) {
        """);
        *///?} else {
        /*source.replace("EntitySlime/cG()/call a", """
                        boolean isSlimeChunk = world.paperConfig.allChunksAreSlimeChunks || chunk.a(987234911L).nextInt(10) == 0; // Paper
                        if (this.random.nextInt(10) == 0 && isSlimeChunk && this.locY < 40.0D) { // Paper
        """);
        *///?}
    }
}
