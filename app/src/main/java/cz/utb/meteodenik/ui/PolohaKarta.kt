package cz.utb.meteodenik.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import cz.utb.meteodenik.R

private const val OPRAVNENI_POLOHA = Manifest.permission.ACCESS_COARSE_LOCATION

enum class StavOpravneni { NEZNAMY, ODMITNUTO, ODMITNUTO_NATRVALO, UDELENO }

@Composable
fun PolohaKarta(
    modifier: Modifier = Modifier,
    onPolohaPovolena: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    var stav by remember {
        mutableStateOf(
            if (ContextCompat.checkSelfPermission(context, OPRAVNENI_POLOHA)
                == PackageManager.PERMISSION_GRANTED
            ) StavOpravneni.UDELENO else StavOpravneni.NEZNAMY
        )
    }
    var zobrazitVysvetleni by remember { mutableStateOf(false) }

    // Stav pro uložení načtené polohy a příznak, že proběhl pokus o načtení
    var poloha by remember { mutableStateOf<Location?>(null) }
    var pokusProveden by remember { mutableStateOf(false) }

    // Pomocná funkce pro bezpečné přečtení polohy
    fun nactiPosledniPolohu() {
        if (ContextCompat.checkSelfPermission(context, OPRAVNENI_POLOHA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            try {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                poloha = locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            } catch (e: SecurityException) {
                poloha = null
            } finally {
                pokusProveden = true
            }
        }
    }

    // Načtení polohy při startu, pokud už je oprávnění uděleno
    LaunchedEffect(stav) {
        if (stav == StavOpravneni.UDELENO) {
            nactiPosledniPolohu()
            onPolohaPovolena()
        }
    }

    val spoustec = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { povoleno ->
        stav = when {
            povoleno -> {
                nactiPosledniPolohu()
                StavOpravneni.UDELENO
            }
            activity != null && ActivityCompat
                .shouldShowRequestPermissionRationale(activity, OPRAVNENI_POLOHA)
                -> StavOpravneni.ODMITNUTO
            else -> StavOpravneni.ODMITNUTO_NATRVALO
        }
        if (povoleno) onPolohaPovolena()
    }

    // Návrat z Nastavení: uživatel tam mohl oprávnění mezitím povolit
    val aktualniOnPolohaPovolena by rememberUpdatedState(onPolohaPovolena)
    val lifecycle = (activity as? LifecycleOwner)?.lifecycle
    DisposableEffect(lifecycle) {
        val pozorovatel = LifecycleEventObserver { _, udalost ->
            if (udalost == Lifecycle.Event.ON_RESUME &&
                stav != StavOpravneni.UDELENO &&
                ContextCompat.checkSelfPermission(context, OPRAVNENI_POLOHA)
                == PackageManager.PERMISSION_GRANTED
            ) {
                stav = StavOpravneni.UDELENO
                nactiPosledniPolohu()
                aktualniOnPolohaPovolena()
            }
        }
        lifecycle?.addObserver(pozorovatel)
        onDispose { lifecycle?.removeObserver(pozorovatel) }
    }

    // Obaleno do Card s paddingem a elevací
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            when (stav) {
                StavOpravneni.UDELENO -> {
                    val p = poloha
                    if (p != null) {
                        Text(
                            text = stringResource(
                                R.string.poloha_souradnice,
                                p.latitude,
                                p.longitude
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else if (pokusProveden) {
                        Text(
                            text = stringResource(R.string.poloha_nedostupna),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.poloha_povolena),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                StavOpravneni.ODMITNUTO_NATRVALO -> {
                    Text(
                        text = stringResource(R.string.poloha_bez_opravneni),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    }) {
                        Text(stringResource(R.string.otevrit_nastaveni))
                    }
                }

                else -> if (zobrazitVysvetleni) {
                    Text(
                        text = stringResource(R.string.poloha_vysvetleni),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        zobrazitVysvetleni = false
                        spoustec.launch(OPRAVNENI_POLOHA)
                    }) {
                        Text(stringResource(R.string.poloha_pokracovat))
                    }
                } else {
                    Button(onClick = {
                        val potrebaVysvetlit = activity != null && ActivityCompat
                            .shouldShowRequestPermissionRationale(activity, OPRAVNENI_POLOHA)
                        if (potrebaVysvetlit) {
                            zobrazitVysvetleni = true
                        } else {
                            spoustec.launch(OPRAVNENI_POLOHA)
                        }
                    }) {
                        Text(stringResource(R.string.poloha_zjistit))
                    }
                }
            }
        }
    }
}