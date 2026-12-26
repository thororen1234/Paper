package com.destroystokyo.paper.network;

//? if >= 1.16.5 {
import net.minecraft.network.NetworkManager;
//?} else {
/*import net.minecraft.server.NetworkManager;
*///?}

class PaperStatusClient extends PaperNetworkClient implements StatusClient {

    PaperStatusClient(NetworkManager networkManager) {
        super(networkManager);
    }

}
