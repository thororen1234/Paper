package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFishingRod implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.player.PlayerFishEvent; // CraftBukkit
        """);
        source.insert("before ItemFishingRod/<init>(Item.Info)/world", """
                // CraftBukkit start - obfuscator went a little crazy
                /*
        """);
        source.insert("tail ItemFishingRod/<init>(Item.Info)", """
                */
                // CraftBukkit end
        """);
        source.replace("ItemFishingRod/a(World, EntityHuman, EnumHand)/access ENTITY_FISHING_BOBBER_THROW", """
                    // world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_FISHING_BOBBER_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemFishingRod.i.nextFloat() * 0.4F + 0.8F));
        """);
        source.replace("ItemFishingRod/a(World, EntityHuman, EnumHand)/call addEntity", """
                        // CraftBukkit start
                        EntityFishingHook entityfishinghook = new EntityFishingHook(entityhuman, world, j, i);
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), null, (org.bukkit.entity.FishHook) entityfishinghook.getBukkitEntity(), PlayerFishEvent.State.FISHING);
                        world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            entityhuman.hookedFish = null;
                            return new InteractionResultWrapper(EnumInteractionResult.PASS, itemstack);
                        }
                        world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_FISHING_BOBBER_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemFishingRod.i.nextFloat() * 0.4F + 0.8F));
                        world.addEntity(entityfishinghook);
                        // CraftBukkit end
        """);
    }
}
