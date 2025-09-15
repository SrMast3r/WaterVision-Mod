package me.srrapero720.watervision.common.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class VisionNetwork {

    public static void init() {
        PayloadTypeRegistry.playS2C().register(PlayVideoPacket.TYPE, PlayVideoPacket.CODEC);
    }

    @Environment(EnvType.CLIENT)
    public static void initClient() {
        ClientPlayNetworking.registerGlobalReceiver(PlayVideoPacket.TYPE, PlayVideoPacket::receive);
    }


}
