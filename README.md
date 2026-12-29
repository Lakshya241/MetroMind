# MetroMind

**Bengaluru journey planner** · JavaFX desktop · Offline browser · Java console

[Run the planner](#desktop-and-mobile-planner)  /  [Console demo](#console-demo)  /  [Architecture](#architecture)  /  [Verification](#verify)

## Open MetroMind without installing Java

- **Already cloned this version?** Double-click [MetroMind.html](MetroMind.html) in the project folder. Open it locally in a browser with JavaScript enabled.
- **Windows x64** · [Download the portable app](https://github.com/Lakshya241/MetroMind/releases/latest/download/MetroMind-Windows-x64.zip), extract the entire ZIP and double-click **MetroMind.exe**. Keep the app and runtime folders beside it. The executable is unsigned.
- **Other systems** · [Download MetroMind.html](https://github.com/Lakshya241/MetroMind/releases/latest/download/MetroMind.html) and open the saved file. Both versions work offline and use the same Java-generated route data.

For checksums see the [release page](https://github.com/Lakshya241/MetroMind/releases/latest). Developers can run `powershell -File .\package-windows.ps1` on Windows x64 with JDK 17 to regenerate the ZIP and HTML under `bin`. Copy the generated HTML to the project root when releasing a new planner.

## Would you take two extra stops to save three minutes?

**Banashankari → Indiranagar · 10:00**  
The green-to-purple route through Majestic takes two extra stops but skips two transfers. Watch the map switch from the cheapest card fare to the fastest journey.

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/desktop.png">
  <img src="docs/journey.gif" alt="MetroMind switches from the eight-stop route to the faster ten-stop journey through Majestic and follows the train to Indiranagar." width="100%">
</picture>

| Route | Changes | Distance | Time | Card fare |
| --- | ---: | ---: | ---: | ---: |
| 8 stops via RV Road, Jayadeva and MG Road | 3 | 15.3 km | 34.5 min | **₹36** |
| 10 stops via Majestic | **1** | 17.2 km | **31.5 min** | ₹45 |

[Static desktop view](docs/desktop.png) · [Dark mode](docs/mobile.png) · [Transfer preview](docs/transfer.png)

> Educational simulation. The 63 stations and five corridors form a hand-built model. Connections, times, fares and concessions are illustrative. Check with the operator before travelling.

## Desktop and mobile planner

| Find a station | Follow each line | Check the fare |
| :---: | :---: | :---: |
| ![Filter stations by line](docs/stations.png) | ![Journey stops with transfer stations](docs/stops.png) | ![Balance and projected debit](docs/travel-card.png) |

On **Windows x64 with JDK 17**, double-click **[desktop.bat](desktop.bat)**. The first launch downloads five OpenJFX 17.0.14 modules from Maven Central and verifies their SHA-256 hashes. Later runs use the cache in `bin/fx`. No system-wide JavaFX installation is required.

**Phone, tablet or another desktop OS** · The Windows launcher also creates a standalone `bin/MetroMind.html`. Copy it to a device and open it in a browser that supports local JavaScript. Some file preview apps block scripts. To build only this file on any JDK 17 machine, run the following from the project directory.

```sh
javac --release 17 -encoding UTF-8 -d bin *.java desktop/PlannerBundle.java
java -cp bin PlannerBundle
```

1. Click either station name to search, or select a dot on the map. Drag to pan, scroll to zoom and use **Fit** to recenter.
2. Set the departure hour. Each card groups priorities that return the same itinerary. Select a card to highlight the route, then **View stops** for the line-by-line itinerary.
3. Press play for a free preview. Pause at a transfer or restart the animation. Playback is accelerated, independent of the estimated travel time.
4. Choose **Review ride**, add demo credit and confirm the fare. Credit stays in the current window only. [See the travel card](docs/travel-card.png).

**Keyboard demo** — Search for `PL06` and press Enter to open Majestic in the [station directory](docs/stations.png). Return to the filtered results or set an endpoint. With a route focused, press **1** or **2** to compare the first two options. Use **←** and **→** on Play to move one stop at a time, **R** within the playback controls to restart, and **Esc** to dismiss dialogs. [See the stop list](docs/stops.png) or [preview a transfer](docs/transfer.png).

The schematic uses manually arranged coordinates and connections from the shared Java graph. Search and the stop list include all stations even when the map hides labels to avoid overlap.

Run `desktop.bat --check` on a graphical Windows session to exercise routing, search, playback and payment controls. It writes a JavaFX scene snapshot under `bin/`. See [design and screen review](docs/design.md), [mobile preview](docs/mobile.png) and [Stitch prompts](docs/stitch-prompts.md).

## Console demo

Install a **JDK 11 or newer**. From the repository root run `run.bat` on Windows, or use these commands in a shell with wildcard expansion.

```sh
javac --release 11 -encoding UTF-8 -d bin *.java tests/*.java
java -cp bin Main
```

1. Choose **9 → 2** and add ₹100 of demo credit.
2. Choose **9 → 1**. Enter **Banashankari**, **Indiranagar**, then **10** as the departure hour.
3. Compare **8 stops with 3 changes** against **10 stops with 1 change**. The faster trip saves three modelled minutes for ₹9 more. Several priorities can produce the same itinerary.

![Route comparison from a console run](docs/compare.png)

4. Choose **1** to inspect the fewest-stop route. Pay with **1** or cancel with **0**. The ₹36 charge leaves ₹64.

![Interchanges and card debit](docs/ride.png)

*Images are typeset excerpts from actual console output. Highlighting is for readability.*

## Explore

| Menu | What to try |
| --- | --- |
| 9 | Compare four priorities, add credit or find stations within N stops |
| 1, 3 | Get the legacy recommended journey, track diagram and distance-based ticket quotes |
| 2, 4 | Browse lines, add connections or close Majestic and repeat a search |
| 5, 6 | Review legacy journeys and export receipts, route CSV or station CSV to `exports/` |
| 7, 8 | Run the original checks or exit |

A stop is a station reached after boarding. Card mode charges ₹5 per stop, discounted to ₹4.50 outside 08:00–10:00 and 17:00–20:00 (end exclusive). These are project choices. Insufficient funds leave the balance unchanged. Card payments are separate from legacy distance fares and history. Session changes reset on exit. Export names can repeat across runs, so keep important receipts elsewhere.

## Architecture

```mermaid
flowchart LR
    D[JavaFX WebView or portable browser] --> BUNDLE[Offline planner bundle]
    BUNDLE --> R
    BUNDLE --> C
    UI[Main · console] --> S[MetroMindService]
  UI --> C[TravelCard · paise]
  UI --> B[Reachability · BFS]
  S --> R[RouteEngine · Dijkstra]
  S --> F[FareEngine · distance slabs]
  S --> X[FileExporter · text and CSV]
  R --> G[MetroGraph · adjacency lists]
  B --> G
  N[NetworkDataInitializer] --> G
```

The console uses the Java standard library. The optional planner in `desktop/` builds the route choices and fare quotes in Java, then packages them with HTML, CSS, SVG and JavaScript. The browser and JavaFX WebView handle playback and simulated debits locally. Rebuild after network changes. Neither client needs a database or API key. [Algorithms, source map and research](EXPLANATION.md)

## Verify

After compiling with the command above, run from a disposable working directory if you need to protect earlier exports.

```sh
java -cp bin Main --test
java -cp bin Regression
```

The built-in suite writes sample exports. Regression checks all ordered station pairs against BFS, transfer costs, bidirectional closures, payment refusal, exact balance and peak boundaries. CI targets Java 11, 17 and 21.

## Next steps

Validate a dated transit feed, move fare parameters into versioned configuration and add a persistent transaction ledger with separate receipt IDs. Timetables and live service updates are outside the current model.

Original contributors include [Lakshya241](https://github.com/Lakshya241) and [Harshy-cmd](https://github.com/Harshy-cmd). The enhancements on `harsh` are AI-assisted. Keep this reference implementation separate from independent student assessment.
