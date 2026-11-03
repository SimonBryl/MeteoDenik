package cz.utb.meteodenik.model

data class Mesto(
    val id: Int,
    val nazev: String,
    val teplotaC: Double?      // null = teplotu ještě neznáme, doplní ji API v lekci 11
)

// Názvy měst jsou data, ne texty rozhraní – proto smějí být v kódu.
// V lekci 11 je nahradí odpověď z Open-Meteo API.
val UKAZKOVA_MESTA = listOf(
    Mesto(id = 1, nazev = "Zlín", teplotaC = 21.4),
    Mesto(id = 2, nazev = "Brno", teplotaC = 23.1),
    Mesto(id = 3, nazev = "Ostrava", teplotaC = 19.8)
)