package dev.lethargistic.spooky.spook;

import dev.lethargistic.spooky.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

import static dev.lethargistic.spooky.spook.AnimMngr.*;

@EventBusSubscriber(value = Dist.CLIENT, modid = Constants.MOD_ID)
public class ModEvents {
    private static int pendingSpookyTicks = -1;

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent e) {
        if (e.getName().equals("ambient.cave")) {
            pendingSpookyTicks = 10;
        }
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener((ResourceManagerReloadListener) manager -> AnimMngr.init());
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post e) {
        if (!runGif) return;

        Minecraft mc = Minecraft.getInstance();
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        int col = curFrame % COLUMNS;
        int row = curFrame / COLUMNS;
        int sheetW = FRAME_W * COLUMNS;
        int sheetH = FRAME_H * ((totalFrames + COLUMNS - 1) / COLUMNS);

        GuiGraphics graphics = e.getGuiGraphics();
        graphics.blit(getCurSheetRL(), 0, 0, screenW, screenH,
                col * FRAME_W, row * FRAME_H, FRAME_W, FRAME_H, sheetW, sheetH);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post e) {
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
    }
}
