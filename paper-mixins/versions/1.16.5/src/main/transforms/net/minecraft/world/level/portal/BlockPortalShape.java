package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPortalShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access entity", """
        import net.minecraft.world.item.context.ItemActionContext;
        """);
        source.insert("after access phys", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftPortalEvent;
        import org.bukkit.event.world.PortalCreateEvent;
        // CraftBukkit end
        """);
        source.insert("after BlockPortalShape/width", """
            org.bukkit.craftbukkit.util.BlockStateListPopulator blocks; // CraftBukkit - add field
        """);
        source.insert("head BlockPortalShape/<init>(GeneratorAccess, BlockPosition, EnumDirection.EnumAxis)", """
                blocks = new org.bukkit.craftbukkit.util.BlockStateListPopulator(generatoraccess.getMinecraftWorld()); // CraftBukkit
        """);
        source.insert("head BlockPortalShape/a(BlockPosition, EnumDirection)/block [4/5]", """
                            blocks.setTypeAndData(blockposition_mutableblockposition, iblockdata, 18); // CraftBukkit - lower left / right
        """);
        source.insert("after BlockPortalShape/a(BlockPosition, EnumDirection)/if [3/3]", """
                    blocks.setTypeAndData(blockposition_mutableblockposition, iblockdata1, 18); // CraftBukkit - bottom row
        """);
        source.insert("after BlockPortalShape/a(BlockPosition.MutableBlockPosition, int)/if", """
                    blocks.setTypeAndData(blockposition_mutableblockposition1, this.b.getType(blockposition_mutableblockposition1), 18); // CraftBukkit - upper row
        """);
        source.insert("tail BlockPortalShape/a(BlockPosition.MutableBlockPosition)/block [2/7]", """
                    // CraftBukkit start - left and right
                    blocks.setTypeAndData(blockposition_mutableblockposition.g(this.position).c(EnumDirection.UP, i).c(this.d, -1), this.b.getType(blockposition_mutableblockposition), 18);
                    blocks.setTypeAndData(blockposition_mutableblockposition.g(this.position).c(EnumDirection.UP, i).c(this.d, this.width), this.b.getType(blockposition_mutableblockposition), 18);
                    // CraftBukkit end
        """);
        source.replace("before BlockPortalShape/createPortal()", "head BlockPortalShape/createPortal()", """
            // CraftBukkit start - return boolean
            // Paper start - ItemActionContext param
            @Deprecated public boolean createPortal() { return this.createPortal(null); }
            public boolean createPortal(ItemActionContext itemActionContext) {
                // Paper end
                org.bukkit.World bworld = this.b.getMinecraftWorld().getWorld();

                // Copy below for loop
        """);
        source.insert("after BlockPortalShape/createPortal()/minus", """
                    blocks.setTypeAndData(blockposition, iblockdata, 18);
                });
                PortalCreateEvent event = new PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) blocks.getList(), bworld, itemActionContext == null || itemActionContext.getEntity() == null ? null : itemActionContext.getEntity().getBukkitEntity(), PortalCreateEvent.CreateReason.FIRE); // Paper - pass entity param
                this.b.getMinecraftWorld().getMinecraftServer().server.getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    return false;
                }
                // CraftBukkit end
                BlockPosition.a(this.position, this.position.shift(EnumDirection.UP, this.height - 1).shift(this.d, this.width - 1)).forEach((blockposition) -> {
        """);
        source.insert("tail BlockPortalShape/createPortal()", """
                return true; // CraftBukkit
        """);
        source.replace("before BlockPortalShape/a(WorldServer, BlockUtil.Rectangle, EnumDirection.EnumAxis, Vec3D, EntitySize, Vec3D, float, float)", "head BlockPortalShape/a(WorldServer, BlockUtil.Rectangle, EnumDirection.EnumAxis, Vec3D, EntitySize, Vec3D, float, float)", """
            public static ShapeDetectorShape a(WorldServer worldserver, BlockUtil.Rectangle blockutil_rectangle, EnumDirection.EnumAxis enumdirection_enumaxis, Vec3D vec3d, EntitySize entitysize, Vec3D vec3d1, float f, float f1, CraftPortalEvent portalEventInfo) { // CraftBukkit // PAIL rename toDetectorShape
        """);
        source.replace("before BlockPortalShape/a(WorldServer, BlockUtil.Rectangle, EnumDirection.EnumAxis, Vec3D, EntitySize, Vec3D, float, float)/return", "tail BlockPortalShape/a(WorldServer, BlockUtil.Rectangle, EnumDirection.EnumAxis, Vec3D, EntitySize, Vec3D, float, float)", """
                return new ShapeDetectorShape(vec3d3, vec3d2, f + (float) i, f1, worldserver, portalEventInfo); // CraftBukkit
        """);
    }
}
