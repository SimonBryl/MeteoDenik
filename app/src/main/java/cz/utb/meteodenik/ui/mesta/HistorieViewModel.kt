package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorieUiState())
    val uiState: StateFlow<HistorieUiState> = _uiState.asStateFlow()

    fun nactiHistorii(nazevMesta: String = "Zlín") {
        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                Log.d("Vlakna", "HistorieViewModel před: ${Thread.currentThread().name}")
                val hodnoty = zdroj.tydenniHistorie(nazevMesta)
                _uiState.update { it.copy(nacitaSe = false, hodnoty = hodnoty, chyba = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(nacitaSe = false, chyba = e.message ?: "Neznámá chyba")
                }
            }
        }
    }
}