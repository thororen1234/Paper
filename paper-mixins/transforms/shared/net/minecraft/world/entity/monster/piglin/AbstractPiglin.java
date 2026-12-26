package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractPiglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractPiglin/finishConversion(ServerLevel)/access convertTo", """
                net.minecraft.world.entity.Entity converted = this.convertTo( // Paper - Fix issues with mob conversion; reset to prevent event spam
        """);
        source.replace("AbstractPiglin/finishConversion(ServerLevel)/call addEffect", """
                    zombified -> {zombified.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0));}, org.bukkit.event.entity.EntityTransformEvent.TransformReason.PIGLIN_ZOMBIFIED, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.PIGLIN_ZOMBIFIED // CraftBukkit - add spawn and transform reasons
        """);
        source.insert("after AbstractPiglin/finishConversion(ServerLevel)/call convertTo", """
                // Paper start - Fix issues with mob conversion; reset to prevent event spam
                if (converted == null) {
                    this.timeInOverworld = 0;
                }
                // Paper end - Fix issues with mob conversion
        """);
    }
}
