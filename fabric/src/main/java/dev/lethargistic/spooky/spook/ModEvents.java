package dev.lethargistic.spooky.spook;

import dev.lethargistic.spooky.Constants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

import static dev.lethargistic.spooky.spook.AnimMngr.*;

@Environment(EnvType.CLIENT)
public class ModEvents {
    private static int pendingSpookyTicks = -1;

    // fabric seems to not have a playsound event rip

    public static void register() {
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public ResourceLocation getFabricId() {
                        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "anim_mngr");
                    }

                    @Override
                    public void onResourceManagerReload(ResourceManager manager) {
                        AnimMngr.init();
                    }
                }
        );

        HudRenderCallback.EVENT.register((graphics, tickDelta) -> {
            if (!runGif) return;

            Minecraft mc = Minecraft.getInstance();
            int screenW = mc.getWindow().getGuiScaledWidth();
            int screenH = mc.getWindow().getGuiScaledHeight();

            int col = curFrame % COLUMNS;
            int row = curFrame / COLUMNS;
            int sheetW = FRAME_W * COLUMNS;
            int sheetH = FRAME_H * ((totalFrames + COLUMNS - 1) / COLUMNS);

            graphics.blit(getCurSheetRL(), 0, 0, screenW, screenH,
                    col * FRAME_W, row * FRAME_H, FRAME_W, FRAME_H, sheetW, sheetH);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pendingSpookyTicks > 0) {
                pendingSpookyTicks--;
            } else if (pendingSpookyTicks == 0) {
                pendingSpookyTicks = -1;
                AnimMngr.selectSpooky();
            }

            if (!runGif) return;

            tick++;
            if (tick >= SPEED_TPF) {
                tick = 0;
                curFrame++;
                if (curFrame >= totalFrames) {
                    curFrame = 0;
                    runGif = false;
                }
            }
        });
    }

    public static void triggerPendingSpooky() {
        pendingSpookyTicks = 10;
    }
}