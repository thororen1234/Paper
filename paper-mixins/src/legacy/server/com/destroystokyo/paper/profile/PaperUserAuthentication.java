package com.destroystokyo.paper.profile;

import com.mojang.authlib.Agent;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.authlib.yggdrasil.YggdrasilUserAuthentication;
//? if >= 1.16.5 {
import java.util.UUID;
//?}

public class PaperUserAuthentication extends YggdrasilUserAuthentication {
    public PaperUserAuthentication(YggdrasilAuthenticationService authenticationService, Agent agent) {
        //? if >= 1.16.5 {
        super(authenticationService, UUID.randomUUID().toString(), agent);
        //?} else {
        /*super(authenticationService, agent);
        *///?}
    }
}
