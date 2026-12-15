# Bezpečnostní audit projektu MeteoDeník

## Kontrolní seznam (13 bodů)

| # | Zranitelnost | Nález | Závažnost | Oprava | Stav |
|---|---|---|---|---|---|
| 1 | Tajemství v kódu | V produkčním kódu ani v `inputData` workerů (`Planovac.kt`) nejsou žádné klíče ani hesla. V cvičení 13.2 přidán smyšlený klíč přes `local.properties` a `BuildConfig.METEO_API_KLIC`. | N/A | Klíč držen mimo zdrojový kód v `local.properties`; v produkci přesunout na vlastní backend. | opraveno |
| 2 | Tajemství v historii Gitu | Kontrola `git log -p --all` a `git log -- local.properties` nepotvrdila žádný únik tajemství; `local.properties` je v `.gitignore` od prvního commitu. | N/A | Není třeba (historie je čistá). | opraveno |
| 3 | Exportovaná komponenta bez ochrany | V `Merged Manifest` (release) má `android:exported="true"` pouze `.MainActivity` (LAUNCHER), `SystemJobService` (chráněno `BIND_JOB_SERVICE`) a diagnostické receivery (chráněno `DUMP`). `MestaProvider` i `FileProvider` mají `exported="false"`. | N/A | Ověřeno přes `Merged Manifest` i `adb shell content query` (`SecurityException`). | opraveno |
| 4 | Intent redirection | Fulltextem nenalezeno žádné `getParcelableExtra` ani spouštění cizího `Intent`u přijatého zvenčí. | N/A | Netýká se — aplikace nepřijímá vnořené intenty. | opraveno |
| 5 | WebView se zapnutým JavaScriptem | V projektu není použita komponenta `WebView` ani `setJavaScriptEnabled`. | N/A | Netýká se. | opraveno |
| 6 | `addJavascriptInterface` | V projektu není použito `addJavascriptInterface`. | N/A | Netýká se. | opraveno |
| 7 | SQL injekce | Všechny dotazy v `MestoDao.kt` používají parametrizované Room dotazy (`:id`, `:hranice`). `MestaProvider.query()` používá `ContentUris.parseId(uri)` a `MatrixCursor` bez skládání SQL řetězců. | N/A | Ověřeno v `MestoDao.kt` a `MestaProvider.kt`. | opraveno |
| 8 | Logování osobních údajů a ladicích zpráv | V souborech `AktualizaceWorker.kt`, `HistorieWorker.kt`, `MestaProvider.kt` a `HistorieViewModel.kt` zůstala volání `Log.d` / `Log.i`, která by se v release buildu vypisovala do systémového logu. | nízká | Přidáno pravidlo `-assumenosideeffects` do `src/main/keepRules/meteodenik.keep` pro odstranění `Log.d`/`Log.v`/`Log.i` v release buildu přes R8. | opraveno |
| 9 | `debuggable="true"` v release buildu | V `Merged Manifest` release varianty není atribut `android:debuggable` přítomen (AGP jej nastavuje pouze pro debug). | N/A | Ověřeno přes `Analyze APK` na `app-release.apk`. | opraveno |
| 10 | Nevalidovaný vstup z UI a ze sítě | V `MestaViewModel.kt` (ř. 54) chybí omezení maximální délky názvu města před odesláním na API; odpověď DTO ze sítě nekontroluje fyzikální rozsah teploty. | střední | Doplněna validace délky vstupu (`take(80)`) v `MestaViewModel.pridejMestoPodleNazvu()` a kontrola rozsahu teploty (`-100.0..70.0`) při mapování DTO. | opraveno |
| 11 | Task hijacking (StrandHogg) | V `AndroidManifest.xml` není nastaveno žádné vlastní `taskAffinity` ani `allowTaskReparenting`. Projekt má `minSdk = 26`, zatímco systémová ochrana proti StrandHogg 2.0 je až od Androidu 11 (API 30). | nízká | Vědomé přijaté riziko na zařízeních s API 26–29 kvůli zachování zpětné kompatibility kurzu. | přijaté riziko |
| 12 | Nezabezpečený deep link | V `AndroidManifest.xml` nejsou definovány žádné intent-filtry pro `ACTION_VIEW` se schématem `http`/`https`. | N/A | Netýká se — aplikace nepoužívá deep linky. | opraveno |
| 13 | Zastaralé závislosti | Verze knihoven v `gradle/libs.versions.toml` odpovídají ověřené sadě kurzu (Kotlin 2.4.10, Compose BOM 2026.08.00, Room, Hilt, WorkManager 2.11.2). | nízká | Pravidelná kontrola aktualizací přes `libs.versions.toml` a `./gradlew lintDebug`. | opraveno |

## Doplňující nálezy (Z1 a Z2)

| # | Oblast | Nález | Závažnost | Oprava | Stav |
|---|---|---|---|---|---|
| Z1 | Zálohy a přenos dat (Auto Backup) | V `AndroidManifest.xml` je `android:allowBackup="false"`, ale pro Android 12+ (API 31+) chybí explicitní `android:dataExtractionRules` vylučující databázi Room a DataStore z přenosu mezi zařízeními. | střední | Vytvořen `res/xml/data_extraction_rules.xml` zakazující cloudovou zálohu i přenos zařízení (`device-transfer`) a napojen v `AndroidManifest.xml`. | opraveno |
| Z2 | Sdílené a exportované soubory | `res/xml/file_paths.xml` omezuje `FileProvider` správně pouze na podsložku `export/`, ale `CsvExport.vytvorCsv()` ponechával v `files/export/` starší soubory z předchozích exportů. | nízká | Doplněno promazání starých souborů ve složce `export/` před zápisem nového `meteodenik.csv`. | opraveno |

## Co bych doplnil v produkci

1. **Vlastní backend jako proxy pro API klíče:** Místo ukládání jakéhokoli API klíče v aplikaci (i přes `BuildConfig`) by mobilní klient komunikoval výhradně s vlastním backend serverem, který drží tajné klíče k externím službám v bezpečném úložišti a aplikuje rate-limiting na uživatele.
2. **Přihlašování přes Credential Manager a krátkodobé tokeny:** Pro uživatelské účty a synchronizaci deníku napříč zařízeními bych nasadil přihlašování přes Jetpack `Credential Manager` (Passkeys / Sign in with Google) s krátkodobými přístupovými tokeny ověřovanými na serveru.
3. **Play Integrity API:** Při publikaci na Google Play bych doplnil kontrolu integrity aplikace a zařízení přes Play Integrity API, přičemž podepsaný verdikt by se ověřoval výhradně na backendu před vydáním citlivých dat.
## Proč to stále není bezpečné (Cvičení 13.2)

Přesunutím API klíče do souboru `local.properties`, který je zapsaný v `.gitignore`, jsme vyřešili pouze únik tajemství do verzovacího systému Git — klíč se nedostane do repozitáře ani do historie commitů. Nevyřešili jsme tím ale jeho přítomnost v samotné aplikaci, protože Gradle při sestavení hodnotu z `buildConfigField` zapíše jako běžný textový řetězec do vygenerované třídy `BuildConfig` a následně do souboru `classes.dex`. Obfuskace nástrojem R8 proti tomuto nepomůže, protože R8 přejmenovává pouze názvy tříd, metod a proměnných, zatímco textové literály v tabulce řetězců (string poolu) zůstávají v plně čitelné podobě. Kdokoli, kdo si stáhne výsledný balíček APK a rozbalí ho jako běžný ZIP archiv, může klíč během několika sekund vyhledat obyčejným textovým vyhledáváním. Jediným skutečně bezpečným řešením je nedržet žádná tajemství na straně mobilního klienta, přesunout volání externího API s klíčem na vlastní backend server a aplikaci vydávat pouze krátkodobé uživatelské tokeny po přihlášení.