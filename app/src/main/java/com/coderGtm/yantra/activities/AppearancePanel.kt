package com.coderGtm.yantra.activities

import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.widget.EditText
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coderGtm.yantra.DEFAULT_TERMINAL_FONT_NAME
import com.coderGtm.yantra.activities.helpers.getAllFonts
import com.coderGtm.yantra.activities.helpers.importFontFromFile
import com.coderGtm.yantra.commands.look.*
import com.coderGtm.yantra.getCurrentTheme
import com.coderGtm.yantra.getCustomAppBackgroundFile
import com.coderGtm.yantra.misc.changedSettingsCallback
import com.coderGtm.yantra.toast
import com.coderGtm.yantra.ui.components.containers.SettingsGroup
import com.coderGtm.yantra.ui.components.settingsItem.ButtonSetting
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File

@Composable
internal fun SettingsActivity.AppearancePanel(onPhoto: () -> Unit) {
    val prefs = preferenceObject
    var revision by remember { mutableIntStateOf(0) }
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> revision++ }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val theme = remember(revision) { getCurrentTheme(this, prefs) }
    fun change(key: String, value: String) {
        val error = applyLook(this, prefs, key, value)
        if (error == null) changedSettingsCallback(this) else toast(this, error)
    }
    fun editValue(key: String, title: String, initial: String) {
        val input = EditText(this).apply { setSingleLine(); setText(initial); selectAll() }
        val fields = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            addView(input)
        }
        if (initial.startsWith("#")) {
            val row = android.widget.LinearLayout(this)
            for (hex in listOf("#101418", "#FFFFFF", "#B9F6CA", "#90CAF9", "#E1BEE7", "#FFB74D")) {
                val swatch = android.widget.Button(this).apply {
                    setBackgroundColor(android.graphics.Color.parseColor(hex))
                    contentDescription = hex
                    setOnClickListener { input.setText(hex) }
                }
                row.addView(swatch, android.widget.LinearLayout.LayoutParams(0,
                    (48 * resources.displayMetrics.density).toInt(), 1f))
            }
            fields.addView(row)
        }
        MaterialAlertDialogBuilder(this@AppearancePanel).setTitle(title).setView(fields)
            .setPositiveButton("Aplicar") { _, _ -> change(key, input.text.toString().trim()) }
            .setNegativeButton("Cancelar", null).show()
    }
    val system = prefs.getBoolean("useSystemWallpaper", false)
    val photo = !system && !prefs.getBoolean("defaultWallpaper", true)
    val dim = prefs.getInt("wallpaperDim", 0).coerceIn(0, 100)
    val size = prefs.getInt("fontSize", 16)
    val name = prefs.getString("font", DEFAULT_TERMINAL_FONT_NAME) ?: DEFAULT_TERMINAL_FONT_NAME
    // Reading the revision above also refreshes the preview when a second photo replaces the first.
    val image = remember(photo, photoRevision) {
        if (photo) BitmapFactory.decodeFile(getCustomAppBackgroundFile(this).path,
            BitmapFactory.Options().apply { inSampleSize = 4 })?.asImageBitmap() else null
    }
    val family = remember(name) {
        val face = if (name.endsWith(".ttf")) runCatching { Typeface.createFromFile(File(filesDir, name)) }.getOrNull() else null
        FontFamily(face ?: Typeface.createFromAsset(assets, "fonts/source_code_pro.ttf"))
    }
    var advanced by rememberSaveable { mutableStateOf(false) }
    SettingsGroup(title = "Aparência") {
        Box(Modifier.fillMaxWidth().background(Color(theme.bgColor))) {
            if (image != null) Image(image, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
            if (photo || system) Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = dim / 100f)))
            Column(Modifier.padding(16.dp)) {
                if (system) Text("Papel de parede do Android • prévia de texto", color = Color(theme.resultTextColor))
                Text("$ list", fontFamily = family, fontSize = size.sp, color = Color(theme.inputLineTextColor))
                Text("3 aplicativos", fontFamily = family, fontSize = size.sp, color = Color(theme.resultTextColor))
                Text("Arquivo ausente", fontFamily = family, fontSize = size.sp, color = Color(theme.errorTextColor))
                Text("  settings  ", Modifier.background(Color(theme.suggestionBgColor)), fontFamily = family,
                    color = Color(theme.suggestionTextColor), fontSize = size.sp)
            }
        }
        val mode = if (system) "Android" else if (photo) "Foto" else "Cor sólida"
        ButtonSetting("Fundo · $mode", {
            MaterialAlertDialogBuilder(this@AppearancePanel).setTitle("Fundo")
                .setItems(arrayOf("Cor sólida", "Escolher foto", "Papel de parede do Android")) { _, index ->
                    when (index) { 0 -> change("mode", "solid"); 1 -> onPhoto(); 2 -> change("mode", "system") }
                }.show()
        })
        ButtonSetting("Escurecimento · $dim%", { editValue("dim", "Escurecimento (0–100%)", dim.toString()) })
        val colors = palette(this@AppearancePanel, prefs)
        for (tone in listOf(Tone.BACKGROUND, Tone.TEXT)) {
            ButtonSetting(tone.label + " · " + colors[tone.ordinal], {
                editValue(tone.key, tone.label + " (hex)", colors[tone.ordinal])
            })
        }
        ButtonSetting("Destaque · " + colors[Tone.INPUT.ordinal], {
            editValue("accent", "Cor de destaque (hex)", colors[Tone.INPUT.ordinal])
        })
        ButtonSetting(if (advanced) "Ocultar cores avançadas" else "Cores avançadas", { advanced = !advanced })
        if (advanced) Tone.entries.filter { it != Tone.BACKGROUND && it != Tone.TEXT }.forEach { tone ->
            ButtonSetting(tone.label + " · " + colors[tone.ordinal], {
                editValue(tone.key, tone.label + " (hex)", colors[tone.ordinal])
            })
        }
        ButtonSetting("Fonte · $name", {
            val names = listOf(DEFAULT_TERMINAL_FONT_NAME) + getAllFonts().sorted()
            MaterialAlertDialogBuilder(this@AppearancePanel).setTitle("Fonte do terminal")
                .setItems(names.toTypedArray()) { _, index -> change("font", names[index]) }
                .setPositiveButton("Importar TTF") { _, _ -> importFontFromFile() }.show()
        })
        ButtonSetting("Tamanho · $size sp", { editValue("size", "Tamanho (8–48 sp)", size.toString()) })
    }
}
