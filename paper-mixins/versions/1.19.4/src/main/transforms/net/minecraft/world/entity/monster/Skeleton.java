package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Skeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Skeleton/doFreezeConversion()", "before Skeleton/doFreezeConversion()/type_cast", """
                Stray stray = this.convertTo(EntityType.STRAY, true, org.bukkit.event.entity.EntityTransformEvent.TransformReason.FROZEN, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.FROZEN); // CraftBukkit - add spawn and transform reasons // Paper - track result of conversion
                if (stray != null && !this.isSilent()) { // Paper - only send event if conversion succeeded
        """);
        source.insert("after Skeleton/doFreezeConversion()/if", """
                // Paper start - reset conversion time to prevent event spam
                if (stray == null) {
                    this.conversionTime = 300;
                }
                // Paper end
        """);
    }
}
