package cz.utb.meteodenik.ui.mesta

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkManager
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.CsvExport
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.prace.Planovac
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    viewModel: MestaViewModel = hiltViewModel(),
    providerViewModel: ProviderTestViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val workManager = remember(context) { WorkManager.getInstance(context) }
    val stavyUlohy by remember(workManager) {
        workManager.getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE_AKTUALIZACE)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val stavText = stavyUlohy.firstOrNull()?.state?.name
        ?: stringResource(R.string.stav_ulohy_nenaplanovano)
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val vysledekProvideru by providerViewModel.vysledek.collectAsStateWithLifecycle()
    var zobrazitDialog by rememberSaveable { mutableStateOf(false) }
    var novyNazev by rememberSaveable { mutableStateOf("") }

    if (zobrazitDialog) {
        AlertDialog(
            onDismissRequest = { zobrazitDialog = false },
            title = { Text(stringResource(R.string.pridat_mesto_titulek)) },
            text = {
                OutlinedTextField(
                    value = novyNazev,
                    onValueChange = { novyNazev = it },
                    label = { Text(stringResource(R.string.pridat_mesto_napoveda)) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.pridejMestoPodleNazvu(novyNazev)
                        novyNazev = ""
                        zobrazitDialog = false
                    },
                    enabled = novyNazev.isNotBlank()
                ) {
                    Text(stringResource(R.string.akce_pridat))
                }
            },
            dismissButton = {
                TextButton(onClick = { zobrazitDialog = false }) {
                    Text(stringResource(R.string.akce_zrusit))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mesta_titulek)) },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            val uri = withContext(Dispatchers.IO) {
                                CsvExport.vytvorCsv(context, stav.mesta)
                            }
                            val chooser = Intent.createChooser(CsvExport.sdilejIntent(uri), null)
                            context.startActivity(chooser)
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.export_csv_popis)
                        )
                    }
                }
            )
        }
    ) { insety ->
        Column(modifier = Modifier.padding(insety)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { zobrazitDialog = true }) {
                    Text(stringResource(R.string.akce_pridat))
                }
                TextButton(onClick = viewModel::prepniJednotku) {
                    Text(if (stav.jednotka == JednotkaTeploty.CELSIUS) "°C" else "°F")
                }
                TextButton(onClick = { viewModel.obnov(vynutit = true) }) {
                    Text(stringResource(R.string.akce_obnovit))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { Planovac.naplanujDenniAktualizaci(context) }) {
                    Text(stringResource(R.string.akce_naplanovat_aktualizaci))
                }
                Button(onClick = { Planovac.aktualizujHned(context) }) {
                    Text(stringResource(R.string.akce_aktualizovat_hned))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { Planovac.naplanujAktualizaciHistorie(context) }) {
                    Text(stringResource(R.string.akce_naplanovat_historii))
                }
                Text(
                    text = stringResource(R.string.stav_ulohy_format, stavText),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = providerViewModel::nactiVsechnaMesta) {
                    Text(stringResource(R.string.provider_vsechna_mesta))
                }
                Button(onClick = providerViewModel::nactiMesto2) {
                    Text(stringResource(R.string.provider_mesto_2))
                }
                Button(onClick = providerViewModel::nactiNeznamouCestu) {
                    Text(stringResource(R.string.provider_neznama_cesta))
                }
            }
            if (vysledekProvideru.isNotEmpty()) {
                Text(
                    text = vysledekProvideru,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            HistorieSekce()
            SeznamMestObsah(
                stav = stav,
                onZkusitZnovu = { viewModel.obnov(vynutit = true) },
                onMestoKliknuto = onMestoKliknuto
            )
        }
    }
}