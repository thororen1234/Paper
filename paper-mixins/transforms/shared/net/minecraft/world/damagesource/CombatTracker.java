package io.papermc.paper.transforms.net.minecraft.world.damagesource;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CombatTracker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("CombatTracker/call newArrayList", """
                public final List<CombatEntry> entries = new net.minecraft.util.ArrayListDeque<>(); // Paper - Fix mem leak (MC-301114); Use ArrayListDeque
            """);
        } else {
            source.replace("CombatTracker/entries", """
                public final List<CombatEntry> entries = new net.minecraft.util.ArrayListDeque<>(); // Paper - Fix mem leak (MC-301114); Use ArrayListDeque
            """);
        }
        source.insert("after CombatTracker/takingDamage", """
            public final io.papermc.paper.world.damagesource.PaperCombatTrackerWrapper paperCombatTracker; // Paper - Combat tracker API
        """);
        source.insert("after CombatTracker/<init>(LivingEntity)/use mob", """
                this.paperCombatTracker = new io.papermc.paper.world.damagesource.PaperCombatTrackerWrapper(this); // Paper - Combat tracker API
        """);
        source.insert("before CombatTracker/recordDamage(DamageSource, float)/call add", """
                // Paper start - Combat tracker API
                this.recordDamageAndCheckCombatState(entry);
            }

            public void recordDamageAndCheckCombatState(final CombatEntry entry) {
                final DamageSource source = entry.source();
                // Paper end - Combat tracker API
                // Paper start - Fix mem leak (MC-301114)
                final io.papermc.paper.configuration.type.number.IntOr.Disabled maxTrackingCombatEntries;
                if (!this.entries.isEmpty() && (maxTrackingCombatEntries = io.papermc.paper.configuration.GlobalConfiguration.get().misc.maxTrackingCombatEntries).enabled()) {
                    final int maxEntries = maxTrackingCombatEntries.intValue();
                    while (this.entries.size() > maxEntries) {
                        this.entries.removeFirst();
                    }
                }
                // Paper end - Fix mem leak (MC-301114)
        """);
        source.insert("before CombatTracker/recheckStatus()/wasInCombat", """
                    // Paper start - Combat tracker API
                    this.resetCombatState();
                }
            }

            public void resetCombatState() {
                {
                    // Paper end - Combat tracker API
        """);
    }
}
