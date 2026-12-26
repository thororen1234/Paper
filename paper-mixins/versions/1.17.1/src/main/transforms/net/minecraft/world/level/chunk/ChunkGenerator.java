package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Codec", """
        import io.papermc.paper.event.world.StructureLocateEvent; // Paper - Add import due to naming conflict.
        """);
        source.insert("after ChunkGenerator/findNearestMapFeature(ServerLevel, StructureFeature<?>, BlockPos, int, boolean)/world", """
                // Paper start
                org.bukkit.World world1 = world.getWorld();
                org.bukkit.Location originLocation = new org.bukkit.Location(world1, center.getX(), center.getY(), center.getZ());
                StructureLocateEvent event = new StructureLocateEvent(world1, originLocation, org.bukkit.StructureType.getStructureTypes().get(feature.getFeatureName()), radius, skipExistingChunks);
                if(!event.callEvent()) return null;
                // If event call set a final location, skip structure finding and just return set result.
                if(event.getResult() != null) return new BlockPos(event.getResult().getBlockX(), event.getResult().getBlockY(), event.getResult().getBlockZ());
                // Get origin location (re)defined by event call.
                center = new BlockPos(event.getOrigin().getBlockX(), event.getOrigin().getBlockY(), event.getOrigin().getBlockZ());
                // Get radius and whether to find unexplored structures (re)defined by event call.
                radius = event.getRadius();
                skipExistingChunks = event.shouldFindUnexplored();
                feature = StructureFeature.STRUCTURES_REGISTRY.get(event.getType().getName());
                // Paper end
        """);
    }
}
