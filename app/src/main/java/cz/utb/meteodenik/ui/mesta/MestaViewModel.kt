package cz.utb.meteodenik.ui.mesta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import cz.utb.meteodenik.data.VysledekSite
import kotlin.collections.copy

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,
    private val nastaveni: Nastaveni
) : ViewModel() {

    private data class StavAkce(
        val nacitaSe: Boolean = false,
        val chyba: DuvodSelhani? = null
    )

    private val stavAkce = MutableStateFlow(StavAkce())

    val uiState: StateFlow<MestaUiState> = combine(
        repository.sledujMesta(),
        nastaveni.jednotka,
        stavAkce
    ) { mesta, jednotka, akce ->
        MestaUiState(
            mesta = mesta,
            jednotka = jednotka,
            nacitaSe = akce.nacitaSe,
            chyba = akce.chyba
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MestaUiState(nacitaSe = true)
    )

    init {
        obnov()
    }

    fun obnov(vynutit: Boolean = false) {
        viewModelScope.launch {
            stavAkce.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                val chyba = repository.obnovPocasi(vynutit)
                stavAkce.update { it.copy(chyba = chyba) }
            } finally {
                stavAkce.update { it.copy(nacitaSe = false) }
            }
        }
    }

    fun prepniJednotku() {
        viewModelScope.launch {
            val nova = if (uiState.value.jednotka == JednotkaTeploty.CELSIUS) {
                JednotkaTeploty.FAHRENHEIT
            } else {
                JednotkaTeploty.CELSIUS
            }
            nastaveni.nastavJednotku(nova)
        }
    }
    fun pridejMestoPodleNazvu(nazev: String) {
        val ocisteny = nazev.trim().take(80)
        if (ocisteny.length < 2) return
        viewModelScope.launch {
            stavAkce.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                when (val vysledek = repository.najdiMesta(ocisteny)) {
                    is VysledekSite.Uspech -> {
                        val prvni = vysledek.data.firstOrNull()
                        if (prvni != null) {
                            repository.pridejMesto(prvni)
                        }
                    }
                    is VysledekSite.Selhani -> {
                        stavAkce.update { it.copy(chyba = vysledek.duvod) }
                    }
                }
            } finally {
                stavAkce.update { it.copy(nacitaSe = false) }
            }
        }
    }
}
