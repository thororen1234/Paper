package io.papermc.paper.transforms.net.minecraft.world.entity.ai.control;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ControllerLook implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ControllerLook/a(Vec3D)", """
            public void lookAt(Vec3D vec3d) { a(vec3d); } // Paper - OBFHELPER
        """);
        source.insert("before ControllerLook/a(Entity, float, float)", """
            // Paper start
            public void lookAt(Entity entity) {
                this.lookAt(entity.locX(), getWantedY(entity), entity.locZ());
            }
            // Paper end

            public void lookAt(Entity entity, float f, float f1) { a(entity, f, f1); } // Paper - OBFHELPER
        """);
        source.insert("before ControllerLook/a(double, double, double)", """
            public void lookAt(double d0, double d1, double d2) { a(d0, d1, d2); } // Paper - OBFHELPER
        """);
        source.insert("before ControllerLook/a(double, double, double, float, float)", """
            public void lookAt(double d0, double d1, double d2, float f, float f1) { a(d0, d1, d2, f, f1); } // Paper - OBFHELPER
        """);
        source.insert("before ControllerLook/b(Entity)", """
            public static double getWantedY(Entity entity) { return b(entity); } // Paper - OBFHELPER
        """);
    }
}
