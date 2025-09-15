package me.srrapero720.watervision.common.network;

import me.srrapero720.watervision.WaterVision;
import me.srrapero720.watervision.client.screens.VisionScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

import java.net.URI;
import java.util.Objects;

public record PlayVideoPacket(
        String url,
        int volume,
        float speed,
        boolean stretch,
        float gameFadeDuration,
        float videoFadeDuration,
        boolean controls,
        boolean exit,
        int globalvolume // 👈 nuevo campo
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PlayVideoPacket> TYPE =
            new CustomPacketPayload.Type<>(Objects.requireNonNull(
                    ResourceLocation.tryBuild(WaterVision.ID, "video_command_execution"),
                    "Resource location was null"
            ));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayVideoPacket> CODEC =
            CustomPacketPayload.codec(PlayVideoPacket::write, PlayVideoPacket::new);

    public PlayVideoPacket(final RegistryFriendlyByteBuf buf) {
        this(
                buf.readUtf(),
                buf.readInt(),
                buf.readFloat(),
                buf.readBoolean(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readInt() // 👈 leemos globalvolume
        );
    }

    public void write(final RegistryFriendlyByteBuf buf) {
        buf.writeUtf(this.url);
        buf.writeInt(this.volume);
        buf.writeFloat(this.speed);
        buf.writeBoolean(this.stretch);
        buf.writeFloat(this.gameFadeDuration);
        buf.writeFloat(this.videoFadeDuration);
        buf.writeBoolean(this.controls);
        buf.writeBoolean(this.exit);
        buf.writeInt(this.globalvolume); // 👈 escribimos globalvolume
    }

    public static FriendlyByteBuf create(final String url, final int volume, final float speed,
                                         final boolean stretch, final float gameFadeDuration,
                                         final float videoFadeDuration, final boolean controls,
                                         final boolean exit, final int globalvolume) {
        final FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUtf(url);
        buf.writeInt(volume);
        buf.writeFloat(speed);
        buf.writeBoolean(stretch);
        buf.writeFloat(gameFadeDuration);
        buf.writeFloat(videoFadeDuration);
        buf.writeBoolean(controls);
        buf.writeBoolean(exit);
        buf.writeInt(globalvolume); // 👈 escribimos globalvolume
        return buf;
    }

    @Environment(EnvType.CLIENT)
    public void receive(ClientPlayNetworking.Context context) {
        final Minecraft client = context.client();
        client.execute(() -> this.execute(client,
                this.url, this.volume, this.speed, this.stretch,
                this.gameFadeDuration, this.videoFadeDuration,
                this.controls, this.exit, this.globalvolume));
    }

    @Environment(EnvType.CLIENT)
    private void execute(final Minecraft client, final String url, final int volume, final float speed,
                         final boolean stretch, final float gameFadeDuration, final float videoFadeDuration,
                         final boolean controls, final boolean exit, final int globalvolume) {

        if (globalvolume >= 0) {
            if (globalvolume == 0) {
                client.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.001);
            } else {
                client.options.getSoundSourceOptionInstance(SoundSource.MASTER).set((double) (globalvolume / 100f));
            }
        }

        client.setScreen(new VisionScreen(
                URI.create(url),
                volume,
                speed,
                stretch,
                gameFadeDuration,
                videoFadeDuration,
                controls,
                exit
        ));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
