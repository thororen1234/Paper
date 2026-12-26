package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobEffectAttackDamage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head MobEffectAttackDamage/a(int, AttributeModifier)", "tail MobEffectAttackDamage/a(int, AttributeModifier)", """
                // PaperSpigot - Configurable modifiers for strength and weakness effects
                return this.id == MobEffectList.WEAKNESS.id ? (double) (org.github.paperspigot.PaperSpigotConfig.weaknessEffectModifier * (float) (i + 1)) : org.github.paperspigot.PaperSpigotConfig.strengthEffectModifier * (double) (i + 1);
        """);
    }
}
