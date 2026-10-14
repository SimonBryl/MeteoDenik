# Protokol o dekompilaci (Lekce 04)

## Tabulka konstrukcí

| Co jsem napsal v Kotlinu | Jak se jmenuje generovaný člen v Javě (přesný podpis) | Kolik řádků bych psal v Javě ručně |
|---|---|------------------------------------|
| `data class Zapis(...)` | `public final class Zapis` (+ gettery, `component1()`, `component2()`, `component3()`, `copy()`, `toString()`, `hashCode()`, `equals()`, 2 konstruktory) | cca 80–100 řádků tady přesně 105   |
| `object Prevody` | `public final class Prevody` s `public static final Prevody INSTANCE;` a privátní konstruktor | cca 15–20 řádků (12 přesně)        |
| `fun Double.zaokrouhlenoNaDesetiny()` | `public static final double zaokrouhlenoNaDesetiny(double $this$zaokrouhlenoNaDesetiny)`  | cca 3 řádky                        |
| `fun prumer(zapisy: List<Zapis>, vyber: (Zapis) -> Double)` | `public static final double prumer(@NotNull List zapisy, @NotNull Function1 vyber)` | cca 15 řádků                       |
| `suspend fun nactiPoZdrzeni(...)` | `public static final Object nactiPoZdrzeni(@NotNull List zapisy, @NotNull Continuation $completion)` | cca 46 řádků                       |

---

`## Odpovědi na otázky`

### 1. Kolik metod má dekompilovaná třída Zapis a které z nich nemají ve zdrojovém kódu Kotlinu ani náznak?
Třída Zapis má v dekompilované Javě celkem 11 metod (nepočítáme-li konstruktory). Kromě běžných getterů pro každou proměnnou a metod toString(), equals() a hashCode() tam vznikly metody component1(), component2(), component3() a metoda copy(). V původním zdrojovém kódu Kotlinu po těchto metodách není ani stopa – kompilátor je vyrobil sám na pozadí jen proto, že jsme třídu označili jako data class, aby fungovalo její kopírování a rozbalování vlastností do samostatných proměnných.

### 2. Proč má Zapis v dekompilované podobě konstruktor navíc — ten s parametry int a DefaultConstructorMarker? S čím to souvisí v kotlinovém zdrojáku?
Tento druhý, pomocný konstruktor vyrobil kompilátor kvůli tomu, že u parametru poznamka máme nastavenou výchozí hodnotu (val poznamka: String = ""). Běžná Java neumí nepovinné parametry, takže kompilátor přidal číslo int, které funguje jako přepínač a říká: „uživatel tento parametr nezadal, doplň tam prázdný text“. Poslední parametr DefaultConstructorMarker slouží pouze jako prázdná značka, aby si Java tento skrytý pomocný konstruktor nespletla s žádným jiným.

### 3. Jaký je první parametr metody zaokrouhlenoNaDesetiny a co z toho plyne pro to, jestli je funkce polymorfní?
Prvním parametrem metody v Javě je samotné číslo double, které v kódu rozšiřujeme (je pojmenované $this$zaokrouhlenoNaDesetiny). Z toho plyne, že funkce není polymorfní, protože v Javě vznikla jako obyčejná statická metoda (public static final). Nevolá se tedy dynamicky podle skutečného typu objektu za běhu programu, ale kompilátor ji napevno propojí už při překladu kódu.

### 4. Jaký typ má druhý parametr funkce prumer a co to prozrazuje o tom, jak JVM reprezentuje funkci jako hodnotu?
Druhý parametr má v dekompilovaném kódu typ Function1, což je rozhraní s metodou invoke(). To prozrazuje, že prostředí JVM neumí s funkcemi pracovat jako se samostatnými proměnnými, a proto Kotlin každou předanou funkci (lambdu) musí zabalit do běžného Java objektu. Právě tento objekt v sobě funkci nese a následně ji spustí zavoláním metody invoke().

### 5. Co se stalo s návratovým typem funkce nactiPoZdrzeni a proč se v ní objevil switch?
Návratový typ se změnil na obecný Object (místo původního seznamu List<Zapis>), protože pozastavená funkce může vrátit buď hotový výsledek, nebo speciální signál, že se její běh dočasně uspal. Příkaz switch uvnitř funguje jako paměťový automat: při uspání si funkce poznačí číslo kroku, a jakmile ji systém po uplynutí času probudí, switch skočí přesně na místo, kde byla předtím přerušena.