package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundInteractPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ServerboundInteractPacket", "after ServerboundInteractPacket/action", """
            private final int entityId; public final int getEntityId() { return this.entityId; } // Paper - add accessor
            private final ServerboundInteractPacket.Action action; public final ServerboundInteractPacket.ActionType getActionType() { return this.action.getType(); } // Paper - add accessor
        """);
    }
}
