# MetroMind visual direction

The reference is a station diagram beside a ticket counter. Give the map the widest surface. A passenger should be able to choose stations, compare time against changes and see the fare without navigating through a welcome screen.

- **Materials and colour.** Use transit green #073F35 for signage, warm paper #F8F7F1 for the map and amber #FFCA48 for a selected stop or action. At night use #102620 with off-white lettering. Reserve the five line colours for service information. Always pair colour with a name, letter or shape.
- **Type.** Segoe UI or the platform sans for names and actions. Use tabular numerals for times and costs and a monospace face for station codes. Headings run 20–28 px, body copy 14–16 px. Keep station names in sentence case.
- **Geometry.** Work in 8 px increments with 4 px for small gaps. Use ruled lists, square-ended signage, round station marks, and a double ring for interchanges. The mark follows the path of an M between stops. Draw icons with consistent two-unit strokes.
- **Voice.** Name a destination or action directly. Explain consequences before debit. Say what failed and how to recover. Always identify the simulation.
- **Interaction.** Show the selected journey immediately. Use deliberate play, pause and restart controls. Respect reduced motion. Keep station search, route selection and every payment step available from the keyboard. At narrow widths place the map between the station controls and the route list.

## Review procedure

Run `desktop.bat --check` on Windows with JDK 17. For an independent portable build, compile `javac --release 17 -encoding UTF-8 -d bin *.java desktop/PlannerBundle.java` then run `java -cp bin PlannerBundle`. Open the generated `bin/MetroMind.html` in a JavaScript-capable browser.

With Chrome installed, run these PowerShell commands to capture the planner and dialogs at 320, 390, 768 and 1440 pixels in both themes.

```powershell
npm.cmd install --prefix bin/audit --ignore-scripts axe-core playwright
$env:NODE_PATH="$PWD/bin/audit/node_modules"
node tests/screens.cjs
```

The suite checks page overflow at all four widths and runs axe-core WCAG 2.1 A/AA rules at 390 and 1440. It deliberately removes an itinerary in memory to test the no-route state. Browser screenshots live in bin/review. These checks do not certify accessibility or replace assistive technology and physical device testing.

The first review found conflicting accessible names on station buttons, unreadable station labels on narrow maps, excessive blank space in empty search and no keyboard path into station details. The revised UI uses visible button text, a smaller set of map labels, compact empty results and a keyboard-accessible directory. A keyboard test exposed Enter triggering the next dialog's close action, so search consumes the selection key.
