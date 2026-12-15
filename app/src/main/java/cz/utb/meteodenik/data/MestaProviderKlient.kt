package cz.utb.meteodenik.data

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class MestoZProvideru(
    val id: Long,
    val nazev: String,
    val teplota: Double?
)

@Singleton
class MestaProviderKlient @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun precti(uri: Uri): List<MestoZProvideru> = withContext(Dispatchers.IO) {
        val vysledek = mutableListOf<MestoZProvideru>()
        context.contentResolver.query(
            uri,
            arrayOf(
                MestaKontrakt.SLOUPEC_ID,
                MestaKontrakt.SLOUPEC_NAZEV,
                MestaKontrakt.SLOUPEC_TEPLOTA
            ),
            null,
            null,
            "${MestaKontrakt.SLOUPEC_NAZEV} ASC"
        )?.use { c ->
            val idxId = c.getColumnIndexOrThrow(MestaKontrakt.SLOUPEC_ID)
            val idxNazev = c.getColumnIndexOrThrow(MestaKontrakt.SLOUPEC_NAZEV)
            val idxTeplota = c.getColumnIndexOrThrow(MestaKontrakt.SLOUPEC_TEPLOTA)
            while (c.moveToNext()) {
                val teplota = if (c.isNull(idxTeplota)) null else c.getDouble(idxTeplota)
                vysledek += MestoZProvideru(
                    id = c.getLong(idxId),
                    nazev = c.getString(idxNazev),
                    teplota = teplota
                )
            }
        }
        vysledek
    }

    fun zjistiMimeTyp(uri: Uri): String? = context.contentResolver.getType(uri)
}