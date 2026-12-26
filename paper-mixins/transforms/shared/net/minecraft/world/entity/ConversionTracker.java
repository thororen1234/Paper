package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConversionTracker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ConversionTracker/conversionTime", """
            // Paper start - add spawn and transform reasons
            private org.bukkit.event.entity.EntityTransformEvent.TransformReason transformReason = org.bukkit.event.entity.EntityTransformEvent.TransformReason.UNKNOWN;
            private org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT;

            public ConversionTracker<M> setEventReasons(final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason, final org.bukkit.event.entity.EntityTransformEvent.TransformReason transformReason) {
                this.spawnReason = spawnReason;
                this.transformReason = transformReason;
                return this;
            }
            // Paper end - add spawn and transform reasons
        """);
        source.replace("ConversionTracker/doConversion(ServerLevel)/call single", """
                M mob = this.mob.convertTo(this.convertsTo.get(), ConversionParams.single(this.mob, true, true), converted -> { // Paper - Fix issues with mob conversion; reset conversion time to prevent event spam
        """);
        source.replace("after ConversionTracker/doConversion(ServerLevel)/if [2/2]", "after ConversionTracker/doConversion(ServerLevel)/call convertTo", """
                // Paper start - add spawn and transform reasons
                }, this.transformReason, this.spawnReason);

                if (mob == null) {
                    // Reset conversion time to prevent event spam
                    this.conversionTime = this.totalConversionTime;
                }
                // Paper end - add spawn and transform reasons
        """);
    }
}
