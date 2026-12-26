package io.papermc.paper.transforms.net.minecraft.world.food;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FoodProperties implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FoodProperties/onConsume(Level, LivingEntity, ItemStack, Consumable)/call eat", """
                    player.getFoodData().eat(this, stack, (net.minecraft.server.level.ServerPlayer) player); // CraftBukkit
        """);
    }
}
