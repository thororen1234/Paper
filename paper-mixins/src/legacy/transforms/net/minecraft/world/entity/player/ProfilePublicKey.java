package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProfilePublicKey implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.20.4 {
        source.replace("ProfilePublicKey/createValidated(SignatureValidator, UUID, ProfilePublicKey.Data)/throw",
        //?} else {
        /*source.replace("after ProfilePublicKey/createValidated(SignatureValidator, UUID, ProfilePublicKey.Data, Duration)/call hasExpired", "before ProfilePublicKey/createValidated(SignatureValidator, UUID, ProfilePublicKey.Data, Duration)/logical_complement", """
                    throw new ProfilePublicKey.ValidationException(EXPIRED_PROFILE_PUBLIC_KEY, org.bukkit.event.player.PlayerKickEvent.Cause.EXPIRED_PROFILE_PUBLIC_KEY); // Paper - kick event causes
        """);
        source.replace("after ProfilePublicKey/createValidated(SignatureValidator, UUID, ProfilePublicKey.Data, Duration)/logical_complement", "after ProfilePublicKey/createValidated(SignatureValidator, UUID, ProfilePublicKey.Data, Duration)/use INVALID_SIGNATURE",
        *///?}
            """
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
