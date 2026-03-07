package dev.lethargistic.spooky.spook;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.lethargistic.spooky.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnimMngr {
    public static boolean runGif = false;
    public static String curSheet = "";
    public static int curFrame = 0;
    public static int tick = 0;
    public static int totalFrames = 0;

    public static final int SPEED_TPF = 2;
    // if you're making a resourcepack for this (for some reason),
    // make sure the spritesheet has 10 columns
    // you can make a spritesheet from an image
    // sequence with ffmpeg or similar
    public static final int COLUMNS = 10;
    // you can technically use anything below this width/height too
    public static final int FRAME_W = 1280;
    public static final int FRAME_H = 720;

    private static final ResourceLocation META = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
            "skeltons/skelsheets.json");

    private static final Map<String, Integer> sheetFrames = new HashMap<>();
    private static final List<String> sheetNames = new ArrayList<>();

    public static void init() {
        sheetNames.clear();
        sheetFrames.clear();
        try (InputStream is = Minecraft.getInstance().getResourceManager().open(META)) {
            JsonObject json = JsonParser.parseReader(new InputStreamReader(is)).getAsJsonObject();
            JsonArray sheets = json.getAsJsonArray("sheets");
            for (int i = 0; i < sheets.size(); i++) {
                JsonObject sheet = sheets.get(i).getAsJsonObject();
                String name = sheet.get("name").getAsString();
                int frames = sheet.get("frames").getAsInt();
                sheetFrames.put(name, frames);
                sheetNames.add(name);
            }
            // i think this works for preloading it (since there is no lag on first run)
            // but im not entirely sure
            for (String name : sheetNames) {
                ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "skeltons/" + name + ".png");
                Minecraft.getInstance().getTextureManager().register(rl, new SimpleTexture(rl));
            }
        } catch (IOException e) {
            Constants.LOG.error("ICA: Skelsheet json failed to load! *bone crackling noises*", e);
        }
    }

    public static void selectSpooky() {
        if (sheetNames.isEmpty()) return;

        String name = sheetNames.get(RandomSource.create().nextInt(sheetNames.size()));
        curSheet = name;
        totalFrames = sheetFrames.get(name);
        curFrame = 0;
        tick = 0;
        runGif = true;
    }

    public static ResourceLocation getCurSheetRL() {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                "skeltons/" + curSheet + ".png");
    }
}