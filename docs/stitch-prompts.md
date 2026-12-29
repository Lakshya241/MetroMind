# MetroMind · Google Stitch design brief

Paste the master prompt first. The numbered prompts refine individual screens in the same project. Use the last three prompts to review the set as one product.

## Master prompt

Design MetroMind, an offline Bengaluru metro simulator for commuters exploring route trade-offs and students demonstrating graph routing. Create connected, high-fidelity application screens. Start with the working journey planner at 1440 × 900 and 390 × 844. Give the schematic the largest area. Skip landing pages, login and setup. A first-time rider can preview a sample journey for free, compare alternatives, search or tap a station, change the departure hour, review the fare and pay with simulated credit.

Use this exact first frame. Banashankari (GL14) to Indiranagar (PL09), 10:00, travel card ₹0. The 63-station model has Purple, Green, Yellow, Pink and Blue lines. Draw a legible diagram with station dots, interchange rings, distinct A/B markers and a named legend. Show two selectable routes. Fewest stops and shortest distance coincide at 34.5 min, 8 stops, 3 changes, 15.3 km, ₹36. Highlight Green to RV Road, Yellow to Jayadeva Hospital, Pink to MG Road and Purple to Indiranagar. Fastest and fewest changes coincide at 31.5 min, 10 stops, 1 change at Majestic, 17.2 km, ₹45. Show the decision clearly with “Save 3 min for ₹9 more”. Group identical paths. Keep swap, hour, view stops, search, zoom, fit, play/pause/restart, review ride, theme and travel card available.

Make it feel like Bengaluru station signage beside a paper ticket. Draw a track-shaped M between two stops. Use transit green #073F35, warm paper #F8F7F1, ink #122E28, muted #485F57, amber #FFCA48 with dark text. Dark theme uses #102620, #142F28 and #F4F6EE. Use line colours #783CBD, #007D51, #A66A00, #C22264 and #1264BC with text labels. Segoe UI or a platform sans, tabular fares, Consolas station codes, 24–28 px headings, 14–16 px body, 8 px rhythm, 2 px stroke icons. Prefer ruled lists and clear selection marks. Avoid gradients, glass, emoji, decorative dashboards, invented metrics and stock photography.

Design the planner, station search and directory, station details, itinerary, animated journey, travel card, fare review and payment outcomes. Show loading, empty, error, success and first use. Use a side panel on desktop, stacked controls and paired routes on tablet, thumb-friendly sheets on phones. Meet WCAG 2.1 AA with keyboard navigation, visible focus, 44 px targets, text equivalents, reduced motion and non-colour cues. Preserve offline Java 17 routing, JavaFX WebView and portable HTML/SVG compatibility. No live data, accounts, real payments or external map tiles. Propose better navigation, map legibility and faster search where useful. Explain the trade-offs and keep the sample facts unchanged.

## Screen prompts

### 01 · Startup and first use

Show “Preparing Bengaluru routes…” while Java builds the offline network. On failure offer Retry and explain that the project folder must be writable. Reveal the prefilled journey immediately. Add a dismissible hint “Select a station or play this trip” beside the relevant control so first use needs no tutorial. Mark the model as a simulation.

### 02 · Planner and network

Design the default 10:00 journey using the master data. Show the five-line schematic, count link “63 stations · 5 lines”, fare comparison, selection indicator, route order and play controls. Preserve station positions when toggling routes so users can spot the detour. Suggest a compact comparison strip for elapsed time, changes and price. Include one-path and unavailable states. With no path, retain station controls and disable payment and playback. Keep the map schematic and avoid adding unverified connections.

### 03 · Depart from and Travel to

Create two variants of a searchable station picker. Show full station names, codes and labelled lines. Exclude the opposite endpoint. Searching “majestic” or “PL06” finds Nadaprabhu Kempegowda Station, Majestic, served by Green and Purple. Enter selects the first match, Escape cancels. Show “No matches. Try a shorter name or station code.” Suggest a one-tap clear button and ranking exact codes first so riders can recover quickly.

### 04 · All stations and station details

Open the full 63-station directory from the map count. Show PL06 with the full Majestic name, Green and Purple, Set as origin and Set as destination. Open the same details from a map dot. Disable an action that would make both endpoints identical. Consider line filters and a return-to-results action to preserve search context. Give keyboard users the same choices.

### 05 · Journey stops

Draw a connected vertical strip with station codes and written change instructions. For the ₹36 trip list Banashankari GL14, Rashtreeya Vidyalaya (RV) Road GL13, Ragigudda YL02, Jayadeva Hospital YL03, Dairy Circle PK04, Lakkasandra PK05, Langford Town PK06, MG Road PL08 and Indiranagar PL09. Count eight stops after boarding. Mark actual changes at GL13, YL03 and PL08. Show the alternate Green to Purple itinerary via Majestic as a separate variant. Suggest collapsible legs to scan longer trips quickly.

### 06 · Journey playback

Show ready, playing, paused, changing lines and arrived states in the map footer. Include “Change at Jayadeva”, 3 / 8 stops, a current-stop marker, pause, restart and progress. Provide the text itinerary at all times. Playback is accelerated and free. Reduced motion should advance by discrete stops. Offer next and previous stop shortcuts for a presenter who wants to explain a transfer.

### 07 · Digital travel card

Show a transit pass with a printed line motif, Demo label and ₹0 available. Provide +₹50, +₹100 and +₹200 actions. Tapping +₹100 gives ₹100 available. Explain that credit resets on close or reload. No card number, bank link, account or transaction history. Offer top-ups inline during checkout so insufficient credit never loses a route.

### 08 · Review ride

Show Banashankari → Indiranagar, 10:00, 34.5 min, 8 stops and ₹36. Explain 8 × ₹4.50 at 10% off. Peak is 08:00–09:59 and 17:00–19:59 at ₹5 per stop, so this trip costs ₹40 at 08:00. At ₹100 show a projected ₹64 balance before confirmation. Make “Pay ₹36 from card” explicit. Closing cancels the debit.

### 09 · Refusal and confirmation

From ₹0 show “Ride refused. Add ₹36 more. Your balance is unchanged.” Keep top-up actions visible. After adding ₹100 and paying once, show “Ride confirmed · ₹36 paid · ₹64 left”. Return to the selected trip and start preview unless reduced motion is enabled. Ensure feedback is announced and remains readable. Never imply a valid boarding ticket.

## Boundaries and journey checks

- Preview in one action. Change a station by selecting the field and choosing a result. Update routes immediately. Confirm a funded trip in two actions. With an empty card, add credit inside review and then pay.
- Keep four Java objectives and the current five-line topology. All routes and quotes come from a fixed Java-generated network. The browser stores demo credit in memory. Render with basic CSS, SVG, local icons and simple transitions. Include implementation notes for any proposal that needs new data.
- Console-only tools remain separate. These include the recommendation heuristic, distance-ticket slabs, network editor and closures, nearby stations, journey history, CSV and receipt exports and self-tests. Do not imply they are available in the graphical planner. Do not mix legacy distance fares with the simulated stop tariff.
- Suggestions above are design explorations. Offer alternatives if they reduce steps, improve comprehension or better fit a small screen. Keep the existing actions reachable.

## Follow-up prompts

**Usability** — Walk through changing the origin by keyboard, choosing the faster route, adding credit, paying once and restarting playback. Identify avoidable steps and ambiguous actions. Redesign the weakest interaction. Show focus order, focus restoration, optional discoverable shortcuts and a text alternative to every map action.

**Consistency** — Compare every screen in both themes. Standardize names, symbols, selection, amounts, focus, disabled controls and validation. Verify the two route totals, all interchange names, 4.5:1 text contrast and 3:1 essential graphics and focus contrast. Return a shared component sheet and corrected screens.

**Mobile** — Show 320, 390 and 768 px variants with a software keyboard open, long station names and 200% text. Keep the selected journey and total easy to find. Prevent label collisions and page-wide horizontal scrolling. Explain pan versus page scroll, modal dismissal, sticky actions and one-handed use. Suggest a better layout if the map obscures route choices.
