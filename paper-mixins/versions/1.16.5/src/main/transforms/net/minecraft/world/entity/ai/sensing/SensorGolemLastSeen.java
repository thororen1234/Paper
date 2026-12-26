package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SensorGolemLastSeen implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SensorGolemLastSeen/a(EntityLiving)/flag", "before SensorGolemLastSeen/a(EntityLiving)/return", """
                    boolean flag = optional.get().stream().anyMatch((entityliving1) -> { // Paper - decompile fixes
        """);
        source.insert("before SensorGolemLastSeen/b(EntityLiving)", """
            public static void setDetectedRecently(EntityLiving entityLiving) { b(entityLiving); } // Paper - OBFHELPER
        """);
    }
}
