package com.zombieclient;

import com.zombieclient.net.ZombieNet;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class Badges {
    public static final Set<UUID> USERS = new HashSet<>();

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ZombieNet.Users.TYPE, (payload, context) -> {
            USERS.clear();
            USERS.addAll(payload.ids());
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (ClientPlayNetworking.canSend(ZombieNet.Hello.TYPE))
                ClientPlayNetworking.send(new ZombieNet.Hello());
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> USERS.clear());
    }
}
