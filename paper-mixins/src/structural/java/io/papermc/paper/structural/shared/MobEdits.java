package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class MobEdits {

    private MobEdits() {
    }

    public static void tickInactiveMob(final Source source) {
        source.insert("before Mob/getMoveControl()", """
            // Paper start
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (this.goalSelector.inactiveTick()) {
                    this.goalSelector.tick();
                }
                if (this.targetSelector.inactiveTick()) {
                    this.targetSelector.tick();
                }
            }
            // Paper end

        """);
    }
}
