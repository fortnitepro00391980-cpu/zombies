package com.zombieclient.net;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Lets a server (or LAN host) running this mod tell players who else has Zombie Client. */
public class ZombieNet implements ModInitializer {
    public record Hello() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<Hello> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("zombieclient", "hello"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Hello> CODEC = StreamCodec.unit(new Hello());

        @Override
        public CustomPacketPayload.Type<Hello> type() {
            return TYPE;
        }
    }

    public record Users(List<UUID> ids) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<Users> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("zombieclient", "users"));
        public static final StreamCodec<ByteBuf, Users> CODEC =
                UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list()).map(Users::new, Users::ids);

        @Override
        public CustomPacketPayload.Type<Users> type() {
            return TYPE;
        }
    }

    private final Set<UUID> users = new HashSet<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(Hello.TYPE, Hello.CODEC);
        PayloadTypeRegistry.playS2C().register(Users.TYPE, Users.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Hello.TYPE, (payload, context) -> {
            users.add(context.player().getUUID());
            broadcast(context.server());
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            if (users.remove(handler.player.getUUID())) broadcast(server);
        });
    }

    private void broadcast(MinecraftServer server) {
        Users message = new Users(new ArrayList<>(users));
        for (ServerPlayer player : PlayerLookup.all(server)) {
            if (ServerPlayNetworking.canSend(player, Users.TYPE)) ServerPlayNetworking.send(player, message);
        }
    }
}
