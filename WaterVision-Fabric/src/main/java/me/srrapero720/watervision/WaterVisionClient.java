package me.srrapero720.watervision;

import com.mojang.blaze3d.opengl.GlStateManager;
import me.srrapero720.watervision.client.render.RendererWrapper;
import me.srrapero720.watervision.common.commands.VisionCommands;
import me.srrapero720.watervision.common.network.VisionNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.watermedia.api.image.ImageAPI;

public class WaterVisionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            client.getTextureManager().register(WaterVision.LOADING_ANIM_TEXTURE, new RendererWrapper(ImageAPI.loadingGif("watervision")));
            GlStateManager._bindTexture(0);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (WaterVision.ticks == Integer.MAX_VALUE) WaterVision.ticks = 0;
            WaterVision.ticks++;
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                VisionCommands.registerClient(dispatcher)
        );

        VisionNetwork.initClient();
    }
}
