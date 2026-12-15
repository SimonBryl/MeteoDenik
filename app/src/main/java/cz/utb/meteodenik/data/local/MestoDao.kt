package cz.utb.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {

    @Transaction
    @Query("SELECT * FROM mesta ORDER BY nazev")
    fun sledujMestaSMerenimi(): Flow<List<MestoSMerenimi>>

    @Query("SELECT * FROM mesta ORDER BY nazev")
    suspend fun nactiMesta(): List<MestoEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    @Upsert
    suspend fun ulozZaznam(zaznam: ZaznamEntity)

    @Delete
    suspend fun smazMesto(mesto: MestoEntity)

    @Query("DELETE FROM zaznamy WHERE zmereno_v < :hranice")
    suspend fun smazStarsiNez(hranice: String): Int

    // Metody pro MestaProvider jsou blokující (ne suspend), protože rozhraní ContentProvideru
    // je synchronní (query musí ihned vrátit Cursor bez korutiny) a jeho metody neběží
    // na hlavním vlákně (systém je volá z vláken Binder poolu, klient pak z Dispatchers.IO).
    @Query("""
        SELECT m.id AS id, m.nazev AS nazev, m.zem_sirka AS sirka, m.zem_delka AS delka,
               (SELECT z.teplota_c FROM zaznamy z
                 WHERE z.mesto_id = m.id
                 ORDER BY z.zmereno_v DESC LIMIT 1) AS teplota
        FROM mesta m
        ORDER BY m.nazev
    """)
    fun mestaProProvider(): List<MestoProProvider>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun vlozMestoBlokujici(mesto: MestoEntity): Long

    @Query("DELETE FROM mesta WHERE id = :id")
    fun smazMestoBlokujici(id: Int): Int
}