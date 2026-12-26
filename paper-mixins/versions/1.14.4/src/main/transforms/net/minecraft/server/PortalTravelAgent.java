package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalTravelAgent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PortalTravelAgent/a(BlockPosition, Vec3D, EnumDirection, double, double, boolean)/i", """
                        int portalSearchRadius = world.paperConfig.portalSearchRadius; // Paper
                        for (int i = -portalSearchRadius; i <= portalSearchRadius; ++i) { // Paper
        """);
        source.replace("PortalTravelAgent/a(BlockPosition, Vec3D, EnumDirection, double, double, boolean)/j", """
                            for (int j = -world.paperConfig.portalSearchRadius; j <= world.paperConfig.portalSearchRadius; ++j) { // Paper
        """);
        source.insert("before PortalTravelAgent/a(Entity)/if [10/11]", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(this.world); // CraftBukkit - Use BlockStateListPopulator
        """);
        source.replace("PortalTravelAgent/a(Entity)/call setTypeUpdate", """
                                blockList.setTypeAndData(blockposition_mutableblockposition, flag1 ? Blocks.OBSIDIAN.getBlockData() : Blocks.AIR.getBlockData(), 3); // CraftBukkit
        """);
        source.replace("after PortalTravelAgent/a(Entity)/plus [24/25]", "tail PortalTravelAgent/a(Entity)/block [32/34]", """
                            blockList.setTypeAndData(blockposition_mutableblockposition, Blocks.OBSIDIAN.getBlockData(), 3); // CraftBukkit
        """);
        source.replace("PortalTravelAgent/a(Entity)/use iblockdata", """
                        blockList.setTypeAndData(blockposition_mutableblockposition, iblockdata, 18); // CraftBukkit
        """);
        source.insert("before PortalTravelAgent/a(Entity)/return", """
                // CraftBukkit start
                org.bukkit.World bworld = this.world.getWorld();
                org.bukkit.event.world.PortalCreateEvent event = new org.bukkit.event.world.PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) blockList.getList(), bworld, entity.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.NETHER_PAIR);

                this.world.getServer().getPluginManager().callEvent(event);
                if (!event.isCancelled()) {
                    blockList.updateList();
                }
                // CraftBukkit end
        """);
    }
}
