package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim

@Composable
fun Teplota(
    stupneC: Double,
    jednotka: JednotkaTeploty,
    modifier: Modifier = Modifier
) {
    val hodnota = when (jednotka) {
        JednotkaTeploty.CELSIUS -> stupneC
        JednotkaTeploty.FAHRENHEIT -> stupneC * 9.0 / 5.0 + 32.0
    }
    val symbol = if (jednotka == JednotkaTeploty.CELSIUS) "°C" else "°F"
    Text(
        text = stringResource(R.string.teplota_s_jednotkou, hodnota, symbol),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
fun MestoKarta(
    radek: MestoSPocasim,
    jednotka: JednotkaTeploty,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = radek.mesto.nazev,
                style = MaterialTheme.typography.titleMedium
            )
            if (radek.pocasi != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Teplota(stupneC = radek.pocasi.teplotaC, jednotka = jednotka)
                    Text(
                        text = "· ${stringResource(radek.pocasi.stav.textProUzivatele())}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.teplota_chybi),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}