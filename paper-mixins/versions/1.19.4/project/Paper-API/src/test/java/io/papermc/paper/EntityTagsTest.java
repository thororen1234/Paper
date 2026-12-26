package io.papermc.paper;

import io.papermc.paper.tag.EntityTags;
import io.papermc.paper.testing.TestServer;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.junit.Test;

public class EntityTagsTest {

    @Test
    public void testInitialize() {
        try {
            TestServer.setup();
            EntityTags.HORSES.getValues();
            assert true;
        } catch (Throwable e) {
            Bukkit.getLogger().log(Level.SEVERE, e.getMessage(), e);
            assert false;
        }
    }
}
