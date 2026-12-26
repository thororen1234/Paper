package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalTravelAgent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head PortalTravelAgent/findAndTeleport(Entity, float)", """
                // CraftBukkit start
                return findAndTeleport(entity, new BlockPosition(entity), f, 128, false) != null;
            }

            public ShapeDetector.Shape findAndTeleport(Entity entity, BlockPosition findPosition, float f, int searchRadius, boolean searchOnly) {
                // CraftBukkit end
        """);
        source.replace("PortalTravelAgent/findAndTeleport(Entity, float)/call a", """
                ShapeDetector.Shape shapedetector_shape = this.findPortal(findPosition, entity.getMot(), enumdirection, vec3d.x, vec3d.y, entity instanceof EntityHuman, searchRadius); // CraftBukkit - add location and searchRadius
                if (searchOnly) return shapedetector_shape; // CraftBukkit - optional teleporting
        """);
        source.replace("after PortalTravelAgent/findAndTeleport(Entity, float)/equal_to", "tail PortalTravelAgent/findAndTeleport(Entity, float)/block [2/3]", """
                    return null; // CraftBukkit - return shape
        """);
        source.replace("after PortalTravelAgent/findAndTeleport(Entity, float)/call teleportAndSync", "tail PortalTravelAgent/findAndTeleport(Entity, float)/block [3/3]", """
                    return shapedetector_shape; // CraftBukkit - return shape
        """);
        source.replace("head PortalTravelAgent/a(BlockPosition, Vec3D, EnumDirection, double, double, boolean)", "after PortalTravelAgent/a(BlockPosition, Vec3D, EnumDirection, double, double, boolean)/d0", """
            public ShapeDetector.Shape a(BlockPosition blockposition, Vec3D vec3d, EnumDirection enumdirection, double d0, double d1, boolean flag) { // PAIL: rename to findPortal, d0 = portal offset x, d1 = portal offset z, flag = instanceof EntityHuman
                // CraftBukkit start
                return findPortal(blockposition, vec3d, enumdirection, d0, d1, flag, world.paperConfig.portalSearchRadius); // Paper
            }

            @Nullable
            public ShapeDetector.Shape findPortal(BlockPosition blockposition, Vec3D vec3d, EnumDirection enumdirection, double d0, double d1, boolean flag, int searchRadius) {
                // CraftBukkit end
        """);
        source.replace("before PortalTravelAgent/a(BlockPosition, Vec3D, EnumDirection, double, double, boolean)/call a [1/2]", "before PortalTravelAgent/a(BlockPosition, Vec3D, EnumDirection, double, double, boolean)/list", """
                villageplace.a(this.world, blockposition, searchRadius); // Paper - This impacts the # of chunks searched for entries
        """);
        source.replace("after PortalTravelAgent/a(BlockPosition, Vec3D, EnumDirection, double, double, boolean)/equal_to", "before PortalTravelAgent/a(BlockPosition, Vec3D, EnumDirection, double, double, boolean)/call m", """
                }, blockposition, searchRadius, VillagePlace.Occupancy.ANY).collect(Collectors.toList()); // CraftBukkit - searchRadius
                Optional<VillagePlaceRecord> optional = list.stream().min(Comparator.<VillagePlaceRecord>comparingDouble((villageplacerecord) -> { // CraftBukkit - decompile error
        """);
        source.replace("before PortalTravelAgent/a(BlockPosition, Vec3D, EnumDirection, double, double, boolean)/null_literal", "tail PortalTravelAgent/a(BlockPosition, Vec3D, EnumDirection, double, double, boolean)", """
                }).orElse(null); // CraftBukkit - decompile error
        """);
        source.insert("head PortalTravelAgent/createPortal(Entity)", """
                // CraftBukkit start - providable position and creation radius
                return createPortal(entity, new BlockPosition(entity), 16);
            }

            public boolean createPortal(Entity entity, BlockPosition createPosition, int createRadius) {
                // CraftBukkit end
        """);
        source.replace("after PortalTravelAgent/createPortal(Entity)/d0", "after PortalTravelAgent/createPortal(Entity)/k", """
                // CraftBukkit start - providable position
                int i = createPosition.getX();
                int j = createPosition.getY();
                int k = createPosition.getZ();
                // CraftBukkit end
        """);
        source.replace("before PortalTravelAgent/createPortal(Entity)/plus [1/25]", "after PortalTravelAgent/createPortal(Entity)/plus [2/25]", """
                for (i2 = i - createRadius; i2 <= i + createRadius; ++i2) { // CraftBukkit - createRadius
                    d1 = (double) i2 + 0.5D - createPosition.getX(); // CraftBukkit - providable position
        """);
        source.replace("before PortalTravelAgent/createPortal(Entity)/plus [3/25]", "after PortalTravelAgent/createPortal(Entity)/plus [4/25]", """
                    for (j2 = k - createRadius; j2 <= k + createRadius; ++j2) { // CraftBukkit - createRadius
                        d2 = (double) j2 + 0.5D - createPosition.getZ(); // CraftBukkit - providable position
        """);
        source.replace("head PortalTravelAgent/createPortal(Entity)/block [14/34]", "after PortalTravelAgent/createPortal(Entity)/plus [12/25]", """
                    for (i2 = i - createRadius; i2 <= i + createRadius; ++i2) { // CraftBukkit - createRadius
                        d1 = (double) i2 + 0.5D - createPosition.getX(); // CraftBukkit - providable position
        """);
        source.replace("before PortalTravelAgent/createPortal(Entity)/plus [13/25]", "after PortalTravelAgent/createPortal(Entity)/plus [14/25]", """
                        for (j2 = k - createRadius; j2 <= k + createRadius; ++j2) { // CraftBukkit - createRadius
                            d2 = (double) j2 + 0.5D - createPosition.getZ(); // CraftBukkit - providable position
        """);
        source.insert("before PortalTravelAgent/createPortal(Entity)/if [10/11]", """
                org.bukkit.craftbukkit.util.BlockStateListPopulator blockList = new org.bukkit.craftbukkit.util.BlockStateListPopulator(this.world); // CraftBukkit - Use BlockStateListPopulator
        """);
        source.replace("PortalTravelAgent/createPortal(Entity)/call setTypeUpdate", """
                                blockList.setTypeAndData(blockposition_mutableblockposition, flag1 ? Blocks.OBSIDIAN.getBlockData() : Blocks.AIR.getBlockData(), 3); // CraftBukkit
        """);
        source.replace("after PortalTravelAgent/createPortal(Entity)/plus [24/25]", "tail PortalTravelAgent/createPortal(Entity)/block [32/34]", """
                            blockList.setTypeAndData(blockposition_mutableblockposition, Blocks.OBSIDIAN.getBlockData(), 3); // CraftBukkit
        """);
        source.replace("PortalTravelAgent/createPortal(Entity)/use iblockdata", """
                        blockList.setTypeAndData(blockposition_mutableblockposition, iblockdata, 18); // CraftBukkit
        """);
        source.insert("before PortalTravelAgent/createPortal(Entity)/return", """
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
