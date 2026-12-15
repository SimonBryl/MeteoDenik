package cz.utb.meteodenik.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import cz.utb.meteodenik.model.MestoSPocasim
import java.io.File

object CsvExport {

    fun vytvorCsv(context: Context, mesta: List<MestoSPocasim>): Uri {
        val slozka = File(context.filesDir, "export").apply { mkdirs()
            listFiles()?.forEach { it.delete() } }
        val soubor = File(slozka, "meteodenik.csv")


        soubor.bufferedWriter(Charsets.UTF_8).use { out ->
            out.write("\uFEFF")
            out.write("id;mesto;teplota\n")
            mesta.forEach { (mesto, pocasi) ->
                val teplota = pocasi?.teplotaC?.toString() ?: ""
                out.write("${mesto.id};\"${mesto.nazev.replace("\"", "\"\"")}\";$teplota\n")
            }
        }

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            soubor
        )
    }

    fun sdilejIntent(uri: Uri): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Export MeteoDeníku")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
}