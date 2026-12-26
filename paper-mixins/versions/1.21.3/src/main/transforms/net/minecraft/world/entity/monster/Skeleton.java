package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Skeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Skeleton/doFreezeConversion()", "after Skeleton/doFreezeConversion()/call single", """
                final Stray stray = this.convertTo(EntityType.STRAY, ConversionParams.single(this, true, true), (entityskeletonstray) -> { // Paper - Fix issues with mob conversion; reset conversion time to prevent event spam
        """);
        source.replace("before Skeleton/doFreezeConversion()/use org", "tail Skeleton/doFreezeConversion()", """
                }, org.bukkit.event.entity.EntityTransformEvent.TransformReason.FROZEN, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.FROZEN);// CraftBukkit - add spawn and transform reasons

                // Paper start - Fix issues with mob conversion; reset conversion time to prevent event spam
                if (stray == null) {
                    this.conversionTime = 300;
                }
                // Paper end - Fix issues with mob conversion

        """);
    }
}
