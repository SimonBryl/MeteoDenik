package cz.utb.meteodenik.ui.mesta

import android.content.ContentUris
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaKontrakt
import cz.utb.meteodenik.data.MestaProviderKlient
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ProviderTestViewModel @Inject constructor(
    private val klient: MestaProviderKlient
) : ViewModel() {

    private val _vysledek = MutableStateFlow("")
    val vysledek: StateFlow<String> = _vysledek.asStateFlow()

    fun nactiVsechnaMesta() {
        val uriJeden = ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, 3L)
        Log.d(
            "Provider",
            "MIME typy: seznam=${klient.zjistiMimeTyp(MestaKontrakt.URI_MESTA)}, jeden=${klient.zjistiMimeTyp(uriJeden)}"
        )
        dotazNaUri(MestaKontrakt.URI_MESTA)
    }

    fun nactiMesto2() {
        val uri = ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, 2L)
        dotazNaUri(uri)
    }

    fun nactiNeznamouCestu() {
        dotazNaUri("content://${MestaKontrakt.AUTHORITY}/pocasi".toUri())
    }

    private fun dotazNaUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val seznam = klient.precti(uri)
                _vysledek.value = if (seznam.isEmpty()) {
                    "Prázdný výsledek pro $uri"
                } else {
                    seznam.joinToString("\n") { m ->
                        val teplotaText = if (m.teplota != null) {
                            String.format(Locale.getDefault(), "%.1f °C", m.teplota)
                        } else {
                            "bez měření"
                        }
                        "${m.id}: ${m.nazev} ($teplotaText)"
                    }
                }
            } catch (e: Exception) {
                _vysledek.value = e.message ?: "Chyba dotazu na provider"
            }
        }
    }
}