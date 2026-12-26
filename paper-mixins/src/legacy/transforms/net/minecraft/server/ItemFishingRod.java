package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFishingRod implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.player.PlayerFishEvent; // CraftBukkit
        """);
        source.insert("before ItemFishingRod/a(ItemStack, World, EntityHuman, EnumHand)/plus", """
                    // CraftBukkit start
                    EntityFishingHook hook = new EntityFishingHook(world, entityhuman);
                    PlayerFishEvent playerFishEvent = new PlayerFishEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), null, (org.bukkit.entity.Fish) hook.getBukkitEntity(), PlayerFishEvent.State.FISHING);
                    world.getServer().getPluginManager().callEvent(playerFishEvent);

                    if (playerFishEvent.isCancelled()) {
                        entityhuman.hookedFish = null;
                        return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack);
                    }
                    // CraftBukkit end
        """);
        source.replace("ItemFishingRod/a(ItemStack, World, EntityHuman, EnumHand)/call addEntity", """
                        world.addEntity(hook); // CraftBukkit - moved creation up
        """);
    }
}
