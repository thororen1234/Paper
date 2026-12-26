package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DisconnectionDetails implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DisconnectionDetails/reason", """
        // Paper start - Configuration API: add support for enhanced disconnection causes
        public record DisconnectionDetails(Component reason, Optional<Path> report, Optional<URI> bugReportLink, Optional<Component> quitMessage, Optional<io.papermc.paper.connection.DisconnectionReason> disconnectionReason) {
            public DisconnectionDetails(Component reason, Optional<Path> report, Optional<URI> bugReportLink) {
                this(reason, report, bugReportLink, Optional.empty(), Optional.empty());
            }
        // Paper end - Configuration API: add support for enhanced disconnection causes

        """);
    }
}
