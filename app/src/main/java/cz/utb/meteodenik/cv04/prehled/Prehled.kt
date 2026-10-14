package cz.utb.meteodenik.cv04.prehled

data class Mesto (
    val nazev: String,
    val teplota: Double,
    )

sealed interface Stav {
    data object Nacita : Stav
    data object Chyba : Stav
    data object Prazdno : Stav
    data class Hotovo(val pocet: Int) : Stav // nese v sobě číslo (počet měst)
}
fun Double.jakoCelsia(): String = "$this C"
class Prehled(private val mesta: List<Mesto>) {

    private val stav: Stav
        get() = when {
            mesta.isEmpty() -> Stav.Prazdno
            else -> Stav.Hotovo(mesta.size)
        }
    fun textStavu(): String = when (val s = stav) {
        Stav.Nacita -> "Načítám…"
        Stav.Chyba -> "Chyba"
        Stav.Prazdno -> "Nic tu není"
        is Stav.Hotovo -> "Měst: ${s.pocet}"
    }
    fun nejteplejsi(): Mesto? = mesta.maxByOrNull { it.teplota }

    fun vypis() {
        for (mesto in mesta) {
            println("${mesto.nazev}: ${mesto.teplota.jakoCelsia()}")
        }
        println(textStavu())
        nejteplejsi()?.let { nej ->
            println("Nejtepleji: ${nej.nazev} (${nej.teplota.jakoCelsia()})")
        }
    }
}

fun main() {
    val p = Prehled(
        listOf(
            Mesto("Zlín", 21.4),
            Mesto("Brno", 23.0),
            Mesto("Otrokovice", 20.9),
        )
    )
    p.vypis()
}
//77 řádků