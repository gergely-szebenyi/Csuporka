# Figma handoff: Csuporka "Mézes füzet" → Figma

Status as of 2026-12-06 (session 10: foundations documentation, see below). **Done: Foundations, Design System, Step B (all seven feature pages, 39 light + 39 dark screens with captions), Step C QA, and the small-phone (360 × 780) and tablet (820 × 1180) layouts of every screen (light + dark), and the foundations documentation section on the DS page.** The build is complete as scoped. What is still open is listed under "Out of scope so far"; intentional deviations from the HTML are in gotcha 9 and the session 7 summary.

## Session 11: the simplified screens (2026-12-30)

The user chose simpler screens in `simplify.html`. They are built in place on the large phone (393 × 852), light and dark: **2.1, 2.2, 4.1, 4.3, 4.4, 5.1, 6.2, 7.2** and the new **4.9 Recept szerkesztése**. Restore point in the version history: "Egyszerűsítés előtt".

- Plain page: no Paper Background, no Margin Line, no wordmark on top, content 24 from both edges, no button shadow.
- New DS section `Egyszerű nézet` `108:440` with the `Simple …` components and the icons `history` and `check` (ids in the ledger).
- Page Title, Section Header, Profile Card and Shopping Item are the old components with the left padding overridden in the instance.
- **Not changed yet:** the other states of these pages, pages 1 and 3, and every small phone and tablet frame. They still show the squared page.
- Gotcha: after tinting icons inside a frame that is already in Dark mode, they keep the Light color. Set the frame's Color mode to Light and back to Dark.

## Session 10: foundations documentation (section `Alapok`)

New Section **`Alapok`** `66:813` at the top of the DS page (x 0, y 0, 1764 × 2660); every other section moved down by 2780 and keeps the 120px gap. It holds one vertical auto layout frame `Alapok · dokumentáció` `66:440` (1636 wide, gap 40) with four rows, built from the HTML `designSystem()` board:
- **Alapelvek** `66:441`: the five principle cards (Display/Section title, Body/Small muted text).
- **Színek** `66:457`: 20 swatches each in a light card and a dark card (the dark card has Color mode Dark set explicitly). Every swatch fill is bound to its semantic variable; the label shows the HTML name, the variable name and the hex resolved for that mode. Label color is `color/fixed/ink` or `color/text/on-pot` by luminance.
- **Betűstílusok** `66:624`: a table of all 27 local text styles (style name, a sample set in that style, font · size/line height · usage). Samples use muted / faint / rust where the HTML does.
- **Térköz és szabályok** `66:735`: spacing scale (rectangles with width/height bound to `space/*`), layout tokens, radius scale bound to `radius/*`, the four shape samples (hand corner, sticky note with Shadow/Sticky rotated 1.2, button with Shadow/Button, sheet top 28 with Shadow/Sheet) and motion; next to it the Akadálymentesség and Méretek cards (Méretek updated for the Figma sizes: Compact styles, Nav Rail, 820 × 1180).

Cards: `color/bg/surface` fill, 1px `color/border/line` stroke, `radius/xl`, padding `space/22`, headings Label/Default faint. Not built: the HTML "Alapelemek" sample cards (light/dark), because every component they show is already on the DS page in its own section. Script: `docs/design/figma-docs.js` (prepend nothing; it carries its own helpers).

## Session 9: small phone (360 × 780) and tablet (820 × 1180)

Every screen now exists in three sizes on its feature page, each in light and dark. Page layout, top to bottom: label text `Nagy telefon · 393 × 852` (y −90), the existing 393 rows (light y 0, captions 872, dark 1052); label `Kis telefon · 360 × 780` (y 2094), small light y 2184 (x = col × 440), captions 2984, small dark 3164; label `Tablet · 820 × 1180` (y 4134), tablet light y 4224 (x = col × 920), captions 5424, tablet dark 5664. Frame names: `<id> <title> · Kis telefon`, `… · Tablet`, plus ` · Dark`. All ids are in the ledger under `screensSmall` / `screensTablet`.

**DS changes** (all in the ledger under `sizeVariants`):
- **Status Bar** gained `Size = Large / Small / Tablet` (Small 38 tall, punch-hole dot, 13px time; Tablet 30 tall, no island). **Home Indicator** `Size = Large / Tablet` (200 wide; the small phone has none).
- **Nav Pot Item** `Size = Large / Small / Rail` (Small: 56 pot raised 30; Rail: inline pot, no ring, gap 5). **Bottom Nav** `Size = Large / Small` (360 × 76, padding-top 10).
- New **Nav Rail** `54:554` (Active = Tervező / Bevásárlás / Profil): 108 wide, paper fill, 1.5 ink right rule, padding-top 56, gap 26 (no tokens for 56/26: intended, from `.rail`), Nav Item icons 26.
- **Page Title** `Size = Hero Compact / Title Compact` with new text styles `Display/Hero Compact` 29 and `Display/Title Compact` 25.
- **Variety Chip** `Size = Default / Compact` (Label/Small 12.5, gap 5). **Variety Block** is now a component set `54:648` (`Size = Default` = the old `8:138`, `Size = Compact`).
- **Paper Background**: the grid vector is now 828 × 1188 with MIN constraints inside the clipped component, so instances of any size keep 18px cells (it used to scale).
- **Input Cell** value text: single line with ellipsis (narrow ingredient-name cells on the small phone broke words mid-word).

**How the screens were made** (scripts saved as `figma-small-phone.js` and `figma-tablet.js`):
- Small phone: clone of the 393 screen, `resize(360,780)`; Status Bar / Bottom Nav to `Size=Small`; Home Indicator removed; Margin Line moved up 12 (status bar is 12 shorter); Page Title to the Compact sizes; Variety Block to Compact; Toast bottom 88; Bottom Sheet padding-bottom 22, full sheet 94% (733); camera text at 64%, viewfinder at 44%. Width fix pass: any FIXED child that filled its vertical parent becomes FILL, and children that were exactly `inner − 16` (Day Rows, ingredient and shopping items: the CSS `margin-right:16px`) are resized to the new `inner − 16`.
- Tablet: new 820 × 1180 horizontal frame: Paper Background (abs) → **Nav Rail** (when the phone screen has a Bottom Nav) → `Main` → Status Bar Tablet (abs, on top) → Toast → Scrim → Home Indicator Tablet. `Main` holds either a centered **600 Pane** (padding-top 44) or **two columns** (370 + fill, padding-top 34, second column with a dashed 1.5 `color/border/line-2` left rule), each holding a clone of the phone's `Screen` frame and its own Margin Line at x 64.
  - Two columns, as in the HTML `tab:` functions: 2.1 planner + shopping list (no top bar), 2.7 planner + recipe detail, 4.1 recipe list + 4.3 detail, 6.1 / 6.2 profile + 7.2 notifications, 7.2 6.1 + 7.2, 7.4 6.1 + 7.4.
  - 5.1 / 5.2: the shopping groups are split into a `Two Columns` frame (gap 24, right padding 16) inside the 600 pane, balanced by height.
  - No rail: 4.5–4.7 (form), 7.1, login, 6.5, 7.5. Login: `Login` frame 440 wide, centered, padding-bottom 120, Error note re-placed at `Buttons.y − 70`.
  - Overlays float centered: Bottom Sheet 520 wide, all corners `radius/2xl` (26), padding-bottom 22, hugging its content (3.1 list: 857, max 86% = 1015). Dialogs stay 345. Toast 380 wide, 28 from the right and bottom.
  - 6.5 / 7.5 are the phone frame resized: close button at top 40, viewfinder at 44%, camera text at 68%, push notification stretched to 12px side margins.

**Known deviations:** the tilted Link Card (4.4) keeps its 299 card width on tablet (the HTML card is block width, 502); its card is rotated, and rotated children cannot FILL. The 4.5–4.7 category grid stays the existing 2-per-row wrap on the small phone (the HTML has 3 columns with 12.5px labels).

**New gotchas (24–26):** see the list below.

## Session 8: design review fixes (2026-12-06)

User feedback, all fixed in Figma (light + dark) and in the HTML source:
- **1.3**: the logo jumped up when the error note appeared (the note was in flow and shrank the FILL Hero). The `Error` frame in `Login` is now `layoutPositioning = ABSOLUTE` (x 28, y = Buttons.y − 70, constraints STRETCH / MAX), so the Hero stays 631 tall and the pot sits at y 197.5 exactly as on 1.1. HTML: the note sits in a zero-height relative wrapper, absolutely positioned 14px above the buttons.
- **6.2**: the "Csatlakozás másik háztartáshoz" List Row was removed (light `31:526`, dark `32:1114`) and from `profileBody` in the HTML. Product decision: only a solo user can join a household (recorded in `app-household-ui` and `be-households`, chunks 10 and 21).
- **6.1 / 6.6**: the button labels inside the **Dashed Box** main component (`12:210`) still carried a range UNDERLINE override from the session-3 bug. Set to NONE on the main component; no Button label in the file is underlined now (Text variants keep their Underline rectangle).
- Logo: the user feels the pot and the "csuporka" wordmark don't belong together. New page **`🧪 Logó változatok`** (`43:256`) holds an exploration, not yet applied to the DS: section `Jelek` with local components (A ink-outline pot `43:264`, B pot-as-o glyph `43:268` + B wordmarks `43:279` / `43:285`, C little pot with handle/steam/heart `43:278`, A/C lockups `44:276` / `44:285`; colors bound to ink / honey / pot-lid / rust / brand), and board `44:296` with one row per option (current, A, B, C): top bar, login hero in Light and Dark, app icon. Marks are scaled with `rescale()` so strokes scale too. The user also likes the name **Csipetke**: board `48:502` (right of the first board) with section `Csipetke jelek` `47:600`: D three pinched dough pieces + paprika `47:521`, E dough piece as the i-dot (`csıpetke` with a dotless i, piece placed from the flattened glyph bounds) `47:526`, F bogrács with paprika soup and csipetke `47:539`; text wordmarks `csipet·ke` with `ke` in `color/text/brand`. Waiting for the user's pick (name + mark); then replace `Logo/Pot`, `Wordmark`, `Wordmark Large` and `Illustration/Pot` in the DS (and POT / ILL.pot in the HTML).

### Session 8, part 2: logo A applied, notebook copy removed

- **Decision:** the name stays **Csuporka**; logo **variant A** (ink-outline pot) is applied. The user may revisit later, so the exploration page `🧪 Logó változatok` stays.
- **`Logo/Pot` `6:34`** now holds the A geometry (children Honey Fill, Body Outline, Lid Fill, Lid Outline, Drip; SCALE constraints; strokes `color/text/ink`). Every use updated through instances: Wordmark / Top Bar, Nav Pot Item / Bottom Nav, QR Note, Push Notification.
- New variable **`color/text/on-pot`** `VariableID:50:3243` (cream `#FBF6EE` in both modes, WEB `var(--on-pot)`). The outline strokes of the pot are overridden to it wherever it sits on the dark pot background: Nav Pot Item (both variants), QR Note, Push Notification. HTML: `POTD(s)` = `POT(s,'var(--on-pot)')`, `--on-pot` token added.
- **Login 1.1–1.3 (+ Dark):** the hero `Illustration/Pot` 132 was replaced by a `Logo/Pot` instance with `rescale(2.7)` (108, strokes scale), so the login mark and the top-bar mark are the same. HTML: `POT(108)`.
- `Illustration/Pot` `6:6` is unchanged; it is still used by empty states (4.2) together with the other thin-line illustrations.
- **Copy without the notebook metaphor** (user: no references needed): tagline "Heti menü az egész háztartásnak." (1.1–1.3), 2.6 Empty State title "Most nem érjük el a heti tervet", 4.2 + Empty State default "Még nincsenek receptek", 4.1 caption "Betűrendes lista.". The HTML design-doc paragraphs that describe the style ("kockás füzet") were left as documentation.

## Session 7 summary (read first)

- Built and screenshot-verified against the HTML: **6.1–6.7** on `6 · Profil és háztartás`, **7.1–7.5** on `7 · Értesítések`, **1.1–1.3** on `1 · Bejelentkezés`, each with its Dark row (same layout as before: row 0 light, captions at y = 872, dark clones at y = 1052). All ids are in the ledger under `screens` (78 entries).
- New file **`docs/design/figma-profile.js`** (prepend after `figma-overlays.js` + `figma-recipes.js`): `members(parent,[[initials,name,honey?]])`, `lrow(parent,{icon,title,value,sub,chev,toggle,danger})` (List Row with Icon swap and the exposed Toggle state), `listBox(parent,name,top)` (right padding 16, optional token top padding), `profileBody(scr,{house})`, `notifBody(scr,{os})`.
- One-off local constructions (not in the DS, used on one screen each): 6.5 camera background (radial gradient rectangle, raw photo colors on purpose), viewfinder (imported from the HTML SVG with `createNodeFromSvg`, stroke bound to `color/accent/honey`) and camera text; 7.5 lock-screen gradient rectangle and clock (`Body/Strong` 15.5 for the date, CSS 700 17; `Display/Clock` for the time); 1.x login hero (Illustration/Pot 132, Wordmark Large, tagline `Body/Strong` fixed 280 wide, fine print `Body/Caption` with a honey underline range).
- Fixed during the session: the Google/Apple button icons (gotcha 21) and the 1.2 spinner (tinted to `color/brand/google-text` so it stays visible on the always-white Google button in Dark).
- **Step C QA results** (structural script on every feature page + one screenshot per page): every screen has a Dark twin and a caption; 0 instances without a main component; 0 `tmp` nodes; fonts only Fredoka SemiBold, Nunito SemiBold/Bold/ExtraBold, Caveat Bold; 0 unbound solid paints outside instances except the intended 6.5 camera and 7.5 lock gradients. Unbound paddings that have no token in the scale (intended): Bottom Sheet bottom 34 (home-indicator safe area), 6.4 QR Wrap top 34, 7.1 Empty State Wrap top 84 (HTML padding-top 110 minus the component's 26) and Buttons top 30, 1.x Login bottom 30. Screenshots showed no clipped text, overlaps, default text or wrong variants.

## Session 6 summary

- Built and screenshot-verified against the HTML: **2.2–2.9** on `2 · Tervező` (2.7 sits in column 6), **3.1–3.4** on `3 · Recept hozzárendelése`, **5.1–5.3** on `5 · Bevásárlás`, **4.1–4.8** on `4 · Receptek`. Each page also has a **Dark row** (y = 1052, frames named `<id> <title> · Dark`, Color collection mode Dark `3:2` set explicitly on the frame). All ids are in the ledger under `screens`.
- Page layout: light screens in row 0 at `x = col × 473`, captions at y = 872, dark clones at y = 1052. Columns follow screen order (2.7 = column 6 on the planner page).
- **The Week Break nit from session 5 was a false alarm.** In instances the rule is 377 of 393 wide, so it already stops 16px before the right edge. Nothing to fix.
- `figma-screen-prelude.js` → `inst()` now matches variant names in any order ("Variant=Primary, Size=Default" equals "Size=Default, Variant=Primary").
- New file **`docs/design/figma-overlays.js`** (prepend after `figma-screens-plan.js`): `RECIPES` data, `scrim(f,center)` (full-frame `color/bg/scrim`, inserted under the Home Indicator; center = dialog with 24 padding), `bsheet(f,{date,title,full})` (bottom sheet: paper + Paper Background grid, top `radius/sheet`, Shadow/Sheet, padding 10 0 34, Sheet Header; `full` = 94% height), `bp(parent,top)` (22 side padding), `gap(parent,top,{center,spacing,name})` (replaces a CSS margin-top with a token-bound top padding), `catIcon`, `catLine(parent,c,name)` (26px category icon + bold name), `recipeRows(parent,{sel,q})` (HTML `pickerList`, right padding 16), `innerMargin(box,top)` (Margin Line inside a container).
- New file **`docs/design/figma-recipes.js`** (prepend after `figma-overlays.js`): `variant(name,props)` (finds a variant component), `topBarAct(scr,type,{icon}|{button,label,btnIcon})` (Top Bar with action: an Icon Button with a swapped icon, or a Button variant swapped into the `Action` slot), `blockpad(parent,top,{dir,right,spacing,name})` (`.blockpad` 16 20 0 78), `mtext`, `btn(parent,variantProps,label,icon)`, `recipeDetail(scr,{link})`, `labelPart(text,'(nem kötelező)')` (faint suffix on a label), `recipeForm(scr,{edit,link,err})`.
- Assembling: `cat figma-screens-plan.js figma-overlays.js figma-recipes.js <body.js> > body-all.js && ./assemble-screen.sh <PAGE_ID> body-all.js > run.js` (include only the files the page needs). Scripts up to ~23k characters ran fine. Session 6 pasted run.js with a trimmed `LEDGER` holding only the components the page uses.
- Patterns that worked:
  - Each screen goes through a guard: `mk(id,col,nav,fn)` skips the screen if a frame named `id …` already exists, so a re-run is safe.
  - End each build script by screenshotting the new frames (`await frame.screenshot({scale:0.5})`). Only about 5 inline images come back per call, so screenshot the rest in a second call.
  - Dark rows: clone each frame, set `y += 1052`, call `setExplicitVariableModeForCollection(COLL,'3:2')`, and load fonts first. This rendered correctly every time (paper grid, scrim, toast, Link Card staying light on purpose).
- Instance range styling works: the 4.6 Field value has a wavy honey underline on the URL range. The label "(nem kötelező)" uses a faint SemiBold range. Gotcha 2 only applies inside main components.

## Pages 6, 7, 1: built in session 7

The per-screen specs that were here are now implemented; see the session 7 summary and `figma-profile.js`. HTML: `profileBody` / `notifBody` and screens 6.1–7.5 on lines 709–757, login on lines 604–612.

## Session 5 summary

- New file **`docs/design/figma-screen-prelude.js`**: prelude for feature pages. It switches to `PAGE_ID`, resolves all DS components by id from the ledger (no DS page switch), and adds screen helpers: `phone(name,col,row,{nav,statusBar,paper,marginTop})` (393×852 frame with Paper Background, Margin Line at x=64, Status Bar, a clipping `Screen` column, optional Bottom Nav, Home Indicator), `caption(f,id,title,note)` (under the frame), `topBar(scr,type,{action})`, `sheet(scr)`, `pageTitle(parent,props,size)`, `variety(parent,cover,none)`, `dayRow(rows,d,o)` (maps HTML WEEK/PAST rows to Day Row / Today Row / Week Break variants), `rowsBox`, `block(parent,name,comp,{variant,p})`, `toast(f,text,action)`, `darkClone(f)`, `inst(name,variantName,parent)`, `setP(inst,{Prop:value})` (throws on unknown props), `swapIcon(inst,prop,compName)` (swaps an icon and keeps the variant's color), `swapTarget`, `CATNAME`.
- New file **`docs/design/assemble-screen.sh <PAGE_ID> <body.js> > run.js`**: prepends `PAGE_ID` and a `LEDGER` literal (from `figma-build-state.json`), adds the screen prelude, strips `//` comments and runs `node --check`. Paste run.js into `use_figma`. (Copy body files to the scratchpad; the script reads the ledger from `docs/design`.)
- New file **`docs/design/figma-screens-plan.js`**: planner data (`WEEK`, `PAST`, `COVER`) and `planner(scr,{week,cover,none,hi,ptr})` that composes Top Bar Brand → Page Title → Variety → [Pull to Refresh] → Earlier Hint → rows → End Note.
- Screen **2.1 Ez a hét** (`23:248`) is built and its screenshot matches the HTML: wordmark, title, variety chips (Rizs missing), today sticky note, week break, filled/continued/empty rows, raised pot nav.
- (Resolved in session 6: the Week Break rule already stops 16px short in instances; no fix needed.)
- When pasting run.js, the `LEDGER` literal can be trimmed to the components the page uses (session 5 did this to save space); the full one also works.

## Goal (from the user)

Push the HTML design `docs/design/design.html` into Figma:

- **One Design System page** with **only reusable components**, so changes happen in one place.
- **One page per feature section** of the HTML, with every screen built from instances of those components.
- Figma best practices: auto layout wherever children are related, consistent spacing through tokens, no hardcoded values (bind variables and styles) unless a fixed value is intended (for example device frame sizes or icon geometry).

Target file: https://www.figma.com/design/ZB9EzZ2wRAPHZXDgsdxIOK/Csuporka-designs (fileKey `ZB9EzZ2wRAPHZXDgsdxIOK`)

## Files to read first

| File | What it is |
|---|---|
| `docs/design/figma-handoff.md` | This document |
| `docs/design/figma-build-state.json` | **State ledger.** Every page, section, collection, style and component id. Update it after every write. |
| `docs/design/figma-prelude.js` | **Helper prelude.** Paste it at the top of every `use_figma` script (each script runs in isolation). Variable, style and component lookups plus helpers: `paint` (bound paint; since session 4 its base color is the resolved Light value, see gotcha 15), `bind`, `pad`, `rad` ('hand' / 'field' corner sets), `strk`, `AL` (auto layout frame), `comp`, `T` (styled text), `sec`, `flow`, `grid`, `tint`, `icon`, `fillW`, `wrapText`, `vinst` (variant instance by "Prop=Val, …" name), `setP` (set component props by name), `fixedW`, `bot`, `marg`, `linkP`, `prefs`, `CATS`. **On a feature page, replace the first line** (see Step B). |
| `docs/design/figma-screen-prelude.js` + `assemble-screen.sh` | Feature-page prelude and assembler (session 5). Use these on feature pages, not `figma-prelude.js`. |
| `docs/design/figma-screens-plan.js`, `figma-overlays.js`, `figma-recipes.js`, `figma-profile.js` | Page helpers: planner (session 5), overlays/sheets/recipe list and recipe detail/form (session 6), profile/notification bodies (session 7). |
| HTML source (`design.html`; line numbers approximate, session 8 shifted them by a few lines) | CSS tokens on lines 76–84, component CSS on lines 89–390, icon SVGs on lines 417–493, data constants on lines 496–524, screen helpers and bodies on lines 528–600, screens (`add(...)`) on lines 600–760, DS board on lines 780–847 |

**Workflow that worked:** write the script body to a scratch file, run `cat figma-prelude.js body.js | grep -v '^//' > run.js`, syntax-check it with `{ echo "(async()=>{"; cat run.js; echo "})"; } > chk.js && node --check chk.js`, then paste run.js into `use_figma`. Scripts of 9–16k characters worked fine (the limit is 50k).

## How to resume

1. Load skills `figma:figma-use` and `figma:figma-generate-design` (screens). Pass `skillNames: "figma-use,figma-generate-design"` on every mutating `use_figma` call. Add `figma-generate-library` only if you edit DS components.
2. Load the Figma tool schemas with ToolSearch: `select:mcp__plugin_figma_figma__create_session,mcp__plugin_figma_figma__use_figma,mcp__plugin_figma_figma__get_screenshot,mcp__plugin_figma_figma__get_metadata`.
3. Call `create_session` with the fileKey (last session id: `cfcb4e86-77a7-448a-8eec-b50ca30480d0`; start a new one if it is rejected).
4. Screenshots: use `await node.screenshot({scale})` inside `use_figma`, or `get_screenshot` with `enableBase64Response: true` for whole pages.
5. Steps B and C are complete. For new screens or variants, copy the `mk()` guard and screenshot loop from session 6/7 and assemble with `assemble-screen.sh` plus the page helper files.

## What exists in Figma now

### Pages

| Key | Page name | Page id | Content |
|---|---|---|---|
| ds | 🍯 Design System | `0:1` | 12 Sections (`Alapok` docs on top, then 11 component sections), all filled, stacked vertically at x=0 with 120px gaps, `color/bg/paper` fill |
| auth | 1 · Bejelentkezés | `3:2` | ✅ 1.1–1.3 light + dark |
| plan | 2 · Tervező | `3:3` | ✅ 2.1–2.9 light + dark |
| assign | 3 · Recept hozzárendelése | `3:4` | ✅ 3.1–3.4 light + dark |
| recipes | 4 · Receptek | `3:5` | ✅ 4.1–4.8 light + dark |
| shop | 5 · Bevásárlás | `3:6` | ✅ 5.1–5.3 light + dark |
| house | 6 · Profil és háztartás | `3:7` | ✅ 6.1–6.7 light + dark |
| notif | 7 · Értesítések | `3:8` | ✅ 7.1–7.5 light + dark |

### Foundations

- **Primitives** `VariableCollectionId:3:9`: 53 raw colors, hidden.
- **Color** `VariableCollectionId:3:63`: modes **Light** `3:1`, **Dark** `3:2`. 46 semantic colors aliased to primitives, WEB code syntax = CSS variable names. Groups: `color/bg/*` (paper, grid, surface, surface-2, field, note, honey, rust, sage, pot, button, toast, scrim, qr-paper), `color/text/*` (ink, muted, faint, honey, brand, rust, sage, on-button, on-toast, on-honey, on-danger, **toast-action** (new in session 4: honey in Light, dark honey text in Dark, as in the CSS)), `color/border/line|line-2`, `color/accent/*` (honey, honey-light, pot-lid, margin, highlight, tape), `color/effect/*`, `color/brand/*`, `color/fixed/*` (on-photo, ink, muted, honey-dark, rust; identical in both modes).
- **Layout** `VariableCollectionId:3:109`: `space/0,2,4,6,8,10,12,14,16,18,20,22,24,28,32,40`, `layout/screen-edge` 20, `margin-line` 64, `content-inset` 78, `touch-target` 48, `row-min` 56, `icon-button` 44, `radius/xs 3, sm 10, md 12, md-alt 13, lg 14, lg-alt 15, xl 22, 2xl 26, sheet 28, full 999`, `stroke/line` 1.5, `stroke/default` 1.6.
- **Text styles (25):** `Display/` Wordmark XL 46, Clock 86, Hero 32, Title 27, Sheet 24, Dialog 22, Note 21, Wordmark 21, Section 17, Button 16, Button Small 14.5 · `Body/` Strong 15.5, Strong Small 15, Item 14.5, Regular 14.5, Small 13.5, Caption 12.5 · `Label/` Chip 13.5, Default 13, Small 12.5, Micro 11, **Chip Link** (Label/Chip + underline, used by the Link Entry URL) · `Hand/` Large 23, Default 21, Small 19. Fonts: Fredoka SemiBold, Nunito SemiBold/Bold/ExtraBold, Caveat Bold.
- **Effect styles (10):** Shadow/Button, Button Honey, Delete Chip, Sticky, Sheet, Dialog, Toast, Note Card, Pot Ring, and **Blur/Push** (10px background blur, new).

### Design System components (all ids in the ledger)

All have descriptions, auto layout and variable-bound fills, strokes, padding and radii.

| Section | Components |
|---|---|
| **Icons** `5:2` | 29 `Icon/<name>`, 6 `Icon/Category/<k>`, 4 `Decor/*` (Squiggle, Nav Underline, Avatar Ring, Sheet Handle), **Box Mark** (Empty / Checked / Missing). 24px grid, SCALE constraints, so `resize(n,n)` scales them. Recolor with `tint()`. |
| **Illustrations** `5:3` | `Illustration/` Pot, Basket, Bell, Pot Fill, Offline. |
| **Brand** `5:4` | `Logo/Pot`, `Wordmark`, `Wordmark Large`. |
| **Actions** `5:5` | **Button** `7:84` (Variant = Primary, Secondary, Honey, Danger, Text, Text Danger, Disabled, Google, Apple × Size = Default / Small; props `Label`, `Show icon`, `Icon`). Text / Text Danger carry an **Underline** rectangle (honey / rust, STRETCH). **Icon Button** `7:85` (prop `Icon`). |
| **Inputs** `5:6` | Field, Search Field, Input Cell, Ingredient Row, Ingredient Header, Category Option, Toggle, Stepper, Variety Chip, Variety Block. |
| **Planner** `5:7` | Day Row `10:140` (8 types), Today Row `10:170`, Week Break, Earlier Hint, End Note, Pull to Refresh. |
| **Lists** `5:8` | Shopping Item, Group Header, Link Entry, Recipe Row, List Row, Tag, Avatar, Member, Section Header, Profile Card, Dashed Box. |
| **Feedback** `5:9` ✅ new | **Note** `15:140` (Tone = Honey / Rust / Sage; icon is fixed per tone; prop `Text`; 299 wide, set FILL at use). **Toast** `15:141` (361 wide; `Text`, `Action`, `Show action`). **Empty State** `15:144` (393 wide, carries the 78 inset; `Title`, `Body`, `Illustration` swap, `Show button`; nested **Button** is exposed; resize the illustration 100–120 at use). **Loading** `15:158` (`Text`). **Page Title** `15:185` (Size = Hero / Title; `Date`, `Show date`, `Title`, `Scribble`, `Show scribble` (default off), `Subtitle`, `Show subtitle` (default off); padding 20 20 0 78). |
| **Navigation** `5:10` ✅ new | **Nav Item** `18:157` (State = Active / Inactive; `Label`, `Icon`). **Nav Pot Item** `18:180` (Active / Inactive; pot raised 34px above the item, overflows on purpose). **Bottom Nav** `18:279` (Active = Tervező / Bevásárlás / Profil; 393×88; unclipped). **Top Bar** `18:313` (Type = Brand / Back / Close; `Action` swap (Icon Button by default; preferred values include the Button set), `Show action` (default off); the Action instance is exposed). |
| **Overlays** `5:11` ✅ new | **Sheet Header** `19:231` (393 wide, padding 0 22; `Date`, `Show date`, `Title`). **Dialog** `19:237` (345 wide; `Title`, `Body`; exposed **Cancel** (Text) and **Confirm** (Danger Small) buttons). **Time Wheel** `19:253` (393 wide; `Hour`, `Minute`). **QR Note** `19:268` (taped, tilted card with a generated QR; `Caption`). **Link Card** `19:469` (299 card, tilted; `URL`; exposed **Open Button**). **Push Notification** `19:481` (369 wide; `Time`, `Body`; all colors fixed). |
| **Device** `5:12` ✅ new | **Status Bar** `20:270` (Type = Default / On-photo; `Time`). **Home Indicator** `20:273` (Default / On-photo). **Paper Background** `20:274` (393×852, paper fill + 18px grid as one vector; verified in Light and Dark). **Margin Line** `20:276` (1.5×830, accent/margin 70%). |

### Fixed in session 4

- **Button underline (open item from session 3): resolved.** Root cause: range text decoration syncs across every text node linked to the same TEXT property (`Label`), so setting it on Text variants underlined all 18 variants. All labels were reset to plain Display/Button / Display/Button Small, and Text / Text Danger got a variable-bound `Underline` rectangle instead. The Link Entry URL wavy underline uses the `Label/Chip Link` style plus range decoration and renders correctly (it is a standalone component, so the sync problem does not apply).
- Stale black paints (see gotcha 15) were swept on the whole DS page: none are left.

## Remaining work

### Step B: Feature pages, screens built from instances

**Feature-page scripts:** use `figma-screen-prelude.js` via `assemble-screen.sh` (see the session 5 summary). Do not use `figma-prelude.js` on feature pages: it switches to the DS page.

Phone frame recipe:

- Frame **393×852** (fixed, intended), fill none, clips content, vertical auto layout, item spacing 0. Children in order: **Status Bar** → "Screen" content frame (vertical auto layout, FILL width, FILL height, clip) → **Bottom Nav** (when the screen has one). Bottom Nav must not be clipped at its top: keep the pot visible (it overlaps the content; put the content frame first and the nav last; if the pot is clipped, set the phone frame's `clipsContent=false` and use a rounded mask frame instead, or accept clipping only if the screenshot looks right).
- Absolutely positioned (layoutPositioning ABSOLUTE): **Paper Background** at 0,0 behind everything (insert at index 0, STRETCH constraints); **Margin Line** at x=64 from the title top (y ≈ status bar 50 + top bar ~52 + 22) to the bottom; **Home Indicator** centered at y=839. HTML: `.sheet>.margin{top:22px}` relative to the sheet start, which sits under the top bar.
- Screen content top-down: **Top Bar** (Brand / Back / Close) → sheet column (vertical, FILL) with **Page Title** and the body blocks. Most blocks carry their own 78 left inset. Day rows and other 377-wide rows go into a container with right padding 16 and are set to FILL.
- Overlays: a full-frame absolutely positioned **Scrim** frame (`color/bg/scrim` fill) holding either a bottom-aligned **Bottom Sheet** (built per screen: vertical frame, `color/bg/paper` fill, top corners `radius/sheet`, Shadow/Sheet, padding 10 0 34, Sheet Header first, then content with 22 side padding) or a centered **Dialog** (scrim padding 24).
- **Toast**: absolute, x=16, bottom 100 (y = 852−100−height).
- Name frames `<id> <title>` (for example `2.1 Ez a hét`). Lay screens out in a row, 80px apart, with a caption text under each (id, title and note from the `add(...)` call, Body/Small muted, 393 wide). Captions are documentation, not components.
- Screen data: `WEEK`, `PAST`, `SHOP`, `RECIPES`, `COVER` (HTML lines 496–524). Composition: `plannerBody` 548, `shopBody` 557, `loginBody` 604, `recipeList` 664, `recipeDetail` 666, `recipeForm` 676, `profileBody` 709, `notifBody` 723; the `body:` / `overlay:` / `toast:` keys of each `add(...)` (lines 613–757).
- Set instance text through component properties with `setP(inst,{Prop:value})`. TEXT property defaults override all variants (gotcha 1), so always set the text explicitly.
- Use one `use_figma` call per page. Split a page into two or three calls (for example 2.1–2.5 and 2.6–2.9) if the script gets long or slow. Keep calls sequential. Return the created frame ids and add them to the ledger under a new `screens` key.
- **Dark mode:** after a page's light row passes review, clone each screen into a second row below and call `frame.setExplicitVariableModeForCollection(<Color collection object>, '3:2')`. Load fonts first.
- Suggested order: 2 · Tervező → 3 · Recept hozzárendelése → 5 · Bevásárlás → 4 · Receptek → 6 · Profil és háztartás → 7 · Értesítések → 1 · Bejelentkezés (login uses a custom hero layout; screen 6.5 is a full-screen camera view with no paper; 7.5 is a lock screen with the Push Notification and On-photo status bar).

### Step C: QA (stop once this passes)

- One screenshot per page. Check for clipped text, overlaps, wrong variants, placeholder or default text and wrong fonts.
- Spot-check that instances link to DS components and that paints are bound to variables (no raw hex except the intended ones: Dynamic Island black, QR paper-cut corners).
- Check the Dark-mode clones, the paper grid in particular.
- Remove temporary nodes (`tmp …` frames). None are left from session 4.

## Gotchas (read before writing scripts)

1. **TEXT property defaults override the text in every variant.** Always set text properties on the instance with `setP()`.
2. **Range text decoration syncs across every node linked to the same TEXT property** (session 4 root cause of the underline bug). Never use text decoration to differentiate variants that share a TEXT property; use a separate bound rectangle.
3. **`findOne` by name returns the first match depth-first, and a frame wins over its child.** Give layers unique names and filter by type.
4. **A script that throws leaves nothing behind.** The retry is safe; still check the section or page is empty before re-creating.
5. Use `setTextStyleIdAsync` and `setEffectStyleIdAsync`; the sync setters are read-only here.
6. **Rotation sign:** Figma positive = counter-clockwise, so CSS `rotate(-1.2deg)` = Figma `rotation = 1.2`.
7. Icon colors per context are instance overrides via `tint()`. Re-tint after an INSTANCE_SWAP.
8. `strokeTopWeight=0` must be assigned raw; `bind(n,'x',0)` would bind to `space/0`.
9. Intentional minor deviations: field corner 10/13/10/12; Stepper value Display/Note 21; Continued rows Body/Regular; Toast corners use the hand set 12/14/12/15 (CSS 14/16/14/15); Dialog bottom-left 22 (CSS 24); Loading caption Label/Chip 13.5 (CSS 14.5); Time Wheel faded ends use Display/Section 17 (CSS 18) and the selected value Display/Hero 32 (CSS 34).
10. Recheck on paper: the Day Row "Just Added" highlight rectangle can read like a strike-through on dark backgrounds.
11. Text decoration lives on text ranges: use `setRangeTextDecoration*` and `getStyledTextSegments`.
12. Descendants of a hidden nested instance may not be returned by `findAll`.
13. `textDecorationStyle='WAVY'` renders as a dotted wave in screenshots; acceptable.
14. `isExposedInstance = true` on nested instances lets screens set their properties from the parent (Toggle in List Row, Avatar in Member and Profile Card, Buttons in Dashed Box, Empty State, Dialog, Link Card, the Top Bar Action).
15. **Stale bound paints (session 4):** a paint bound with `setBoundVariableForPaint` on a black base color sometimes kept rendering black (the stored color is not re-resolved), mostly on overrides inside main components. The prelude's `paint()` now uses the resolved Light value as the base. Dark mode still resolves through the binding (verified). If something renders black, re-bind it with the resolved base color.
16. **Don't re-tint a Decor or icon to the color its main component already has.** The redundant override rendered black (Nav Underline). Use `instance.resetOverrides()` to fix.
17. **After swapping a nested instance its layer name can change.** Find it by type (`i.children.find(n=>n.type==='INSTANCE')`), not by name.
18. Components created in the same script are not in `CM` (it is built at the top). Add them yourself: `CM['Nav Item']=set`.
19. `resize()` on an auto layout frame resets both axes to FIXED; set `layoutSizingVertical='HUG'` again afterwards when the height should hug.
20. `curl` downloads of `get_screenshot` URLs are denied; use `node.screenshot()` inside `use_figma`, or `get_screenshot` with `enableBase64Response: true` (works for whole pages, session 7).
21. **Swapping a filled (multicolor or brand) icon into a Button keeps the slot's old fill overrides** (session 7). `btn(...,'google')` rendered the G in ink and the Apple logo ink on black. `swapIcon` only re-tints stroke icons. After swapping to a filled icon call `icon.resetOverrides()`, then tint it to the button label's bound color when it should follow the label (Apple).
22. **An empty auto layout frame does not shrink to its padding** (it stays about 100 tall). Never use an empty frame as a spacer; put the token-bound top padding on the next real container (`listBox(parent,name,top)`, `gap()` around content).
23. In one `use_figma` call, several `node.screenshot()` calls on small nodes sometimes return only the last image. Screenshot whole frames, or one node per call, when every image matters. (Session 9 pattern that worked: clone the frames into a temporary horizontal auto layout frame `tmp shot`, screenshot it once, remove it.)
24. **Cloning a variant inside a component set drops `componentPropertyReferences`** on its layers (the Label / Title / Time links). After `variant.clone()`, copy the references from the source variant layer by layer (`node.componentPropertyReferences = {...}`), or instances show the default text.
25. **Switching a parent instance's variant invalidates nested instance ids** collected earlier with `findAll` (`The node with id "I…;…" does not exist`). Filter the list to the instances you change, check `node.removed`, and wrap `mainComponent` reads in try/catch.
26. A layer that was cloned out of a horizontal parent keeps `layoutGrow = 1`; in a vertical parent that makes it fill the height (the first Nav Rail draft spread its items over 780px). Reset `layoutGrow = 0` after moving layers between axes.

## Out of scope so far (mention to the user, don't build unless asked)

- The HTML "Alapelemek" sample cards (they only repeat components that already have their own DS section).
- Code Connect.

## Continuation prompt for a new session

> Continue the Csuporka Figma work. Read `docs/design/figma-handoff.md` (start with "Session 10" and "Session 9") and `docs/design/figma-build-state.json`. Load the figma-use and figma-generate-design skills. In file `ZB9EzZ2wRAPHZXDgsdxIOK` the Design System (with a foundations documentation section) and all seven feature pages are built and QA'd in three sizes (393 phone, 360 small phone, 820 tablet), light + dark. Pick up only what the user asks for next (for example Code Connect, once there is app code). Keep `figma-build-state.json` updated after every write.
