package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProfilePublicKey implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ProfilePublicKey/createValidated(SignatureValidator, UUID, ProfilePublicKey.Data)/throw", """
                    throw new ProfilePublicKey.ValidationException(INVALID_SIGNATURE, org.bukkit.event.player.PlayerKickEvent.Cause.INVALID_PUBLIC_KEY_SIGNATURE); // Paper - kick event causes
        """);
        source.insert("head ProfilePublicKey/ValidationException", """
                public final org.bukkit.event.player.PlayerKickEvent.Cause kickCause; // Paper
                @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper
        """);
        source.insert("head ProfilePublicKey/ValidationException/<init>(Component)", """
                    // Paper start
                    this(messageText, org.bukkit.event.player.PlayerKickEvent.Cause.UNKNOWN);
                }
                public ValidationException(Component messageText, org.bukkit.event.player.PlayerKickEvent.Cause kickCause) {
                    // Paper end
        """);
        source.insert("tail ProfilePublicKey/ValidationException/<init>(Component)", """
                    this.kickCause = kickCause; // Paper
        """);
    }
}
