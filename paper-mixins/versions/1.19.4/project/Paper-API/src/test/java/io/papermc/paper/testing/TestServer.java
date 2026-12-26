package io.papermc.paper.testing;

import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Server;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.SimplePluginManager;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestServer {

    @SuppressWarnings("removal")
    public static void setup() {
        //noinspection ConstantValue
        if (Bukkit.getServer() != null) {
            return;
        }

        final Server dummyServer = mock(Server.class);

        final Logger logger = Logger.getLogger(TestServer.class.getCanonicalName());
        when(dummyServer.getLogger()).thenReturn(logger);
        when(dummyServer.getName()).thenReturn(TestServer.class.getSimpleName());
        when(dummyServer.getVersion()).thenReturn("Version_" + TestServer.class.getPackage().getImplementationVersion());
        when(dummyServer.getBukkitVersion()).thenReturn("BukkitVersion_" + TestServer.class.getPackage().getImplementationVersion());


        final Thread currentThread = Thread.currentThread();
        when(dummyServer.isPrimaryThread()).thenAnswer(ignored -> Thread.currentThread().equals(currentThread));

        when(dummyServer.getTag(anyString(), any(NamespacedKey.class), any())).thenAnswer(ignored -> new EmptyTag());

        when(dummyServer.getRegistry(any())).thenAnswer(ignored -> new EmptyRegistry());
        when(dummyServer.getScoreboardCriteria(anyString())).thenReturn(null);

        Bukkit.setServer(dummyServer);
    }

}
