package dev.aldi.sayuti.block;

import android.content.Context;
import android.os.Environment;

import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;

import mod.hey.studios.util.Helper;
import mod.hilal.saif.blocks.BlocksHandler;
import pro.sketchware.SketchApplication;
import pro.sketchware.utility.FileUtil;

public class ExtraBlockFile {

    private static final String BUILT_IN_BLOCKS_ASSET = "blocks/blocks.json";

    public static final File EXTRA_BLOCKS_DATA_FILE = new File(Environment.getExternalStorageDirectory(),
            ".sketchware/resources/block/My Block/block.json");
    public static final File EXTRA_BLOCKS_PALETTE_FILE = new File(Environment.getExternalStorageDirectory(),
            ".sketchware/resources/block/My Block/palette.json");

    public static ArrayList<HashMap<String, Object>> buildInBlocks = new ArrayList<>();
    private static ArrayList<HashMap<String, Object>> cachedBuiltInBlocks;

    public static ArrayList<HashMap<String, Object>> getExtraBlockData() {
        ArrayList<HashMap<String, Object>> extraBlocks = new Gson().fromJson(getExtraBlockFile(), Helper.TYPE_MAP_LIST);

        buildInBlocks.clear();
        loadBuiltInBlocks(buildInBlocks);
        extraBlocks.addAll(buildInBlocks);

        return extraBlocks;
    }

    public static void prewarmBuiltInBlocks() {
        loadBuiltInBlocks(new ArrayList<>());
    }

    private static synchronized void loadBuiltInBlocks(ArrayList<HashMap<String, Object>> target) {
        if (cachedBuiltInBlocks != null) {
            target.addAll(cachedBuiltInBlocks);
            return;
        }
        ArrayList<HashMap<String, Object>> blocks = new ArrayList<>();
        boolean loaded = false;
        Context context = SketchApplication.getContext();
        if (context != null) {
            try (InputStream input = context.getAssets().open(BUILT_IN_BLOCKS_ASSET)) {
                ArrayList<HashMap<String, Object>> parsed = new Gson().fromJson(
                        new String(input.readAllBytes(), StandardCharsets.UTF_8), Helper.TYPE_MAP_LIST);
                if (parsed != null) {
                    blocks.addAll(parsed);
                    loaded = true;
                }
            } catch (IOException ignored) {
            }
        }
        if (!loaded) {
            BlocksHandler.builtInBlocks(blocks);
        }
        cachedBuiltInBlocks = blocks;
        target.addAll(blocks);
    }

    /**
     * @return Non-empty content of {@link ExtraBlockFile#EXTRA_BLOCKS_DATA_FILE},
     * as cases of <code>""</code> as file content return <code>"[]"</code>
     */
    public static String getExtraBlockFile() {
        String fileContent;

        if (EXTRA_BLOCKS_DATA_FILE.exists() && !(fileContent = FileUtil.readFile(EXTRA_BLOCKS_DATA_FILE.getAbsolutePath())).isEmpty()) {
            return fileContent;
        } else {
            return "[]";
        }
    }

    public static String getPaletteBlockFile() {
        return FileUtil.readFile(EXTRA_BLOCKS_PALETTE_FILE.getAbsolutePath());
    }

    public static String getExtraBlockJson() {
        return "[]";
    }
}
