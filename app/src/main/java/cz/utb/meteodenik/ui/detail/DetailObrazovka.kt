package cz.utb.meteodenik.ui.detail

import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.VyberObrazkuProMesto
import cz.utb.meteodenik.ui.mesta.textProUzivatele
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val FORMAT_CASU: DateTimeFormatter = DateTimeFormatter.ofPattern("d. M. yyyy HH:mm")

@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
    obrazekViewModel: ObrazekMestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val mestoId = stav.mesto?.id
    val ulozenaAdresa by remember(mestoId) {
        if (mestoId != null) obrazekViewModel.adresa(mestoId)
        else kotlinx.coroutines.flow.flowOf(null)
    }.collectAsStateWithLifecycle(initialValue = null)

    DetailObsah(
        mesto = stav.mesto,
        pocasi = stav.pocasi,
        ulozenaAdresa = ulozenaAdresa,
        onObrazekVybran = { uri ->
            if (mestoId != null) obrazekViewModel.uloz(mestoId, uri.toString())
        },
        onZpet = onZpet
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailObsah(
    mesto: Mesto?,
    pocasi: MeteoZaznam?,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier,
    ulozenaAdresa: String? = null,
    onObrazekVybran: (Uri) -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(text = mesto?.nazev ?: stringResource(R.string.detail_titulek))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (mesto == null) {
                Text(
                    text = stringResource(R.string.mesto_nezname),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.headlineMedium
                )
                if (pocasi != null) {
                    val stavText = stringResource(pocasi.stav.textProUzivatele())
                    Text(
                        text = stringResource(R.string.mesto_teplota_stav, pocasi.teplotaC, stavText),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.detail_vlhkost, pocasi.vlhkostProcent),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(R.string.detail_vitr, pocasi.rychlostVetruKmH),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(R.string.detail_cas, pocasi.cas.format(FORMAT_CASU)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = stringResource(R.string.teplota_chybi),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                VyberObrazkuProMesto(
                    ulozenaAdresa = ulozenaAdresa,
                    onVybrano = onObrazekVybran
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(onClick = onZpet) {
                Text(text = stringResource(R.string.detail_zpet))
            }
        }
    }
}

@Preview(name = "Detail — s počasím", showBackground = true)
@Preview(name = "Detail — tmavý režim", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(
            mesto = Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
            pocasi = MeteoZaznam(
                cas = LocalDateTime.of(2026, 11, 24, 14, 15),
                teplotaC = 12.5,
                vlhkostProcent = 68,
                rychlostVetruKmH = 14.2,
                stav = StavPocasi.POLOJASNO
            ),
            onZpet = {}
        )
    }
}