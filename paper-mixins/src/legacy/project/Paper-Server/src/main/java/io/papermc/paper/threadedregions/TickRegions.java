package io.papermc.paper.threadedregions;

// placeholder class for Folia
public class TickRegions {

    public static int getRegionChunkShift() {
        //? if >= 1.21.1 {
        return ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ThreadedTicketLevelPropagator.SECTION_SHIFT;
        //?} else {
        /*return 4;
        *///?}
    }
}
