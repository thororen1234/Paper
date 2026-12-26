package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapeDetectorShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access phys", """

        // CraftBukkit start
        import net.minecraft.server.level.WorldServer;
        import org.bukkit.craftbukkit.event.CraftPortalEvent;
        // CraftBukkit end
        """);
        source.insert("after ShapeDetectorShape/pitch", """
            // CraftBukkit start
            public final WorldServer world;
            public final CraftPortalEvent portalEventInfo;
        """);
        source.replace("before ShapeDetectorShape/<init>(Vec3D, Vec3D, float, float)", "head ShapeDetectorShape/<init>(Vec3D, Vec3D, float, float)", """
            public ShapeDetectorShape(Vec3D vec3d, Vec3D vec3d1, float f, float f1, WorldServer world, CraftPortalEvent portalEventInfo) {
                this.world = world;
                this.portalEventInfo = portalEventInfo;
                // CraftBukkit end
        """);
    }
}
