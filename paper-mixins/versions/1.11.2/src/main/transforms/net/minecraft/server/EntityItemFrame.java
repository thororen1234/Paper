package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityItemFrame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use javax", """
        // Spigot start
        import java.util.UUID;
        import org.apache.commons.codec.Charsets;
        // Spigot end
        """);
        source.insert("before EntityItemFrame/damageEntity(DamageSource, float)/call b", """
                        // CraftBukkit start - fire EntityDamageEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f, false) || this.dead) {
                            return true;
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityItemFrame/b(ItemStack)/plus", """
                        worldmap.decorations.remove(UUID.nameUUIDFromBytes(("frame-" + this.getId()).getBytes(Charsets.US_ASCII))); // Spigot
        """);
    }
}
