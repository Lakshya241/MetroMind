# How MetroMind works

## Follow one trip

1. In **Main.java**, the console resolves an exact station or offers substring matches. Menu 9 calls the router directly for comparisons so previewing four candidates cannot add four journeys to history. Menu 1 goes through MetroMindService for a recommendation, distance tickets, history and exports.
2. **MetroDSA.java** holds Station, Connection, MetroGraph, PathNode and RouteEngine. The initializer in Main.java creates the in-memory network. A bidirectional track has two directed edges. A closed edge or inactive endpoint fails the operational check.
3. RouteEngine.search stores the best arrival for each **(station, incoming line)**. Suppose an arrival on Green saves one minute but the next train uses Purple. Arriving directly on Purple may still win by avoiding a four-minute switch. Keeping only the fastest arrival at each station would lose that choice.
4. The priority queue orders by stops, minutes, kilometres or (changes, kilometres). Ties use time then changes. A stale queue entry is skipped when another arrival has replaced it. Positive edge weights and nonnegative transfer penalties allow stopping at the first settled destination. Predecessors yield a path, grouped into consecutive line segments. Passing a junction counts as a change only when the next line differs.
5. **TravelCard.java** quotes in paise and debits only a positive, affordable fare. **Reachability.java** uses a FIFO queue to discover each station once. The first visit gives the smallest hop count, and the search stops expanding at the requested depth.

With S arrival states and A transitions in the expanded graph, lazy priority queue search uses O((S+A) log(S+A)) time and O(S+A) space. BFS uses O(V+E) time and O(V) extra space on the station graph.

The legacy recommendation compares three candidates (time, distance, transfers) using minutes + 7 × changes + 0.15 × kilometres. This is a preference heuristic over those candidates. It can miss a better compromise. The time term already includes walking penalties.

## Engineering decisions

| Priority | Impact / effort | Reason |
| --- | --- | --- |
| Input and routing correctness | High / medium | EOF used to select a default action. A fixed 10,000 km transfer weight could select more transfers on long custom routes. |
| Stop comparison and card | High / medium | The original distance tickets did not cover a stop tariff or credit refusal. |
| Reproducible checks | High / low | tests/Regression.java independently compares hop counts and exercises a three-station counterexample. |
| Live data | Deferred / high | Geometry alone cannot establish a timetable or tariff. |

## Research and data provenance

- [OpenTripPlanner](https://docs.opentripplanner.org/en/dev-2.x/RouteRequest/) supports multiple itinerary objectives and filtering. MetroMind keeps the priority labels even when routes coincide so students can compare objectives.
- [MOTIS](https://github.com/motis-project/motis/blob/master/README.md) illustrates multimodal journey planning. MetroMind stays single-mode with static edge times.
- [GTFS schedule recommendations](https://gtfs.org/documentation/schedule/schedule-best-practices/) inform future imports. Preserve stable identifiers and distinguish station complexes from platforms before mapping transfers.
- [OpenStreetMap](https://www.openstreetmap.org/copyright) could supply station geometry. ODbL requires attribution and carries share-alike obligations for qualifying adapted databases.
- [Wikidata](https://www.wikidata.org/wiki/Wikidata:Licensing) structured data is CC0. Station identifiers and aliases could support matching. Linked images have separate terms.

Neither dataset is bundled. The existing hard-coded model has no verified feed date or upstream licence record. Validate provenance, coverage and service status before replacing it or publishing it as transport data.
