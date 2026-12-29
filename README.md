# MetroMind

**Would you take two extra stops to save three minutes?** MetroMind lets you try that trade-off on a simplified Bengaluru metro network. Compare routes, change a track's availability and see how the journey changes. Runs offline with a JDK.

> Educational simulation. The 63 stations and five corridors form a hand-built model. Connections, times, fares and concessions are illustrative. Check with the operator before travelling.

## Try it in two minutes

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

Java standard library, UTF-8 files and GitHub Actions. No dependencies, database or API key. [Algorithms, source map and research](EXPLANATION.md)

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
