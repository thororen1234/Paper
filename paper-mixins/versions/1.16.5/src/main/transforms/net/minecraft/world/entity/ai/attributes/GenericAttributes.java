package io.papermc.paper.transforms.net.minecraft.world.entity.ai.attributes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GenericAttributes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.replace("GenericAttributes/MAX_HEALTH", """
            public static final AttributeBase MAX_HEALTH = a("generic.max_health", (new AttributeRanged("attribute.name.generic.max_health", 20.0D, 1.0D, org.spigotmc.SpigotConfig.maxHealth)).a(true));
        """);
        source.replace("before GenericAttributes/MOVEMENT_SPEED", "before GenericAttributes/FLYING_SPEED", """
            public static final AttributeBase MOVEMENT_SPEED = a("generic.movement_speed", (new AttributeRanged("attribute.name.generic.movement_speed", 0.699999988079071D, 0.0D, org.spigotmc.SpigotConfig.movementSpeed)).a(true));
        """);
        source.replace("after GenericAttributes/FLYING_SPEED", "after GenericAttributes/ATTACK_DAMAGE", """
            public static final AttributeBase ATTACK_DAMAGE = a("generic.attack_damage", new AttributeRanged("attribute.name.generic.attack_damage", 2.0D, 0.0D, org.spigotmc.SpigotConfig.attackDamage));
        """);
        source.replace("head GenericAttributes/a(String, AttributeBase)", "tail GenericAttributes/a(String, AttributeBase)", """
                return (AttributeBase) IRegistry.a(IRegistry.ATTRIBUTE, s, attributebase); // CraftBukkit - decompile error
        """);
    }
}
