package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownExperienceBottle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrownExperienceBottle/onHit(HitResult)/type_cast", """
                    ExperienceOrb.award((ServerLevel) this.level(), this.position(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.EXP_BOTTLE, this.getOwner(), this); // Paper
        """);
    }
}
