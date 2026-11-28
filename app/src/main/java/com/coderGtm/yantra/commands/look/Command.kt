package com.coderGtm.yantra.commands.look

import android.content.Intent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.coderGtm.yantra.activities.MainActivity
import com.coderGtm.yantra.activities.SettingsActivity
import com.coderGtm.yantra.blueprints.BaseCommand
import com.coderGtm.yantra.models.CommandMetadata
import com.coderGtm.yantra.terminal.Terminal

class Command(terminal: Terminal) : BaseCommand(terminal) {
    private val usage = """
        look                       Abrir Aparência
        look background|text|accent HEX
        look command|input|bar|suggestion|error|success|warning HEX
        look mode solid|system
        look photo                 Escolher imagem
        look dim 0..100            Escurecer imagem
        look size 8..48            Tamanho em sp
        look fonts                 Listar fontes locais
        look font-import           Importar arquivo TTF
        look font default|Nome.ttf
    """.trimIndent()
    override val metadata = CommandMetadata("look", "Aparência", usage)

    override fun execute(command: String) {
        val args = command.trim().split(Regex("\\s+"), limit = 3)
        val activity = terminal.activity as MainActivity
        val key = args.getOrNull(1).orEmpty()
        if (args.size < 3) {
            when (key) {
                "", "font-import" -> activity.yantraSettingsLauncher.launch(
                    Intent(activity, SettingsActivity::class.java).putExtra("look", key)
                )
                "photo" -> activity.pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                "fonts" -> output((listOf("default") + activity.filesDir.listFiles().orEmpty()
                    .filter { it.isFile && it.name.endsWith(".ttf") }.map { it.name }.sorted()).joinToString("\n"))
                else -> output(usage)
            }
            return
        }
        val error = applyLook(activity, terminal.preferenceObject, key, args[2])
        if (error != null) output(error, terminal.theme.errorTextColor) else activity.recreate()
    }
}
