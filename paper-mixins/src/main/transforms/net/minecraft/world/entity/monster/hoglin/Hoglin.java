package io.papermc.paper.transforms.net.minecraft.world.entity.monster.hoglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Hoglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Hoglin/finishConversion()/call convertTo", "after Hoglin/finishConversion()/call single", """
                final Entity converted = this.convertTo( // Paper - Fix issues with mob conversion; reset to prevent event spam
                    EntityTypes.ZOGLIN, ConversionParams.single(this, true, false), zoglin -> {zoglin.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0));}, org.bukkit.event.entity.EntityTransformEvent.TransformReason.PIGLIN_ZOMBIFIED, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.PIGLIN_ZOMBIFIED // CraftBukkit - add spawn and transform reasons
        """);
        source.insert("after Hoglin/finishConversion()/call convertTo", """
                // Paper start - Fix issues with mob conversion; reset to prevent event spam
                if (converted == null) {
                    this.timeInOverworld = 0;
                }
                // Paper end - Fix issues with mob conversion
        """);
    }
}
