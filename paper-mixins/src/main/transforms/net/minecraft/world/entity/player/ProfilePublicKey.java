package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProfilePublicKey implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ProfilePublicKey/createValidated(SignatureValidator, UUID, ProfilePublicKey.Data)/throw", """
                    throw new ProfilePublicKey.ValidationException(INVALID_SIGNATURE, org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PUBLIC_KEY_SIGNATURE); // Paper - kick event causes
        """);
        source.insert("before ProfilePublicKey/ValidationException/<init>(Component)", """
                public final org.bukkit.event.player.PlayerKickEvent.Cause kickCause; // Paper

                @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper
        """);
        source.insert("before ProfilePublicKey/ValidationException/<init>(Component)/call super", """
                    // Paper start
                    this(component, org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
                }

                public ValidationException(Component component, org.bukkit.event.player.PlayerKickEvent.Cause kickCause) {
                    // Paper end
        """);
        source.insert("after ProfilePublicKey/ValidationException/<init>(Component)/call super", "            this.kickCause = kickCause; // Paper\n");
    }
}
