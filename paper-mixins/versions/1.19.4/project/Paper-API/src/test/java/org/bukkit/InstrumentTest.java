package org.bukkit;

import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;
import org.junit.Test;

public class InstrumentTest {
    @Test
    public void getByType() {
        for (Instrument instrument : Instrument.values()) {
            // Paper - byte magic values are still used

            assertThat(Instrument.getByType(instrument.getType()), is(instrument));
        }
    }
}
