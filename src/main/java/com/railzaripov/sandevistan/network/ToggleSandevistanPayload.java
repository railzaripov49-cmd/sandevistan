package com.railzaripov.sandevistan.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ToggleSandevistanPayload() implements CustomPayload {
    public static final Id<ToggleSandevistanPayload> ID =
        new Id<>(Identifier.of("sandevistan", "toggle"));
    public static final PacketCodec<RegistryByteBuf, ToggleSandevistanPayload> CODEC =
        PacketCodec.unit(new ToggleSandevistanPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}