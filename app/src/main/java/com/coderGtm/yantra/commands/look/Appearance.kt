package com.coderGtm.yantra.commands.look

import android.app.Activity
import android.content.SharedPreferences
import android.graphics.Color
import androidx.core.content.edit
import com.coderGtm.yantra.DEFAULT_TERMINAL_FONT_NAME
import com.coderGtm.yantra.getCurrentTheme
import java.util.Locale

internal enum class Tone(val key: String, val label: String) {
    BACKGROUND("background", "Cor do fundo"),
    COMMAND("command", "Comando executado"),
    BAR("bar", "Fundo das sugestões"),
    SUGGESTION("suggestion", "Sugestões"),
    INPUT("input", "Entrada e prompt"),
    TEXT("text", "Texto principal"),
    ERROR("error", "Erro"),
    SUCCESS("success", "Sucesso"),
    WARNING("warning", "Aviso")
}

internal fun palette(activity: Activity, prefs: SharedPreferences): MutableList<String> {
    val theme = getCurrentTheme(activity, prefs)
    return listOf(theme.bgColor, theme.commandColor, theme.suggestionBgColor, theme.suggestionTextColor,
        theme.inputLineTextColor, theme.resultTextColor, theme.errorTextColor, theme.successTextColor,
        theme.warningTextColor).map { String.format(Locale.ROOT, "#%08X", it) }.toMutableList()
}

internal fun applyLook(activity: Activity, prefs: SharedPreferences, key: String, value: String): String? {
    val tone = Tone.entries.find { it.key == key }
    if (tone != null || key == "accent") {
        val hex = value.removePrefix("#")
        if (!hex.matches(Regex("(?i)([a-f0-9]{6}|[a-f0-9]{8})"))) return "Use RRGGBB ou AARRGGBB."
        val color = String.format(Locale.ROOT, "#%08X", Color.parseColor("#$hex"))
        val colors = palette(activity, prefs)
        if (tone != null) colors[tone.ordinal] = color
        else {
            colors[Tone.INPUT.ordinal] = color
            colors[Tone.COMMAND.ordinal] = color
        }
        prefs.edit {
            putString("customThemeClrs", colors.joinToString(","))
            putInt("theme", -1)
            if (tone == Tone.BACKGROUND) {
                putBoolean("useSystemWallpaper", false)
                putBoolean("defaultWallpaper", true)
            }
        }
        return null
    }
    when (key) {
        "mode" -> {
            if (value !in listOf("solid", "system")) return "Use solid ou system. Para uma foto, use look photo."
            prefs.edit {
                putBoolean("useSystemWallpaper", value == "system")
                if (value == "solid") putBoolean("defaultWallpaper", true)
            }
        }
        "dim", "size" -> {
            val range = if (key == "dim") 0..100 else 8..48
            val number = value.toIntOrNull()
            if (number == null || number !in range) return "Escolha um valor entre ${range.first} e ${range.last}."
            prefs.edit { putInt(if (key == "dim") "wallpaperDim" else "fontSize", number) }
        }
        "font" -> {
            val name = if (value == "default") DEFAULT_TERMINAL_FONT_NAME else value
            val installed = activity.filesDir.listFiles().orEmpty().any {
                it.isFile && it.name == name && it.name.endsWith(".ttf")
            }
            if (name != DEFAULT_TERMINAL_FONT_NAME && !installed) return "Fonte indisponível. Importe com look font-import."
            prefs.edit { putString("font", name) }
        }
        else -> return "Opção desconhecida. Consulte look help."
    }
    return null
}
