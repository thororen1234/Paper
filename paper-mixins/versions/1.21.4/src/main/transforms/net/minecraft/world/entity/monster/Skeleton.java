package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Skeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Skeleton/doFreezeConversion()", "after Skeleton/doFreezeConversion()/mob", """
                final Stray stray = this.convertTo(EntityType.STRAY, ConversionParams.single(this, true, true), mob -> { // Paper - Fix issues with mob conversion; reset conversion time to prevent event spam
        """);
        source.replace("after Skeleton/doFreezeConversion()/if", "tail Skeleton/doFreezeConversion()", """
                // Paper start - add spawn and transform reasons
                }, org.bukkit.event.entity.EntityTransformEvent.TransformReason.FROZEN, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.FROZEN);
                if (stray == null) {
                    // Reset conversion time to prevent event spam
                    this.conversionTime = 300;
                }
                // Paper end - add spawn and transform reasons
        """);
    }
}
