package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GenericAttributes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after GenericAttributes/LOGGER", "after GenericAttributes/MAX_HEALTH", """
            // Spigot start
            public static final IAttribute MAX_HEALTH = (new AttributeRanged((IAttribute) null, "generic.maxHealth", 20.0D, 0.0D, org.spigotmc.SpigotConfig.maxHealth)).a("Max Health").a(true);
        """);
        source.replace("before GenericAttributes/MOVEMENT_SPEED", "before GenericAttributes/FLYING_SPEED", """
            public static final IAttribute MOVEMENT_SPEED = (new AttributeRanged((IAttribute) null, "generic.movementSpeed", 0.699999988079071D, 0.0D, org.spigotmc.SpigotConfig.movementSpeed)).a("Movement Speed").a(true);
        """);
        source.replace("after GenericAttributes/FLYING_SPEED", "after GenericAttributes/ATTACK_DAMAGE", """
            public static final IAttribute ATTACK_DAMAGE = new AttributeRanged((IAttribute) null, "generic.attackDamage", 2.0D, 0.0D, org.spigotmc.SpigotConfig.attackDamage);
        """);
        source.insert("after GenericAttributes/LUCK", """
            // Spigot end
        """);
    }
}
