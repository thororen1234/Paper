package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerTickRateManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerTickRateManager/server", "    private boolean silent; // Paper - silence feedback when API requests sprint\n");
        if (source.version().equals("26.4.1")) {
            source.replace("ServerTickRateManager/stopSprinting(CommandSourceStack)/source", """
                public boolean stopSprinting(final @Nullable CommandSourceStack source) { // Paper - source can be nullable because finishTickSprint allows null
            """);
        }
        source.insert("before ServerTickRateManager/requestGameToSprint(int)/interrupted", """
                // Paper start - silence feedback when API requests sprint
                return requestGameToSprint(time, false);
            }

            public boolean requestGameToSprint(final int time, final boolean silent) {
                if (!isSprinting()) this.silent = silent;
                // Paper end - silence feedback when API requests sprint
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerTickRateManager/finishTickSprint()/use this [6/9]", """
                    // Paper start - silence feedback when API requests sprint
                    if (!this.silent) this.server
            """);
            source.insert("after ServerTickRateManager/finishTickSprint()/call sendSuccess", """
                    this.silent = false;
                    // Paper end - silence feedback when API requests sprint
            """);
        } else {
            source.replace("ServerTickRateManager/finishTickSprint(CommandSourceStack)/call sendSuccessAsServer", """
                        if (!this.silent) CommandSourceStack.sendSuccessAsServer(this.server, message, true); // Paper - silence feedback when API requests sprint
            """);
            source.replace("ServerTickRateManager/finishTickSprint(CommandSourceStack)/call sendSuccess", """
                        if (!this.silent) source.sendSuccess(message, true); // Paper - silence feedback when API requests sprint
            """);
            source.replace("after ServerTickRateManager/finishTickSprint(CommandSourceStack)/if", "before ServerTickRateManager/finishTickSprint(CommandSourceStack)/long_literal [4/4]", """
                    this.silent = false; // Paper - silence feedback when API requests sprint
            """);
        }
    }
}
