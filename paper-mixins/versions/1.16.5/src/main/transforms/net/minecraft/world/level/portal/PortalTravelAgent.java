package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalTravelAgent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head PortalTravelAgent/findPortal(BlockPosition, boolean)", """
                // CraftBukkit start
                return findPortal(blockposition, flag ? world.paperConfig.portalCreateRadius : world.paperConfig.portalSearchRadius); // Paper - search Radius
            }

            public Optional<BlockUtil.Rectangle> findPortal(BlockPosition blockposition, int i) {
        """);
        source.replace("PortalTravelAgent/findPortal(BlockPosition, boolean)/i", """
                // int i = flag ? 16 : 128;
                // CraftBukkit end
        """);
        source.replace("before PortalTravelAgent/findPortal(BlockPosition, boolean)/call comparingDouble", "before PortalTravelAgent/findPortal(BlockPosition, boolean)/call j", """
                }, blockposition, i, VillagePlace.Occupancy.ANY).sorted(Comparator.comparingDouble((VillagePlaceRecord villageplacerecord) -> { // CraftBukkit - decompile error
        """);
        source.insert("head PortalTravelAgent/createPortal(BlockPosition, EnumDirection.EnumAxis)", """
                // CraftBukkit start
                return this.createPortal(blockposition, enumdirection_enumaxis, null, 16);
            }

            public Optional<BlockUtil.Rectangle> createPortal(BlockPosition blockposition, EnumDirection.EnumAxis enumdirection_enumaxis, net.minecraft.world.entity.Entity entity, int createRadius) {
                // CraftBukkit end
        """);
        source.replace("after PortalTravelAgent/createPortal(BlockPosition, EnumDirection.EnumAxis)/call i", "after PortalTravelAgent/createPortal(BlockPosition, EnumDirection.EnumAxis)/iterator", """
                Iterator iterator = BlockPosition.a(blockposition, createRadius, EnumDirection.EAST, EnumDirection.SOUTH).iterator(); // CraftBukkit
        """);
        source.insert("before PortalTravelAgent/createPortal(BlockPosition, EnumDirection.EnumAxis)/if [9/11]", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(this.world); // CraftBukkit - Use BlockStateListPopulator
        """);
        source.replace("PortalTravelAgent/createPortal(BlockPosition, EnumDirection.EnumAxis)/call setTypeUpdate", """
                                blockList.setTypeAndData(blockposition_mutableblockposition, iblockdata, 3); // CraftBukkit
        """);
        source.replace("after PortalTravelAgent/createPortal(BlockPosition, EnumDirection.EnumAxis)/call a [9/10]", "tail PortalTravelAgent/createPortal(BlockPosition, EnumDirection.EnumAxis)/block [20/22]", """
                            blockList.setTypeAndData(blockposition_mutableblockposition, Blocks.OBSIDIAN.getBlockData(), 3); // CraftBukkit
        """);
        source.replace("PortalTravelAgent/createPortal(BlockPosition, EnumDirection.EnumAxis)/use iblockdata1", """
                        blockList.setTypeAndData(blockposition_mutableblockposition, iblockdata1, 18); // CraftBukkit
        """);
        source.insert("before PortalTravelAgent/createPortal(BlockPosition, EnumDirection.EnumAxis)/call of", """
                // CraftBukkit start
                org.bukkit.World bworld = this.world.getWorld();
                org.bukkit.event.world.PortalCreateEvent event = new org.bukkit.event.world.PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) blockList.getList(), bworld, (entity == null) ? null : entity.getBukkitEntity(), org.bukkit.event.world.PortalCreateEvent.CreateReason.NETHER_PAIR);

                this.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return Optional.empty();
                }
                blockList.updateList();
                // CraftBukkit end
        """);
    }
}
