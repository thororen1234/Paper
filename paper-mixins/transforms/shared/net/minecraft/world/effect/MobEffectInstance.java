package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobEffectInstance implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MobEffectInstance/tickServer(ServerLevel, LivingEntity, Runnable)/call applyEffectTick", """
                    && new io.papermc.paper.event.entity.EntityEffectTickEvent(target.getBukkitEntity(), org.bukkit.craftbukkit.potion.CraftPotionEffectType.minecraftHolderToBukkit(this.effect), this.amplifier).callEvent() // Paper - Add EntityEffectTickEvent
        """);
        source.replace("MobEffectInstance/downgradeToHiddenEffect()/equal_to", """
                // Paper start - Fix MC-259832
                if (this.duration != 0 || this.hiddenEffect == null) return false;

                do {
        """);
        source.replace("after MobEffectInstance/downgradeToHiddenEffect()/assignment", "after MobEffectInstance/downgradeToHiddenEffect()/if", """
                } while (this.duration == 0 && this.hiddenEffect != null);

                return true;
                // Paper end - Fix MC-259832
        """);
        source.replace("MobEffectInstance/Details/use ByteBuf", """
                public static final StreamCodec<net.minecraft.network.FriendlyByteBuf, MobEffectInstance.Details> STREAM_CODEC = StreamCodec.recursive( // Paper - Track codec depth
        """);
        source.replace("MobEffectInstance/Details/use subCodec", """
                        subCodec.apply(ByteBufCodecs::increaseDepth).apply(ByteBufCodecs::optional), // Paper - Track codec depth
        """);
    }
}
