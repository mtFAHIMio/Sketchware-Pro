package pro.sketchware.utility;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import a.a.a.DB;
import a.a.a.bB;
import a.a.a.lC;
import a.a.a.oB;
import a.a.a.wq;
import mod.hey.studios.util.Helper;
import mod.jbk.build.BuiltInLibraries;
import pro.sketchware.R;
import pro.sketchware.activities.main.activities.MainActivity;

public class DataResetter {

    // Per-project SharedPrefs, kept when only settings are reset
    private static final String[] PROJECT_SCOPED_PREFS_PREFIXES = {
            "P13_", "P14_", "P17_", "P18_", "D01_", "D02_", "D03_", "D04_", "D05_"
    };

    private static final String PENDING_PROJECT_DATA_PREF = "P15";

    public static void a(Context context, boolean resetOnlySettings) {
        Activity activity = (Activity) context;

        // The reset does heavy disk I/O, so run it off the main thread
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            performReset(context, resetOnlySettings);

            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }

                bB.a(context, Helper.getResString(R.string.program_information_reset_system_complete_initialize), bB.TOAST_NORMAL).show();
                lC.a(context, true);

                Intent intent = new Intent(context, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                activity.startActivity(intent);
                activity.finishAffinity();
            });
        });
        executor.shutdown();
    }

    private static void performReset(Context context, boolean resetOnlySettings) {
        oB oBVar = new oB();
        oBVar.b(wq.r());
        oBVar.b(BuiltInLibraries.EXTRACTED_COMPILE_ASSETS_PATH.getAbsolutePath());

        if (!resetOnlySettings) {
            oBVar.b(wq.q());
            oBVar.b(wq.s());
        }

        clearAllSharedPreferences(context, resetOnlySettings);
    }

    /**
     * Clears every SharedPreferences file of the app instead of a hardcoded
     * list of them. Project data is kept when only the settings are reset.
     */
    private static void clearAllSharedPreferences(Context context, boolean keepProjectData) {
        File sharedPrefsDir = new File(context.getFilesDir().getParentFile(), "shared_prefs");
        File[] prefFiles = sharedPrefsDir.listFiles((dir, name) -> name.endsWith(".xml"));
        if (prefFiles == null) {
            return;
        }

        for (File prefFile : prefFiles) {
            String prefName = prefFile.getName().substring(0, prefFile.getName().length() - 4);
            if (prefName.isEmpty() || (keepProjectData && isProjectData(prefName))) {
                continue;
            }
            new DB(context, prefName).a();
        }
    }

    private static boolean isProjectData(String prefName) {
        if (prefName.equals(PENDING_PROJECT_DATA_PREF)) {
            return true;
        }
        for (String prefix : PROJECT_SCOPED_PREFS_PREFIXES) {
            if (prefName.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}
