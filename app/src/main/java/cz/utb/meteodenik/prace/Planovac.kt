package cz.utb.meteodenik.prace

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object Planovac {

    const val JMENO_DENNI_AKTUALIZACE = "denni-aktualizace"

    fun naplanujDenniAktualizaci(context: Context) {
        val podminky = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val pozadavek = PeriodicWorkRequestBuilder<AktualizaceWorker>(
            repeatInterval = 15, repeatIntervalTimeUnit = TimeUnit.MINUTES
        )
            .setConstraints(podminky)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("meteo")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_DENNI_AKTUALIZACE,
            ExistingPeriodicWorkPolicy.UPDATE,
            pozadavek
        )
    }

    fun aktualizujHned(context: Context) {
        val pozadavek = OneTimeWorkRequestBuilder<AktualizaceWorker>()
            .setInputData(workDataOf(AktualizaceWorker.KLIC_VYNUTIT to true))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .addTag("meteo")
            .build()
        WorkManager.getInstance(context).enqueue(pozadavek)
    }
    const val JMENO_HISTORIE_AKTUALIZACE = "historie-aktualizace"

    fun naplanujAktualizaciHistorie(context: Context, nazevMesta: String = "Zlín") {
        val podminky = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val pozadavek = PeriodicWorkRequestBuilder<HistorieWorker>(
            repeatInterval = 15, repeatIntervalTimeUnit = TimeUnit.MINUTES
        )
            .setInputData(workDataOf(HistorieWorker.KLIC_MESTO to nazevMesta))
            .setConstraints(podminky)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("meteo")
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_HISTORIE_AKTUALIZACE,
            ExistingPeriodicWorkPolicy.UPDATE,
            pozadavek
        )
    }
}