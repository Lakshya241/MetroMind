# MetroMind visual direction

The reference is a station diagram beside a ticket counter. Give the map the widest surface. A passenger should be able to choose stations, compare time against changes and see the fare without navigating through a welcome screen.

- **Materials and colour.** Use transit green #073F35 for signage, warm paper #F8F7F1 for the map and amber #FFCA48 for a selected stop or action. At night use #102620 with off-white lettering. Reserve the five line colours for service information. Always pair colour with a name, letter or shape.
- **Type.** Segoe UI or the platform sans for names and actions. Use tabular numerals for times and costs and a monospace face for station codes. Headings run 20–28 px, body copy 14–16 px. Keep station names in sentence case.
- **Geometry.** Work in 8 px increments with 4 px for small gaps. Use ruled lists, square-ended signage, round station marks, and a double ring for interchanges. The mark follows the path of an M between stops. Draw icons with consistent two-unit strokes.
- **Voice.** Name a destination or action directly. Explain consequences before debit. Say what failed and how to recover. Always identify the simulation.
- **Interaction.** Show the selected journey immediately. Use deliberate play, pause and restart controls. Respect reduced motion. Keep station search, route selection and every payment step available from the keyboard. On phones place the map between the station controls and the route list. On tablets place the alternatives side by side above the map.

## Review procedure

Run `desktop.bat --check` on Windows with JDK 17. For an independent portable build, compile `javac --release 17 -encoding UTF-8 -d bin *.java desktop/PlannerBundle.java` then run `java -cp bin PlannerBundle`. Open the generated `bin/MetroMind.html` in a JavaScript-capable browser.

With Chrome installed, run these PowerShell commands to capture the planner and dialogs at 320, 390, 768, 1024 and 1440 pixels in both themes.

```powershell
npm.cmd install --prefix bin/audit --ignore-scripts axe-core playwright
$env:NODE_PATH="$PWD/bin/audit/node_modules"
node tests/screens.cjs
```

The suite checks page overflow at all five widths and runs axe-core WCAG 2.1 A/AA rules at 390 and 1440. It deliberately removes an itinerary in memory to test the no-route state. Browser screenshots live in bin/review. These checks do not certify accessibility or replace assistive technology and physical device testing.

The first review found conflicting accessible names on station buttons, unreadable station labels on narrow maps, excessive blank space in empty search and no keyboard path into station details. The revised UI uses visible button text, a smaller set of map labels, compact empty results and a keyboard-accessible directory. A keyboard test exposed Enter triggering the next dialog's close action, so search consumes the selection key.

## Stitch integration

The master prompt in [stitch-prompts.md](stitch-prompts.md) produced a design system and two planner frames, desktop 1440 × 900 and mobile 390 × 844. The implementation translates their 56 px signage bar, 420 px desktop rail, station badges, amber comparison strip, grouped routes, dock and mobile sheets to local HTML and SVG. The desktop renderer is JavaFX WebView. The same document can run in a browser without network access.

The generated sample used abbreviated topology and conflicting station codes. MetroMind retains the Java graph, codes, leg changes and computed fare examples. It omits unsupported accessibility claims about individual stations. Rendered maps are illustrative. The route list and station directory give keyboard users alternatives to map gestures.

Typography uses Latin WOFF2 files from Fontsource via npm. Libre Franklin 700 and Source Sans 3 400/600/700 use package version 6.0.1. Source Code Pro 500 uses 6.0.2. All three families are distributed under SIL OFL 1.1. Copyright and licence notices live beside the fonts in desktop/fonts and are embedded in the generated document. Segoe UI and Consolas provide offline fallbacks, including for unsupported glyphs.

The desktop check captures the loading screen, a simulated startup failure and the running planner. The screen suite also checks projected balance, selection by keyboard, focus restoration, changing the hour and the theme switch. It exercises unavailable routes using a test fixture. No real outage or payment is involved.

## Stitch screen pass

Nine screen prompts produced state studies for startup, planning, endpoint search, the directory, stops, playback, the card, ride review and payment outcomes. The three follow-ups covered keyboard flow, shared components and responsive layouts. These states stay in one planner so opening a sheet never discards the trip.

- The directory counts each station once per line. Interchanges appear on multiple lines. Back restores the filter, query and selected row.
- Open a leg to inspect intermediate stations. Its boarding and transfer points remain visible when collapsed. Playback can step one stop at a time.
- Switching hours keeps the chosen itinerary. Review shows the price per stop, the pricing rule and the projected balance. An unsuccessful debit preserves credit. A successful debit returns focus to playback.
- Shortcuts are scoped to route or playback controls so typing a station code cannot accidentally restart a trip. At normal map zoom a vertical swipe scrolls the page. Zoom in to pan the schematic and use Fit to reset it.

The first pass showed an extra rail beside the stop strip, an uneven line-filter row and a map label crossing the Pink Line. The revised layout uses one connected strip, two rows of filters and a label below Central Silk Board. The browser suite checks five widths in both themes. A browser viewport is only a proxy for a physical phone.
