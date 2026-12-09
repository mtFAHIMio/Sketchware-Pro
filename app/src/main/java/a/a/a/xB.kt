package a.a.a

import android.content.Context
import android.content.res.Resources
import java.util.HashMap
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import mod.agus.jcoderz.editor.event.ManageEvent
import pro.sketchware.R

object xB {

    /**
     * Bridge for precompiled Rs.class which invokes `xB.b().a(...)`.
     */
    @JvmStatic
    fun b(): xB = this

    private val specs = HashMap<String, String>()

    @JvmStatic
    fun getString(context: Context, resId: Int): String = getString(context.resources, resId)

    fun a(context: Context, resId: Int): String = getString(context, resId)

    @JvmStatic
    fun getString(resources: Resources, resId: Int): String {
        return try {
            resources.getString(resId)
        } catch (_: Exception) {
            ""
        }
    }

    fun a(resources: Resources, resId: Int): String = getString(resources, resId)

    @JvmStatic
    fun getSpec(context: Context, key: String): String {
        if (specs.isEmpty()) {
            initializeSpecs(context)
        }
        return specs[key] ?: ""
    }

    /**
     * Invoked by Rs.class (important-classes.jar) via invokevirtual to get built-in block specs and "else" label.
     */
    fun a(context: Context, key: String): String = getSpec(context, key)

    /**
     * Invoked by LogicEditorActivity to get the header title for an event activity.
     */
    @JvmStatic
    fun getEventTitle(context: Context, viewId: String, eventName: String): String {
        if (specs.isEmpty()) {
            initializeSpecs(context)
        }
        return when (eventName) {
            "onClick",
            "onCheckedChange",
            "onItemSelected",
            "onItemClicked",
            "onItemLongClicked",
            "onTextChanged",
            "onPageStarted",
            "onPageFinished",
            "onProgressChanged",
            "onStartTrackingTouch",
            "onStopTrackingTouch",
            "onAnimationStart",
            "onAnimationEnd",
            "onAnimationCancel",
            "onBindCustomView",
            "onDateChange",
            "onChildAdded",
            "onChildChanged",
            "onChildRemoved",
            "onCancelled",
            "onUploadProgress",
            "onDownloadProgress",
            "onUploadSuccess",
            "onDownloadSuccess",
            "onDeleteSuccess",
            "onFailure",
            "onPictureTaken",
            "onPictureTakenCancel",
            "onFilesPicked",
            "onFilesPickedCancel",
            "onResponse",
            "onErrorResponse",
            "onSpeechResult",
            "onSpeechError",
            "onConnected",
            "onDataReceived",
            "onDataSent",
            "onConnectionError",
            "onConnectionStopped",
            "onMapReady",
            "onMarkerClicked",
            "onLocationChanged" -> {
                val eventSpec = specs[eventName] ?: ""
                "${getString(context, R.string.root_spec_common_when)} $viewId $eventSpec"
            }

            else -> {
                specs[eventName] ?: ManageEvent.i(viewId, eventName)
            }
        }
    }

    fun a(context: Context, viewId: String, eventName: String): String =
        getEventTitle(context, viewId, eventName)

    private val blockSpecsType = object : TypeToken<List<HashMap<String, Any>>>() {}.type

    private fun loadSpecsFromJson(context: Context): Boolean {
        return try {
            val json = context.assets.open("blocks/blocks.json").bufferedReader().use { it.readText() }
            val blocks: List<HashMap<String, Any>>? = Gson().fromJson(json, blockSpecsType)
            if (blocks == null || blocks.isEmpty()) {
                return false
            }
            for (block in blocks) {
                val name = block["name"]?.toString()
                if (!name.isNullOrEmpty()) {
                    specs[name] = block["spec"]?.toString() ?: ""
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun initializeSpecs(context: Context) {
        specs.clear()
        loadSpecsFromJson(context)
    }
}
