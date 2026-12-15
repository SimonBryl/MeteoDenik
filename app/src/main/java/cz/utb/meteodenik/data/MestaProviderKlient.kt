package cz.utb.meteodenik.data

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MestaProviderKlient @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun precti(uri: Uri): List<String> = withContext(Dispatchers.IO) {
        val vysledek = mutableListOf<String>()
        context.contentResolver.query(
            uri,
            arrayOf(MestaKontrakt.SLOUPEC_ID, MestaKontrakt.SLOUPEC_NAZEV),
            null, null,
            "${MestaKontrakt.SLOUPEC_NAZEV} ASC"
        )?.use { c ->
            while (c.moveToNext()) vysledek += "${c.getLong(0)}: ${c.getString(1)}"
        }
        vysledek
    }
}