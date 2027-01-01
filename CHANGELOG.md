# Changelog

All notable changes to Pedeef are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com).

## v26.1.1

A polish pass on the Signal Studio design, verified on a phone emulator in light and dark mode.

### Fixed

- **Scheme picker layout:** the three scheme previews and their labels now render in equal columns. The selected label uses the accent, and long names can no longer collapse into one letter per line.
- **Animation setting:** the Follow system, Reduced and Full options are wrapping pills, so Follow system never breaks onto two lines inside a segmented row.
- **Tool action row:** Save as default, Save workflow and History wrap onto multiple lines with their full labels instead of truncating to Save wor... on narrow screens.

### Improvements

- **One chip style:** Home section filters, Files smart filters, settings motion and section chips share the new `PedeefChip`: fully round, white when idle, solid indigo when selected.
- **Welcome screen:** the duplicated giant wordmark is replaced by a composed document emblem with privacy and tools badges, and the language and navigation controls are full pills.
- **Wordmark color:** the app name uses ink in the masthead, settings card, lock screen and storage gate, so the accent stays on actions and the welcome hero.
- **Search fields:** Files and Settings search now match the Home pill search with a white surface fill.
- **Settings scroll:** the last settings group clears the dock with bottom spacing.

### Install / Update

Download the APK from the release assets and install it over v26.1.0. Your files and settings are kept.

## v26.1.0

A new generation for Pedeef: Signal Studio. A cool porcelain desk, deep ink text, one signal indigo accent with an amber counterpoint, expressive rounded shapes, and spring motion you can feel.

### New features

- **Signal Studio palette:** the warm paper ground is gone. Light mode is porcelain `#EEF0F6` with white sheets and ink `#141826` text; dark mode is a deep ink studio `#0D1017`. The default scheme is now Signal (indigo), joined by Berry and Lagoon. Saved scheme choices keep working.
- **Floating ink dock:** the three main destinations sit on one dark pill surface with a solid primary pill behind the active icon, a springy selection motion, and a short haptic tick on switch. Wide screens keep a rail with the brand mark in a tonal squircle.
- **Expressive shapes:** cards grew to generous squircle corners, primary buttons and the search field are full pills, chips are fully round, and the scan hero carries the one deliberate asymmetry (tight leading corners, soft trailing pair). Pushed screens get a circular back chip in the top bar.
- **Geometric wordmark:** the handwritten face is retired. The app name is now set tight in Poppins SemiBold everywhere it stands alone (Home masthead, onboarding, lock screen, storage gate, Settings).
- **Animated scheme picker:** picking a scheme in Settings lifts the card, darkens its outline and pops the check in with one spring.
- **Home masthead:** brand mark in a tonal squircle tile, greeting at reading size, pill search, scan hero, quick actions, continue reading, recent files and the tool grid share one clearer hierarchy.
- **New onboarding and lock screen:** parallax pages with animated dots, and a lock screen that shakes on a wrong PIN.
- **Hero transition:** a tool icon travels from its Home card into the tool screen header.

### Improvements

- **Design tokens:** rebuilt Signal, Berry and Lagoon schemes with full surface roles, a shape scale, tuned typography and spring motion tokens. Every text pair passes WCAG AA in light and dark.
- **Shared kit:** cards, list rows with tinted squircle icon tiles, pill buttons, page strip, option chips, empty states, dialogs and top bars are rebuilt once in `ui/kit` and reused everywhere.
- **Motion:** a press now squashes with a spring and bounces back, chips and indicators overshoot slightly on select, tab changes settle in place, and every duration still follows the system animation setting and the in-app reduced motion choice.
- **Tool screen:** the wizard steps became a connected step trail, and the primary action sits on a quiet bar.
- **Files screen:** secondary actions moved into one overflow menu, so the top bar is no longer a wall of icons.
- **Viewer:** the bottom page bar shows reading progress and opens the thumbnails on tap, and the search field matches the rest of the app.
- **Organize Pages:** tap a page to select it, then move, rotate, remove or restore it from one action bar. Tiles animate when they reorder, and the four squeezed buttons per tile are gone.
- **Batch:** live progress in a card with a stop action, and the finished report in its own card.
- **Compare:** each column is labelled with its file name.
- **Fill & Sign:** the action buttons wrap instead of overflowing on narrow screens, each placed item is a card with its own controls, and the color control only appears for text.
- **Workflow:** each step is a collapsible card with a summary of its condition and repeat count.
- **Page strip:** one shared page selector in Crop, Redact and Fill & Sign, with a dot for pages that already carry marks.
- **Scan:** the capture form is a hero card plus a grouped option list instead of loose buttons.
- **Files preview:** the preview sheet scrolls, shows the page in a card, and the open action is the shared button.
- **Wide screens:** the navigation rail carries the brand mark and the same tonal indicator as the dock, and the tool grid fits more columns on a tablet instead of stretching the phone layout.
- **Widget and launch:** the home screen widget and the window background follow the studio ground in both modes.
- **System bars:** status and navigation icons follow the app's resolved theme, not the OS theme.
- **Accessibility:** the new palette passes WCAG AA contrast in light and dark, and touch targets stay at 48 dp.

### Install / Update

Download the APK from the release assets and install it over the previous version. Your files and settings are kept.

## v26.0.0

Audit hardening: redaction output is rebuilt, and several P1/P2 findings are fixed.

### Improvements

- **Redaction:** redacted pages are replaced in a brand new PDF document, kept pages are imported, and nothing from the old catalog, Info or XMP is carried over. Resource entries a kept page does not use are pruned, and annotation back-pointers are stripped, so redacted content cannot stay reachable as orphan objects.
- **Lock:** the PIN must be entered to turn the app lock off, a new PIN is asked twice, the lockout escalates and is not fooled by a clock change or a reboot, and a lockout is reported as such.
- **Android 7:** the lock falls back to PBKDF2-HMAC-SHA1 where SHA256 is not in the platform.
- **Shared files:** an unreadable shared file now shows a message instead of failing silently, and the document name is the provider display name.
- **Batch:** owner-password PDFs are unlocked like in the tool picker.
- **Remove JavaScript:** only script-bearing actions are removed, including `javascript:` URI actions and XFA packets, while ordinary links survive.
- **Recent files:** the newest entries are kept while walking the tree.
- **Launch:** the window background follows the chosen theme, so a dark theme does not flash white.
- **CI:** actions are pinned to commit SHAs.

### Bug Fixes

- **Pattern tools:** a pathological regular expression is stopped by a deadline instead of hanging.
- **Redaction resources:** a shared resource dictionary can no longer keep an image used only by a redacted page.

## v25.0.1

Hotfix for redaction and printing, from the December audit.

> [!IMPORTANT]
> Redactions made with Redact Phrase, Redact Pattern, Redact Emails or Redact Phones in an earlier version may not have covered the text. Open the original file and redact it again with this version.

### Bug Fixes

- **Redaction boxes:** the box now covers the letters above the baseline instead of starting at it. Viewer search highlights, phrase highlighting, underline and strike use the same corrected box.
- **Phrases across words:** a phrase split over several words or lines is matched over the whole line, not one word chunk at a time.
- **No silent partial redaction:** if a matched page cannot be marked, the tool stops with the page numbers instead of reporting success.
- **Redaction padding:** boxes are padded by two points, so italic or antialiased edges cannot peek out.
- **Printing:** the temporary file is no longer deleted after the first write, so changing the page range or paper size and printing again works. It is still removed when the print job finishes, and if the job cannot be started.
- **Startup cache:** the temporary-file sweep runs once per process on an app-lifetime scope, so a rotation can no longer cancel it or delete a render session in use.

## v25.0.0

Micro-motion: the interface answers with small, purposeful movement.

### Improvements

- **Tool cascade:** the first tool cards fade and lift in, 20 ms apart, once per screen.
- **Result pop:** the check on a finished run springs in, and again for every new run.
- **Haptics:** a short vibration confirms a successful save and a finished batch.

### Bug Fixes

- **Reduced motion:** the result pop and the cascade are skipped when animations are off.
- **Cancelled batch:** stopping a batch no longer buzzes like a finished one.

## v24.0.0

A consistent motion language for every screen change.

### Improvements

- **Route transitions:** opening a tool, the viewer, compare or the scanner now uses a Material shared-axis style transition: the new screen fades in with a short slide and decelerates, the old one accelerates out, and Back reverses the direction.
- **RTL aware:** the slide follows the layout direction, so right-to-left locales enter and leave on the correct side.
- **Reduced motion:** durations come from MotionSpec, so the system animation scale and the in-app Reduced setting still turn it off.

### Bug Fixes

- **Navigation bar:** it stays visible while the shell fades out during a transition instead of reflowing the content.
- **Pop transitions:** the returning screen is no longer hidden under a faster incoming fade.

## v23.0.0

Adapts the shell to large screens and tightens contrast.

### Improvements

- **Navigation rail:** from 600 dp up (tablets, foldables, split screen) the bottom bar becomes a Material navigation rail with the same destinations. The bars are also hidden during onboarding.
- **Hero contrast:** the scanner banner text uses full on-primary instead of low alpha.
- **Custom accent:** the text on a custom accent color is now chosen from its luminance, so a light accent gets dark text.

### Bug Fixes

- **Shell state:** the layout decision no longer disposes the screen content when the window crosses the breakpoint, so open dialogs, filters and a running batch survive a resize.
- **Breakpoint width:** the decision uses the window width before system insets, so a display cutout cannot force the phone layout on a tablet.

## v22.0.0

A design polish pass: clearer surfaces, compliant touch targets and honest color roles.

### Improvements

- **Touch targets:** the pin on compact tool cards keeps a full 48 dp target, laid over the header so the icon stays round.
- **Swipe surfaces:** a swipe in Files shows the star or delete on the matching container color, readable in every theme.
- **Navigation:** the Home destination is labelled Home or Beranda instead of the brand name.
- **Color roles:** the scanner banner uses the primary role directly, so dynamic color and dark themes stay correct.
- **Step hint:** the pick label matches the tool's real input type.

### Bug Fixes

- **Compact cards:** the pin no longer squeezes the tool icon at three columns on narrow screens.

## v21.0.0

Edit a document from the viewer.

### New features

- **Fill form.** The viewer lists the form fields of a PDF, you edit the values, and the document reloads on the same page with the changes applied.
- **Add note.** Place a short sticky note on the current page without leaving the viewer.

### Improvements

- **Honest state:** an in-viewer edit is kept in the open tab and marked unsaved, so Save to files is one tap away. The message says Edited, not Saved.
- **Bounded fields:** at most 200 terminal fields with capped name and value length in a lazy list; control characters are stripped and read-only or password fields are skipped.
- **Only what changed:** applying the form sends only the fields you edited, and appearances are regenerated.

## v20.0.0

More feedback, motion and smoothness.

### New features

- **Pull to refresh.** Pull down in Files to re-read the folder, even when it is empty.

### Improvements

- **Press feedback.** Tool cards shrink slightly while pressed.
- **Section icons.** The Home filter chips show their section icon.
- **Loading skeleton.** A page that is still rendering shows a soft pulse instead of a spinner.
- **Animated lists.** Rows settle into place in the viewer and in Files.

### Bug Fixes

- **Refresh indicator:** it always stops when the reload finishes.
- **Battery:** the loading pulse stops as soon as the page is rendered.
- **Accessibility:** the loading placeholder is announced to TalkBack.

## v19.0.0

Keep working where you left off: recent folders, a greeting and a list layout.

### New features

- **Recent folders.** Folders you open in Files appear as chips on Home; one tap returns there. The list can be cleared in one tap.
- **Tool list layout.** Choose grid or list in Settings; the list shows one wide row per tool.

### Improvements

- **Greeting.** Home greets you by time of day.
- **Folder safety.** A folder that no longer exists is dropped with a message instead of silently opening the root.

### Bug Fixes

- **Home chips:** they hide while you search, and the column toggle hides in list mode.
- **Folder jump:** it survives rotation, and recent folders are written under a lock.
- **Containment:** the folder check is separator-aware, so a sibling folder with a similar name is rejected.

## v18.0.0

Polishes the first run and the visual identity.

### New features

- **Three-step onboarding.** Welcome and language, what the app does, then privacy. A Try a sample PDF button generates a sample on device and opens it in the viewer.

### Improvements

- **Empty states.** Files and search results show a drawn illustration with a clear title instead of a bare line.
- **Theme previews.** Settings shows a tiny app preview for each scheme instead of a color dot.
- **Grid density.** A Home button switches between two and three columns and remembers the choice.

### Bug Fixes

- **Onboarding layout:** every step scrolls, and system back goes one step back instead of leaving.
- **Home copy:** the no-match state no longer shows the Files empty-state text.
- **Narrow screens:** theme cards share the row width, and compact tool cards keep a circular icon.

## v17.0.0

Makes the Files list feel native with swipe actions.

### New features

- **Swipe actions.** Swipe a file right to star or unstar it, or left to delete it. Delete still asks first and still offers Undo.

### Improvements

- **Clear rules:** swipe is off for folders and while selecting several files, and a short vibration confirms each action.
- **Safe writes:** starred paths are written under one lock, so two quick actions cannot lose a star.

## v16.0.0

Adds a side by side compare view and small native touches.

### New features

- **Compare side by side.** Select exactly two files in Files and open them next to each other: page N of both documents in one scrolling row, so the columns always stay in sync.

### Improvements

- **Haptics.** A short vibration confirms a delete and a finished tool run.
- **Memory:** the compare view uses one render session per document with a halved bitmap budget each, and the pair is capped at 64 MB and cleared on exit.

## v15.0.0

Storage access is now required: Pedeef asks for it right after the welcome screen.

### Improvements

- **Blocking storage gate.** A clear screen explains why access is needed, offers the system grant, a retry and a shortcut to app settings.
- **No fallback.** The Files tab no longer offers "use app storage instead"; documents always go to Download/Pedeef.
- **Stable gate.** It is drawn over the app, so navigation state survives a revoke and regrant.

### Compatibility

- **Android 10:** it uses app storage, since it has no direct-storage grant with a modern target SDK.

### Bug Fixes

- **Settings intent:** it is guarded and falls back to the global all-files screen and app settings.
- **Permanent denial:** the gate can always reach app settings, so the permission can still be granted after "don't ask again".

## v14.0.0

Polish release from a fourth deep audit. No new tools; the catalog stays at 217.

### Improvements

- **Stability:** Organize Pages no longer crashes on open, and a failed page render shows a message instead of a spinner.
- **Tool results:** they open in the viewer as unsaved, so Save to files is offered and no reading position is written for a document without a file.
- **Memory:** Images to PDF decodes, embeds and frees one image at a time.
- **Privacy:** presets never store passwords, and old presets, defaults and backups are cleaned when read.
- **Tabs:** pages are saved into the tab that owned them, the memory budget follows the device heap, tabs are cleared when a shortcut leaves the viewer, and copy or speak requests cannot cross-fire.
- **Files:** long press starts a multi selection, and stars or index entries are only dropped when the delete really happened.
- **Printing:** the document is streamed to the print service instead of copied into memory.
- **Android 10:** storage falls back to app-private files, since scoped storage gives no direct access there.
- **Backup:** restore accepts files from newer versions, and export reports a failure instead of claiming success.

### Bug fixes

- **Engine:** orientation split, the alternate merge leak, page to image aspect ratio and the embedded page BBox are corrected.
- **Batch:** skip processed keys on the full path, not just the file name.
- **Recycle bin:** a failed delete no longer reports success, removes metadata for a file that is still there, or discards the only recoverable copy.
- **Fill and Sign:** the signature pad saves off the main thread, cannot place a stale image, and never deletes a saved signature.
- **Viewer:** copy and speak track their own page, and a tab switch marks the right tab as saved.

## v13.0.0

Flow release: document tabs, searchable settings, a home screen widget and a handoff to page editing.

### New features

- **Document tabs.** Keep up to four documents open in the viewer, switch with the chip strip, close a tab, or open another PDF from the menu. Each tab remembers its last page.
- **Searchable settings.** Type what you are looking for and the screen jumps to the matching section.
- **Home screen widget.** Lists your three most recent PDFs and opens each one in the viewer, in the language you chose in the app.
- **Edit pages from the viewer.** The viewer menu hands the open document to the Organize Pages tool.

### Improvements

- **Tab memory:** tabs share a 256 MB budget and the oldest is evicted, so several large PDFs cannot exhaust memory.
- **Privacy:** tab contents are dropped when the viewer closes or the app locks, and the widget hides file names while the app lock is on.

## v12.0.0

Major release: 30 more PDF tools, a document info sheet, reading background themes and a sticky run bar.

### New features

- **30 new tools.** Page text, image stamp on one page, annotation author and move, accessibility check, page to image, rotate to portrait, header and footer removal, colored page report, thumbnail ZIP, merge with bookmarks, bookmark section extraction, depth report, flatten and search, metadata JSON in and out, title from file name, metadata compare, document date, image grids and side by side pages, image to page, ZIP images to chapters, print preparation, registration marks, trim box, card imposition and image watermark. The catalog now has 217 tools.
- **Document info.** A sheet in the viewer with pages, size, title, author, producer and encryption.
- **Reading background.** White, paper or dark behind the pages, chosen in Settings.

### Improvements

- **Sticky run bar.** The primary action stays reachable while options scroll.
- **Step hints.** Complex tools show where you are: pick, adjust, result.

### Bug fixes

- **Bookmark writes:** added titles are sanitized, so a title cannot inject extra bookmarks.
- **Chapter ZIP:** images are embedded one at a time, so a ZIP of many images cannot exhaust memory.
- **Metadata import:** values are capped and dates must be a real calendar date.

## v11.0.0

Bug-fix release from a two-front hunt across the engine and the UI. No new tools.

### Improvements

- **Redaction and markup:** phrase redaction fails instead of saving an unchanged PDF, regex redaction maps rotated pages correctly, and underline or strike never draw without a box.
- **Bookmarks:** "add bookmark" tools append to the existing outline, and nested outlines are read fully.
- **Engine:** headers are drawn at the top, small encrypted files are detected, AutoTrim and long-image tools cap the long side before allocating, attachments are read with a budget and report skips, saving is atomic and serialized, and image stamps, watermarks and Bates numbers are rotation-correct.
- **Data:** every local JSON store writes atomically, tag and bookmark maps are capped, and pins survive a failed rename.
- **UI:** redaction drag keeps earlier boxes, a new document resets the viewer, launch intents are consumed once, the tag filter has a clear chip, the lock screen has a busy state, and file dialogs load data off the main thread.

### Bug fixes

- **Remove JavaScript:** page-level, field-level and bookmark scripts are removed too.
- **Remove signature:** form fields and /Perms are cleared, so the signature no longer survives.
- **Rotation:** the 180-degree mapping is corrected, so headers, stamps, numbers and highlights land on the right spot.
- **Secure window:** the recents thumbnail and screenshots are blocked while the app lock is on.
- **Search:** the Files query is debounced, and a merge with unknown file names reports them instead of dropping files.

## v10.1.0

Third audit round: correctness fixes, smoother rendering and fewer main-thread stalls, with no new tools.

### Improvements

- **Search index:** many documents are indexed with one read and one write, entries for deleted files are removed, and hits never show deleted text.
- **Viewer:** internal page links are listed with web links, failed page renders show a message, and reading positions go through one writer.
- **Files:** folder rows show the real file count, Select all follows the visible list, and batch rename keeps extensions, follows the visible order and reports failures.
- **Android 10:** storage falls back to app-private files, since scoped storage has no direct grant.
- **Main thread:** settings writes, tag, preset, history and batch loads, and dialog data moved off the main thread.

### Bug fixes

- **Rotated pages:** regex redaction boxes and underline/strike lines are mapped correctly.
- **Page geometry:** embedded page BBox matches the translated content, crop boxes grow per axis, and orientation split respects rotation.
- **Page order:** replacement pages are consumed in selection order.
- **Exports:** JPEG export is capped and says when pages were skipped, and annotation CSV is formula-safe.
- **Settings:** writes are serialized, so overlapping saves cannot corrupt the file.
- **Speech:** a failed speech engine no longer leaves the speak button stuck.

## v10.0.0

Major release: 31 more PDF tools, search inside documents, a reading list and a signature manager.

### New features

- **31 new tools.** Form field report, fill from JSON, flatten and remove forms, annotation export, import, flatten and remove by type, signature info and flatten, document language, viewer preferences, initial view, PDF version, thumbnail removal, share optimization, media and crop box, bleed marks, mirrored margins, page ratio report, bookmarks from search, bookmark JSON export and import, CSV, JSON and Markdown to PDF, word frequency, page checksums and font embed report. The catalog now has 187 tools.
- **Search inside documents.** A local text index lets Files find a phrase across your PDFs and jump to the page.
- **Reading list.** Queue documents from Files and continue them from Home.
- **Signature manager.** Save several named signatures and pick one in Fill and Sign.
- **Recent results.** Home shows the last tool results and reopens them.
- **Home personalization.** Choose two or three grid columns and hide sections you do not use.
- **Coach tip.** A one-time hint that can be dismissed.

### Improvements

- **Viewer:** opens at a requested page and saves the position when you leave.
- **Rendering:** page text and search reuse the open render session, and adjacent pages are prefetched.
- **Memory:** the render cache follows the device memory class.
- **Stores:** every local JSON store writes atomically.

### Bug Fixes

- **Flatten:** annotations that cannot be drawn are kept, not silently deleted.
- **Bleed marks:** marks grow outward from the trim and the page boxes stay consistent.
- **Bookmarks import:** malformed rows are skipped instead of failing the whole import.
- **Reading list:** the newest items are kept when the list is full.
- **CSV tables:** rendered with a monospaced font so columns stay aligned.
- **Forms:** checkbox values such as Yes are honored, and only fields that were really set count as applied.

## v9.0.0

Deep audit release two: existing features are deepened and every local store is now crash safe.

### New features

- **Continue reading.** Home shows the last document and reopens it at the page where you stopped.
- **Viewer match list.** See every search match and jump to it.
- **File preview.** Preview the first page of a PDF from Files before opening it.
- **Inline validation.** Bad numbers and invalid patterns are flagged under the options, and Run stays disabled until they are fixed.
- **Undo delete.** A Snackbar action restores the deleted files from the recycle bin into their original folders.
- **Tool info.** The info sheet now shows accepted input types and the minimum file count.

### Improvements

- **Crash-safe stores.** Every local JSON store (settings, tags, bookmarks, workflows, recipes, history) writes through a unique temp file and a rename.
- **Bounded memory.** Long image tools check the height before allocating and decode sampled; the scanner caps gallery memory by device class and frees bitmaps after use; ZIP to PDF caps decoded memory.
- **Viewer.** Spread pages share the width correctly, session stats count both pages, and the reading position is saved when you leave.
- **Batch.** Resume works after Stop, and the resume point is no longer cleared by a cancelled run.
- **Tags and bookmarks.** Maps are capped, the newest entries are kept, and tag colors repaint immediately.

### Bug fixes

- **Atomic writes:** a failed rename can no longer wipe a store, and overlapping writes are serialized.
- **Preview and undo:** a late preview read cannot swap files, and undo works from any screen.
- **Engine:** orientation split omits empty parts, blank insertion clamps, JSON escapes control characters, file filters keep the real extension, inserted pages survive OCR, and a failed TTS engine no longer hangs the speak button.

## v8.0.0

Deep audit and optimization release: the existing features get smoother, more correct and more integrated, with no new tools.

### Improvements

- **Viewer toolbox.** Select text from a page, open web links from a sheet, swipe between pages at fit zoom, rotate a single page, and see a snippet of the current search match.
- **Rendering.** The bitmap cache follows the device memory class, prefetching runs only while the page list is idle, and pages fade in as they arrive.
- **Home.** Pinned tools can be reordered, sections show their tool counts, quick actions follow real usage, and recent files are cached until files change.
- **Files and scanner.** Folder rows show the real file count, tag dots use their colors, and scan output is grouped by session.
- **Responsiveness.** Remaining small JSON reads moved off the main thread, and the speech button no longer hangs when the speech engine fails.
- **Supply chain.** CI verifies the gitleaks download checksum and the Gradle wrapper distribution is checksum pinned.
- **Honest naming.** Compression output is marked best effort when the requested size is not reached.

### Bug fixes

- **Swipe paging:** swiping reads the current scroll position, so it keeps moving forward instead of returning to page 2.
- **Recent files:** the cache respects the caller's limit and is not overwritten by a stale walk.
- **Pins:** writes are serialized and atomic, so quick edits cannot lose the newest order.
- **Viewer sheets:** link and text sheets reset between documents.
- **Links:** only http and https links are opened; other schemes are copied instead.
- **Text export:** unsupported characters are folded instead of crashing the tool.

## v7.1.0

Audit and polish release: smoother rendering, correct file metadata and fewer main-thread stalls.

### Improvements

- **Viewer rendering:** page text and search reuse the open render session instead of rewriting the PDF, and neighboring pages are prefetched into the cache.
- **Viewer controls:** per-page rotation in single and spread mode, night schedule override that cannot fight the saved setting, and reading position saved per page in spread mode.
- **Files:** folder rows show the real file count and size from one walk; tag dots use the stored tag colors; copy, print, storage, activity and sort profile actions are in place.
- **Reactive UI:** Home recent files and quick actions refresh when files or usage change, and pinned quick actions are ordered by real usage.
- **Tool screen:** live preview is bounded and hidden for tools that mark themselves no preview; empty results are an error instead of a fake success.
- **App lock:** unlock state survives rotation through a ViewModel while a fresh process still starts locked, and a restored lock flag without a PIN no longer locks the app out.
- **Input safety:** incoming files are capped at 200 MB, the update response at 64 KB, backup import reports truncation, and ZIP export is size capped.

### Bug fixes

- **Folder metadata:** the Files list no longer shows a folder's byte size as a file count.
- **Copy and rename:** a folder cannot be copied into itself, and recycle bin entries are never overwritten.
- **Engine:** text exports fold unsupported characters instead of crashing, replacement pages are consumed in order, and orientation split respects page rotation.
- **Scanner and export:** busy states always reset after an error.

## v7.0.0

Continuation release finishing the remaining workspace and viewer features.

### New features

- **Scanner.** Append scanned or imported pages to a chosen PDF and reorder gallery images before building a PDF.
- **Share sheet.** Single and multiple image shares are routed into the Images to PDF tool; incoming images append instead of replacing existing picks.
- **Viewer.** Temporary page rotation in 90 degree steps, a bookmark sheet with reorder and save, and saved bookmarks written back as a new PDF.
- **Tag colors.** Tags can be assigned colors in Files and are tinted in the dialog.

### Improvements

- **Append correctness:** OCR now runs on the merged document so appended pages are kept when make searchable is on.
- **Input safety:** scanner picks and incoming streams are capped at 200 MB; share handling supports ACTION_SEND_MULTIPLE.

### Bug fixes

- **Busy state:** scanner always resets after errors.
- **Bookmarks:** titles containing commas or semicolons no longer break the outline, and save only reports success when the file is written.

## v6.0.0

Major polish release: the existing workflow, batch and file tools are completed and hardened.

### New features

- **Full workflows.** Steps now have conditions and repeat counts, support variables in options, and can be saved and loaded directly from the editor.
- **Batch v3.** Resume from the last file, skip already processed inputs, undo the last batch into the recycle bin, and get per-file progress and richer CSV rows.
- **Files.** Restore all recycled files at once and see a storage breakdown of the whole file tree.

### Improvements

- **Incoming files.** VIEW and SEND URIs are scheme checked and capped at 200 MB.
- **Update check:** the GitHub response is capped at 64 KB.
- **Print:** temporary files use UUID names to avoid collisions.

### Bug fixes

- **Workflow conditions:** the size condition now matches its label and threshold unit.
- **Batch:** a normal run no longer inherits old resume state; skip processed now matches real output names.
- **State:** batch progress is posted to the main thread instead of being written from IO.
- **CSV:** all fields are escaped, and the incoming stream no longer silently truncates a large PDF.

## v5.0.0

Major release: 27 more PDF tools, saved batch recipes, a night schedule for the viewer and more native file controls.

### New features

- **27 new tools.** Page label sequences, version and rotation reports, annotation and link tools, XML, JSON and CSV exports, reading plans, text stats, image reports, contact sheet PDF, speech script and CSV driven merge tools. The catalog now has 156 tools.
- **Recipes and Batch v2.** Save a batch recipe with variable output names, stop a running batch, resume from the last folder and get per-file CSV rows.
- **Night schedule.** The viewer switches to inverted page colors during a chosen time range, with a manual override.
- **Tool screen.** Live preview of the first output, a tool info dialog and reset to defaults.
- **Files.** Copy to folder, print selected files, sort profiles and a local activity sheet.

### Improvements

- **Settings.** Auto lock timeout and night schedule controls.
- **Session stats.** The viewer tracks unique pages seen in the current session.
- **Strings.** The map-backed catalog gains 23 more EN/ID pairs.

### Bug fixes

- **String corruption:** twelve ellipsis characters were restored after mojibake.
- **CSV reports:** batch results are now written into `report.csv` instead of an empty header.
- **Night schedule:** the clock ticks while the viewer is open and the manual toggle overrides the schedule.
- **Tool outputs:** XML, JSON and CSV exports use their real extensions; reading plans and link tools handle edge cases.

## v4.0.0

Major release: 30 more PDF tools, a PIN lock, tagged workspace and more native controls, all on the device.

### New features

- **30 new tools.** Phrase and regex redaction, text replacement, link and attachment reports, email and phone extraction, reading time, contact sheet, ZIP to PDF, page filters and text layer checks. The catalog now has 129 tools.
- **PIN lock.** Optional local PIN with PBKDF2 salt, configurable auto lock and a lock screen.
- **Tags and saved searches.** Tag files, save a search with its filter, and filter by tag.
- **Storage breakdown and duplicate resolver.** See space by file type and resolve hash duplicates from a dialog.
- **Custom accent and reading mode.** Apply a custom hex accent color and choose continuous or one page reading.

### Improvements

- **Strings:** the catalog is now map backed, so growing the number of strings no longer hits the JVM method argument limit.
- **Activity log:** recent file actions are recorded locally and can be cleared.
- **Auto cleanup:** cache files older than the configured number of days are removed at startup.

### Bug fixes

- **Underline and strike:** draw with float RGB values instead of packed colors.
- **ZIP to PDF:** image extension matching now works on entry names.
- **Redaction:** regex boxes are limited to matching glyphs, and annotation cleanup keeps links and form widgets.
- **PIN:** PBKDF2 replaces a plain hash, and the lock cannot be bypassed after process death.

## v3.0.0

Major release: 24 more PDF tools, saved workflows, a smarter workspace and extra reader controls. All new work stays on the device.

### New features

- **24 new tools.** Text, HTML, Markdown and ZIP export, append images, merge page ranges, sort, rotate range, swap, split by orientation, outline tools, links, sticky notes, date stamp, cover page, signature tools, quick protection, checksum verification and duplicate file report.
- **Workflows.** Save a tool chain, reuse it later and keep per-tool defaults.
- **Operation history.** The last 20 runs are listed locally and can be repeated with the same options.
- **Smart workspace.** Recent, Starred, Large, PDF and Images filters, a recycle bin with restore, batch rename and ZIP export of a selection.
- **Reader extras.** Reading bookmarks, text view and backup export and import for settings, presets and workflows.

### Improvements

- **Tool catalog:** 99 tools, one icon per tool, catalog and string tests updated; the suite is now 63 tests.
- **Settings:** animation, text size and page gesture controls.
- **Data migration:** old settings JSON still loads with the new fields.

### Bug fixes

- **Page tools:** cover pages and orientation splits preserve page content instead of creating blank pages.
- **Signatures:** signature fields are detected through their form field type, not only annotation subtype.
- **Recycle bin:** trash works across public and private storage and supports folders.

## v2.2.0

Performance release: existing features now share one PDF renderer, cache rendered pages and avoid repeated disk work.

### Improvements

- **Viewer:** one temp file and one `PdfRenderer` per document instead of one per page, with a bounded bitmap cache and serialized rendering.
- **Render sizes:** pages render at the actual viewport size and zoom instead of a fixed 1200 px; thumbnails render at 120 px with a lighter color format.
- **Editors:** Organize, Redact, Fill and Crop share one render session, so browsing pages no longer rewrites the whole PDF.
- **Files:** folder counts are computed once instead of twice, and deleting files cleans starred paths without walking the whole tree.
- **Reading position:** the JSON is parsed once and read off the main thread.
- **Tests:** pure render sizing math is covered by JVM tests; the suite is now 60 tests.

### Bug fixes

- **Large PDFs:** opening a document no longer copies the whole file on the main thread.
- **Renderer cleanup:** sessions close safely after in-flight renders finish, and a cancelled open no longer leaks a temp file.
- **Folder deletion:** starred files inside a deleted folder are removed as well.

## v2.1.0

Design and usability release: shared motion tokens, clearer tool icons, calmer viewer controls and faster feedback across every screen.

### Improvements

- **Design system:** one spacing and radius scale, one motion vocabulary that follows the system animation setting, and a handwriting wordmark for the app name.
- **Tool icons:** all 75 tools have a distinct icon, guarded by a unit test.
- **Home:** clear search button, offline badge, icon quick actions, recent-file skeleton and a fixed date separator on the recent card.
- **Viewer:** secondary actions moved to an overflow menu, controls that hide while reading and return on tap, animated page indicator, two-page label and a bookmarks bottom sheet.
- **Screens:** section breadcrumb in tools, path breadcrumb in Files, bottom sheets for privacy and licenses, progress feedback in Batch and Scanner, and Snackbar confirmations instead of inline text.
- **Navigation:** saved tab position, predictive back on Android 13 and direction-aware screen transitions.

### Bug fixes

- **Viewer spread:** page arrows stop at the last pair and no longer scroll past the document.
- **Batch:** the run button is disabled while a batch runs, so two runs cannot overlap.
- **Recent files:** the loading state clears even when the file scan fails.

## v2.0.0

Major release: 24 new PDF tools, presets and batch processing, a richer workspace, and a two-page viewer.

### New features

- **24 new tools.** Image stamp, highlight phrase, replace pages, overlay PDFs, booklet, poster tiles, insert blank pages, duplicate pages, page border, Bates numbering, text stamp, black and white, blank page report, extract comments, remove attachments, remove JavaScript, detailed protection, owner password unlock, PDF to long image, images to long image, text with page markers, checksum manifest, integrity check and sanitize everything.
- **Presets.** Save a tool configuration with a name and load it later from the same tool screen.
- **Batch runner.** Choose a preset and run it on up to 100 PDFs in the file tree. Results go to a timestamped folder with a text report.
- **Files workspace.** Multi-select files for bulk delete, star important files, and choose all.
- **Search history.** Recent phrases appear as chips on Home and can be cleared.
- **Quick actions.** Batch runner and the four most used pinned tools appear above the tool grid.
- **Viewer Pro basics.** Two-page book mode and a full thumbnail grid, alongside the existing strip and strip zoom.
- **Input.Any.** Tools can now accept mixed PDF and image files in one picker.

### Improvements

- **Tool catalog:** 75 tools, catalog test and README EN/ID updated; unit suite is now 54 tests.
- **Engine reuse:** page placement, form embedding and cleanup operations share the same internal helpers as the older tools.
- **Spec and review:** every new tool follows the same English first, Indonesian translation pattern.

### Bug fixes

- **No known regression at release.** New code passed 54 unit tests and lint before CI.

## v1.23.0

Split at Blank Pages and Keep Odd/Even Pages, plus a fifteenth audit round.

### New features

- **Split at Blank Pages.** Detects fully blank separator pages in a scan and splits the PDF into parts, dropping the separators. Capped at 500 analyzed pages.
- **Keep Odd/Even Pages.** Keeps only odd- or even-numbered pages, for the front or back of duplex scans.

### Improvements

- **Tool catalog:** 51 tools; catalog test and README EN/ID updated.

### Bug fixes

- **Page numbers and markers on 180-degree pages (High).** `unrotate(180)` did not flip y, so page numbers, header/footer and crop placement landed on the wrong edge. Corrected, with the unit-test expectation updated.
- **Archive XMP packet (Medium).** Uses a spec-conformant empty `begin` attribute and declares PDF/A-2b (matching PDF 1.7) instead of the contradictory PDF/A-1b + 1.7 combination.
- **Read Aloud double-start (Medium).** The speak effect no longer writes one of its own effect keys, preventing a second flush/restart of the same page.
- **Locked PDF on the UI thread (Medium).** Empty-password unlock attempts and password-dialog retries now run on a background dispatcher.
- **Recent file tap (Low).** Reading a recent PDF now happens off the main thread.
- **Scanner spinner (Low).** `finish()` owns the busy state; caller `finally` blocks no longer cancel it early.
- **Page size report (Low).** Rounds instead of truncating and skips invalid page dimensions.

## v1.22.0

Archive Copy and Page Size Report, plus a fourteenth audit round with High fixes for Trim Margins and text-page requests.

### New features

- **Archive Copy.** Writes a minimal PDF/A-1b XMP identification marker and sets PDF version 1.7. Full conformance is not validated (no font check), and the tool says so.
- **Page Size Report.** Lists every distinct page size in points, millimetres and inches.

### Improvements

- **Tool catalog:** 49 tools; catalog test and README EN/ID updated.

### Bug fixes

- **Trim Margins vertical crop inverted (High).** Pixel bounds are top-down while PDF form space is bottom-up; the crop window is now converted to bottom-up coordinates before placing the page form.
- **Trim Margins ignored page rotation (High).** The trimmed form is now placed with the rotation-aware helper; displayed crop bounds apply to the displayed page.
- **Copy/Read Aloud no-op on first tap (High).** Tokens are kept until text for the requested page is ready, instead of being consumed when `pageText` is temporarily null.
- **Stale page text on incoming PDF (Medium).** `pageText` and `pageTextIndex` are now keyed by payload version.
- **Header/footer on rotated pages (Medium).** Uses the same rotation-aware placement as page numbers.
- **Temp sweep.** Added `trim-` prefix so a force-stop during Trim Margins no longer leaves a plaintext PDF copy in cache.
- **Split Every N Pages** now names single-page parts `page-N` consistently.

## v1.21.0

Two page-layout tools (Split Every N Pages, Trim Margins), plus a thirteenth audit round with a High header/footer placement fix.

### New features

- **Split Every N Pages.** Split a PDF into consecutive parts with a fixed number of pages (1-500) each.
- **Trim Margins.** Detect non-white content bounds on each scanned page and crop uniform white margins automatically.

### Improvements

- **Tool catalog:** 47 tools; catalog test and README EN/ID updated.

### Bug fixes

- **Footer-only stamping invisible (High).** Footer placement used a relative offset from a non-existent header text matrix, putting it off-page. Both header and footer now use absolute text matrices, correct for non-zero mediaBox origins.
- **Footer x-position (Medium).** A shadowed variable made the footer inherit the header's x; each line is now centered independently, and text is truncated by measured width.
- **Clipboard/speak token traps (Medium).** Tokens are consumed even when text extraction yields null, so a later page change cannot silently copy or speak.
- **Stale document state (Medium).** Search results, highlights and page text are now keyed by payload version, so a PDF arriving while the viewer is open does not inherit the previous file's results.
- **TTS generation guard (Medium).** Late errors from a stopped/superseded speech run no longer end a new one.
- **Scanner save crash (Medium).** A failed save now shows a generic error instead of throwing in an unguarded coroutine.

## v1.20.0

Search in PDFs and Header & Footer, plus a twelfth audit round that fixes the remaining Read Aloud edge cases.

### New features

- **Search in PDFs.** New tool: search one or more PDFs for a phrase and get a plain-text report of matching page numbers per file.
- **Header & Footer.** New tool: stamp a short header and/or footer line on every page, centered, with standard font and text normalization.

### Improvements

- **Tool catalog:** 45 tools; catalog test and README EN/ID updated.

### Bug fixes

- **Read Aloud clipboard leak (Medium).** The copy effect kept its token and re-fired when read-aloud changed `pageText`, overwriting the clipboard. The token is now consumed after one copy.
- **Read Aloud spoke the previous page (Medium).** `pageText` is now cleared when the requested page changes, so old text is never spoken or copied.
- **Save button hidden for shared PDFs (Medium).** `persisted` was remembered without a version key; incoming non-persisted PDFs shown in an already-open viewer now correctly offer Save to files.
- **TTS queue failure (Medium).** An error on any chunk now ends speech instead of leaving the UI stuck in "Stop reading"; utterance IDs include a generation counter so late callbacks from a stopped run cannot end a new one.
- **Rename errors (Low).** Failed renames now show an error in the dialog instead of silently closing it.

## v1.19.0

Eleventh audit round: stabilizes Read Aloud and fixes incoming-payload delivery.

### Improvements

- **Status bar and accessibility** unchanged; 43 tools and 48 unit tests remain green.

### Bug fixes

- **Read Aloud truncated long pages (High).** Text-to-speech chunks were queued with `QUEUE_ADD` and the last chunk used `QUEUE_FLUSH`, clearing the earlier chunks. Now the first chunk flushes and the rest are added; completion fires only on the final utterance and is posted to the main thread for Compose state.
- **Read Aloud did not restart (High).** Tapping speak, stopping, then tapping speak again on the same page did not re-trigger speech. A request counter is now an effect key.
- **TTS engine discovery.** Added the `TTS_SERVICE` query to the manifest so Android 11+ devices can find the device's speech engine.
- **Pending TTS text truncated.** While the synthesizer initialized, only the first 3500 characters were saved; the whole page is now replayed through the chunking helper.
- **Read Aloud clobbered the clipboard.** The speaker path no longer writes to the clipboard or shows the "copied" toast; only the Copy button does.
- **Incoming payload delivery (Medium).** `ViewerPayload.version` and `ShortcutRoute.version` are now Compose-backed state, so a PDF or shortcut delivered while on `shell` navigates immediately, and the viewer re-reads the payload when a new document arrives while it is open.
- **TTS shutdown** now resets state and clears pending utterances.

## v1.18.0

Flatten Pages, read-aloud in the viewer, and a tenth audit round fixing attachment extraction and privacy cleanup.

### New features

- **Flatten Pages.** New tool: renders each page to an image so its appearance is frozen. Editable text, links, forms and annotations are no longer present; text is no longer selectable. Can also be used as a workflow step.
- **Read aloud.** The viewer has a speaker button that reads the current page with the device's text-to-speech engine; tap again to stop. Uses the same text extraction as the copy-page-text action.

### Improvements

- **Tool catalog:** 43 tools; catalog test and README EN/ID updated.

### Bug fixes

- **Attachments with Unicode names (Medium).** Extraction now falls back from `/EF /UF` to `/EF /F`, and uses the attachment's own displayed filename (not the numeric name-tree key) with the correct extension. A 128 MB total cap prevents runaway memory use on hostile files.
- **Signature metadata left behind (Medium).** Remove Annotations now also clears the catalog `/Perms` entry so certification signature data does not survive a privacy cleanup.
- **Audit cleanup.** Dead annotation counter removed; error handling on malformed name trees retained.

## v1.17.0

Two privacy tools (Remove Annotations, Extract Attachments) plus a ninth audit round.

### New features

- **Remove Annotations.** Strip every comment, highlight, link and form field from all pages before sharing. Also drops the AcroForm dictionary.
- **Extract Attachments.** Save files embedded in the PDF name tree to the app's file tree, with sanitized names.

### Improvements

- **Tool catalog:** 42 tools; catalog test and README EN/ID updated.
- **README privacy FAQ corrected.** It no longer claims there is no network permission: `INTERNET` is used only for the on-demand update check.

### Bug fixes

- **Viewer back during decrypt (Medium).** `BackHandler` was registered after early returns, so system back during the empty-password decrypt spinner bypassed it and re-opened the viewer with stale payload. Moved before the early returns; disabled only while the password dialog is shown.
- **Redundant alpha in filtered PDFs.** Grayscale/invert output pages no longer carry an unnecessary all-opaque soft mask.
- **Changelog accuracy.** Corrected the description of non-Latin text handling in Text to PDF (characters are dropped, not replaced with `?`).

## v1.16.0

Grayscale and inverted page filters, plus an eighth audit round that fixes a critical blank-page bug in Text to PDF.

### New features

- **Grayscale PDF.** New tool: renders every page in grayscale at standard or high resolution, for e-ink readers and printing. Text becomes part of the page image.
- **Invert Pages.** New tool: inverts page colors for dark-background reading or negative printing. Text becomes part of the page image.

### Improvements

- **Tool catalog:** 40 tools; catalog test and README EN/ID updated; unit test count updated to 48.

### Bug fixes

- **Text to PDF was blank (Critical).** `beginText()` leaves the PDF text matrix at identity, but the code never positioned the first line, so every generated page was empty. First line is now positioned absolutely at the left/top margin; later lines use relative offsets. Added a unit test that extracts text back from the generated PDF.
- **Viewer system-back trap (High).** The hardware/system back key bypassed the viewer's `onBack`, leaving plaintext bytes in `ViewerPayload` and bouncing straight back into the viewer. Added a `BackHandler` in the viewer.
- **Non-Latin text crashed Text to PDF (Medium).** Input is now normalized with `winAnsi()` (as in watermark/fillSign/OCR), so curly quotes and CJK are dropped instead of crashing the tool.
- **Overlong words clipped (Medium).** Words wider than the page are hard-split into chunks; empty input now fails with "Enter some text." instead of producing a blank PDF.
- **Warm-start temp sweep.** Added `filter-` prefix so a force-stop during grayscale/invert no longer leaves plaintext PDF copies in cache.
- **ID/EN sync:** Indonesian README test count corrected.

## v1.15.0

Text to PDF and Resize Pages, plus a seventh audit round that fixes the owner-password role swap.

### New features

- **Text to PDF.** New tool: write typed or pasted text into a new PDF with automatic line wrapping and page breaks; choose A4/A5/Letter/Legal and small/normal/large font size.
- **Resize Pages.** New tool: fit every page onto a standard paper size while preserving aspect ratio and orientation, using native PDF form XObjects (no rasterization).

### Improvements

- **Tool catalog:** 38 tools; catalog test and README EN/ID updated.
- **Indonesian option hints:** text option placeholders now have localized versions; pin button accessibility labels localized.

### Bug fixes

- **Owner password role swap (Medium).** PDFBox's `StandardProtectionPolicy` takes (owner, user) in that order; the previous code passed the open password as owner and vice versa. Corrected, and a distinct owner password now applies sensible restrictions (no modify, annotations, form fill, assembly or extraction for the opening password).
- **Startup cache sweep.** Added prefixes for `blank-`, `dup-`, `lint-`, `report-`, `compare-` temp PDFs, so force-stop during those tools no longer leaves plaintext copies in cache.
- **Text tool placeholder** is localized for Bahasa Indonesia.

## v1.14.0

Build Bookmarks, a separate owner password, and a sixth audit round that fixes a blank-page detection data-loss bug.

### New features

- **Build Bookmarks.** New tool: add an outline/bookmarks to a PDF from lines like `1=Introduction, 5=Chapter One`; page numbers are 1-based and invalid lines are skipped. The viewer's bookmark navigation picks them up.
- **Owner password.** The Set Password tool now has an optional owner password, separate from the open password; it defaults to the open password when left blank.

### Improvements

- **Localized UI leftovers.** "Reset", "Color" and page accessibility labels are now localized in Organize, Fill & Sign, Crop, Redact and the viewer.
- **Unit test count** in README updated to match the suite (46 tests).

### Bug fixes

- **Blank-page detection (High).** The all-white check compared the whole 24-bit RGB integer, so a red or yellow mark could be counted as white and the page silently deleted. Now checks each channel separately.
- **Blank rendering.** Pages were rendered without clearing the bitmap to white first, so vector/empty blank pages reported as not blank and duplicates of white-vs-transparent pages were missed. Added `eraseColor(WHITE)` in both blank-page and duplicate detection.
- **Bitmap size bound.** Rendered page height is capped at 3200 px in both tools, preventing huge allocations on narrow/tall pages.
- **Incoming PDF delivery.** Sharing a PDF into the app while a tool/viewer screen is open now opens it on return to the shell (route added to the effect keys).
- **Print page adoption.** PrintOps now uses the shared `adopt` helper instead of a local copy.

## v1.13.0

Three page-cleanup tools for scanned and merged documents, plus audit hardening.

### New features

- **Remove Blank Pages.** Detects fully blank pages by low-res rendering and removes them; writes the cleaned PDF plus a text report of the removed page numbers. Capped at 400 analyzed pages.
- **Reverse Pages.** Reverses the page order of a PDF (e.g. a document scanned back to front), with a unit test that checks the new order and page sizes.
- **Find Duplicates** (v1.12.0) and **Remove Blank Pages** complement each other after scan + merge workflows.

### Improvements

- **Tool catalog:** 35 tools; catalog test and README EN/ID updated. Blank-page removal is excluded from workflow steps (it produces two outputs).

### Bug fixes

- **Page adoption shared.** The internal `adopt` helper is now shared between page-engine operations so reversed/rebuilt documents keep page resources.

## v1.12.0

Find Duplicates: a PDF tool that reports visually identical pages (e.g. repeated scan pages), plus audit hardening.

### New features

- **Find Duplicates.** New tool: renders each page at low res and hashes the pixels; groups pages that are visually identical and writes a plain-text report of the page numbers. Capped at 400 pages with a bounded bitmap size, so a large scan job does not blow up memory or time.

### Improvements

- **Tool catalog:** 33 tools, catalog test updated; `cariDuplikat` excluded from workflow steps (it produces a report, not a PDF).

### Bug fixes

- **Audit hardening:** no new defects found; Strings alignment enforced by regression tests.

## v1.11.0

New tools: PDF Lint and extension sorting. Fifth audit round across the app.

### New features

- **PDF Lint.** New tool: a plain-text report of a PDF's internals - version, fonts, encryption, producer, and a list of issues found (fonts not embedded, reportable oddities). One tap produces the `.txt`.
- **Sort by extension.** New option in the Files tab sort menu: sorts by file extension, then by name; folders still come first. Extensionless files sort by name.
- **Files tab UI polish.** Sort placeholder and plural strings are localized; moving a file to a folder that already has a same-named file shows an error instead of silently dropping the move; stale comments updated.

### Improvements

- **Files tab**: extension sort option added to the sort dropdown.
- **PDF Lint** fills `ToolCatalogTest` expectations (32 tools) and gets a dedicated JVM-based smoke test using the embedded Poppins font, so fonts are actually exercised on the JVM unit test run.

### Bug fixes

- **Files tab (fifth audit)**: stale sort comment updated; `moveError` surfaces `genericError` when the target folder already has a same-named file.
- **ComparePdf load ordering**: on an unreadable second PDF, the first document is now closed properly.
- **Compare excerpt marking**: truncated excerpts are now terminated with a `(excerpt truncated)` marker instead of looking like a complete diff; splitting is code-point-safe.
- **Compare unreadable pages**: pages whose text could not be read are now reported in the summary instead of being counted as identical.
- **extractImages + temporary file naming**: process-wide unique temp file names avoid collisions between parallel renders.
- **Dead strings**: `nothingYet`, `batchHint`, `imagesToPdfNote`, `jumpToPage`, `noTextOnPage`, `saveAs`, `savedCopies` deleted (unused); localization test extended to assert all new strings at both position and value level.

## v1.10.0

Two new tools, an Indonesian localization fix, and a fifth deep audit across the app.

### New features

- **Document report.** New tool: a plain-text report of a PDF's pages, first-page size, metadata (title, author, subject, keywords, creator, producer, dates), embedded image count and AcroForm field values, capped for large forms.
- **Remove Metadata.** New tool: strips the document information dictionary and XMP metadata in one tap, for sharing files without personal details. Can also be used as a step in Workflow Builder.

### Improvements

- **Indonesian strings realigned.** A positional shift had put sort labels, the rotate-all button, the decrypt notice and the whole update/sponsor section on the wrong fields in Bahasa Indonesia. Fixed, with a regression test.
- **Files tab work off the main thread.** Move-to folder listing is now computed on a background dispatcher and capped at 500 folders; delete confirmations and the one-time storage migration no longer block the UI.
- **Home recent files off the main thread.** The Home screen's recent-file query now runs on Dispatchers.IO.
- **Startup and cache clearing off the main thread.** The temp-file sweep at launch and the Clear cache row no longer run on the main thread.
- **Localized thumbnail label.** The viewer's page-thumbnail button now has an Indonesian content description.
- **Compare reports unreadable pages.** A page whose text could not be extracted is reported instead of silently counted as identical. Truncated excerpts are marked explicitly.

### Bug fixes

- **Compare resource leak.** A failure while opening the second PDF no longer leaves the first document open.
- **Range parsing rejects text.** Typo'd ranges such as `abc` or `x-3` now show an error instead of silently selecting page 1.
- **Temp file names unique.** A process-wide counter prevents two parallel renders from colliding on a timestamp-based path.
- **Skipped large images reported.** When Extract Images skips images above 60 megapixels, a `skipped-images.txt` note is produced alongside the results.
- **Compare tool needs two files.** Its CTA stays disabled until two PDFs are chosen instead of failing after the tap.

## v1.9.0

Compare PDFs, and a third audit pass across the app.

### New features

- **Compare PDFs.** New tool: compare two PDFs page by page and get a plain-text report showing which pages are identical, which changed and the exact lines that differ (capped and truncated per page). Useful for reviewing revisions of contracts and specs.

### Improvements

- **Recent files walk bounded.** Reopening recent PDFs no longer scans the whole Download/Pedeef tree on the main thread; the walk is capped and runs in the background.
- **Extract Images memory guard.** Images over 60 megapixels are skipped instead of risking an out-of-memory kill on scan-heavy PDFs, and extracted images are written into the ZIP one entry at a time instead of all being held before zipping.
- **Reading positions off the main thread.** The page-position save now runs on a background coroutine.
- **Shortcuts deliver during onboarding.** An incoming PDF shared while onboarding is not finished is opened as soon as the app reaches the main screen, instead of being dropped.

### Bug fixes

- **Print page ranges clamped.** An unclamped end-of-range no longer explodes the boxed index list; an empty selection reports an error instead of producing an empty job.
- **Shortcut ids collision-free.** Recent-file shortcuts use the full path as their id, not a 32-bit hash, so two paths can never collapse into one shortcut.
- **Blank PDF error message.** Invalid page counts show the intended message instead of a generic error.

## v1.8.0

A new app icon, reopen-recent PDFs from the launcher, Blank PDF, and a second audit pass of v1.7.0 with fixes.

### New features

- **New app icon.** The official Pedeef mark (a cream document over a peach page on a terracotta gradient tile), shipped as an adaptive icon with a monochrome themed layer for Android 13+, plus round and legacy icons. The same mark replaces the in-repo artwork.
- **Reopen recent PDFs.** Long-press the app icon and your most recently modified PDFs appear as shortcuts (up to 4); one tap reopens one straight into the viewer.
- **Blank PDF.** New tool: create an empty PDF at A4, A5, Letter or Legal, up to 200 pages, no source file required.

### Improvements

- **Resume reading race fixed.** The 600ms page-position save no longer overwrites the restored position before the resume scroll lands, so large or encrypted PDFs resume reliably.
- **Shortcut delivery outside the shell fixed.** A shortcut tapped while another screen is open (or the app onboarding is showing) now opens the target screen when the app returns to the shell, instead of being silently dropped.
- **Extract Images slimmer and capped.** JPEG-backed images are re-encoded as JPEG instead of ballooning into PNG, and total extracted data is capped with a clear error message instead of memory pressure.
- **Reading positions write atomically.** A crash mid-save can no longer wipe the stored reading positions.
- **Files tab loading state.** The Files tab shows a spinner on first render instead of briefly claiming "no files".
- **Decrypt notice.** When a password-protected PDF was opened without a password, the viewer shows a one-line note that saved and shared copies are not password-protected.

### Bug fixes

- **Print path streamlined.** Full-document print jobs no longer parse the PDF at all; partial ranges validate against the page count before rewriting.
- **Folder counts display.** Folders with more than 10,000 files now show "10,000+" instead of a bare number.
- **Version badge color.** README badges use the new brand terracotta.

## v1.7.0

Night mode, resume reading, launcher shortcuts, image extraction, and a second deep audit with fixes.

### New features

- **Night mode.** The viewer can invert page colors for comfortable reading in the dark. Toggle it from the viewer top bar or in Settings under Appearance.
- **Resume reading.** Pedeef remembers the last page you viewed per document and reopens it there.
- **Launcher shortcuts.** Long-press the app icon for Scan, Merge PDFs, Fill & sign and Organize pages.
- **Extract Images.** New tool: saves every embedded image in a PDF as a PNG, zipped when there are several. Icons smaller than 48px are skipped.

### Improvements

- **Decrypt off the main thread.** Opening an encrypted PDF no longer blocks the UI; a spinner shows while the empty-password attempt runs in the background.
- **Print fixed up.** Preparing a print job now happens on a background thread, and the temporary plaintext copy is deleted when the print service finishes without writing (for example when the dialog is dismissed).
- **Clear cache actually clears.** The Clear cache row now removes the whole cache directory, including shared copies and print leftovers, instead of a partial prefix list.
- **File walks off the main thread.** The Files tab lists and counts off the composition thread; sorting by date or size keeps folders first.
- **Crash-proof search and copy.** Corrupted PDFs no longer crash the viewer when searching or copying page text; a generic error message is shown instead.
- **Background saves.** Saving outputs from tools and saving from the viewer now run on a background thread with error handling instead of firing on the main thread.
- **Single version source.** The version shown in Settings and used for update checks now comes from the build configuration.
- **Tag comparison hardened.** Pre-release suffixes like `-beta` no longer compare as equal to the base release.

### Bug fixes

- **Garbled counter string.** The "files saved" message shown after saving tool outputs no longer contains garbled characters.
- **Copy button disabled on empty PDFs.** Copy page text is disabled when a document has no pages instead of passing a negative page index to the text stripper.
- **Folder item counts on a background thread.** Folder file counts no longer recompute synchronously during list rendering.
- **Incoming PDFs no longer stall launch.** A PDF opened from another app is read on a background thread.

## v1.6.0

Print from the viewer, save to file from the viewer, and audit hardening across the board.

### New features

- **Print.** A print icon in the viewer sends the current PDF to the system print dialog; pages can be printed as-is without wrapping.
- **Save to files from the viewer.** Open a PDF from another app or Files, inspect it, then tap Save to write it into Download/Pedeef (or app storage) only when you want it kept.
- **Sort files.** Sort your files by name, date or size in the Files tab with the new menu.
- **Rotate all.** In Organize Pages, one tap rotates every page by 90 degrees; individual pages can still be rotated as usual.

### Improvements

- **Rename safety.** Rename now refuses to overwrite an existing file instead of silently destroying it.
- **Stale payloads cleared.** Viewer state (password, saved flag, zoom) no longer leaks between PDFs; going back closes the document cleanly.
- **Rotated-page highlights fixed.** Search highlight boxes on pages with /Rotate are flipped on the vertical axis before mapping, so boxes land where the text actually is.
- **Viewer layout pinned.** Bookmarks and the page indicator no longer scroll sideways with the pages when zoomed in.
- **Settings walks off the main thread.** File counts and storage sizes are computed on a background thread with a 10k-capped size walk; UI input stays responsive.
- **Connection leaks fixed.** Update check disconnects the HTTP connection on every path.
- **Locked-file batch unlock.** Multiple password-protected PDFs picked in sequence are all unlocked before the dialog closes.
- **Migration .part files cleaned.** Leftover .part files from crashed copies are removed at the start of migration.

### Bug fixes

- **Cache leak sweeps.** Share and export temporary files are removed at startup and by the clear-cache action.

## v1.5.0

Opens PDFs from other apps, bookmark navigation in the viewer, deeper security fixes and the full audit pass.

### New features

- **PDF handler.** Open a PDF from another app or Files; Pedeef opens it in the viewer and only saves it to Download/Pedeef after you tap Save in the viewer's top bar.
- **Bookmark navigation.** The viewer shows an outline of bookmarks with one-tap jumps to each section.
- **Zoom presets.** Cycle between 100%, 125% and 150% zoom directly from the viewer's top bar.

### Improvements

- **Safer redaction.** The document-level cleanup list now covers PageLabels, Dests, associated files, collections, open actions and piece info; page-level AF entries are also removed.
- **Safer migration.** Public storage migration verifies every copied file by size, renames atomically, never overwrites your existing public files, writes the .migrated marker only when everything succeeds, and retries any partial run on next launch.
- **Safer sharing.** Share and export are disabled for folders; folder grants never leak a whole directory tree to another app.
- **Compression fidelity.** CMYK, YCCK and ICCBased JPEGs are no longer re-encoded; color shifts in compressed PDFs are avoided.
- **Locked-file handling.** Owner-password-only PDFs now open without a password prompt (empty password is tried first).
- **Rotated-page highlight.** Highlight boxes work on rotated pages instead of silently skipping them.
- **Reusable signature fix.** The "My signature" button works again: the saved signature is accepted as an app-generated image.

### Bug fixes

- **Plain cache leaks.** Temp share/export images and PDFs are swept on startup and the clear-cache row covers them.
- **Manifest hygiene.** The legacy external-storage flag is gone; read permission caps at API 29.

## v1.4.0

Search highlights, recent files and cache control: the audit goes deeper.

### New features

- **Search highlights in the viewer.** Find a phrase and every page with a hit is highlighted on the page itself; tap the grid icon for page thumbnails.
- **Recent files on Home.** The five most recently changed PDFs, one tap to open.

### Improvements

- **Bounded walks.** File size and count scans cap out at 10,000 entries, so empty states and huge folders stay fast.
- **Clear cache row.** One tap clears temporary files and their size is shown in Settings.

### Bug fixes

- **List stability.** The Files list now keys rows by absolute path, so jumping between folders does not leak state into rows.

## v1.3.0

Big update: audit fixes, viewer thumbnail strip, reusable signatures and better export controls.

### New features

- **Page thumbnails in the viewer.** Tap the grid icon in the viewer to jump to any page at a glance; the current page is highlighted.

- **Reusable signature.** Draw once in Fill & Sign; the signature is saved and offered on every page you sign.

- **Export quality.** PDF to Images now lets you pick image size (1600 or 2400 px) and JPEG quality (75, 90 or 100).

### Improvements

- **Audit fixes.** File listing caps search results; sign-image storage moved from cache to internal files so Fill & Sign projects survive cleanup; viewer page tracking uses a snapshot-derived state so it no longer recomposes on every scroll frame.
- **Version bump for tests.** Unit tests now cover the update checker and file-name sanitizer.

### Bug fixes

- **Fill & Sign images could break.** Signature and picture references lived in the volatile cache; they now live in internal app files.

## v1.2.0

A full visual refresh: consistent design tokens, tidier layouts and smooth, cheap animations.

### Improvements

- **Visual refresh.** One spacing scale, unified radii and elevation across every screen: Home, Files, Settings, tool screens, dialogs and onboarding.
- **Cleaner Home.** App icon next to the wordmark, scanner hero with a subtle gradient and chevron, pinned tools with animated pin state, consistent tool cards.
- **Cleaner Settings.** Header card with the app icon, grouped sections, full-width segmented controls. Fixes the broken "Mode" and "Bahasa" label wrapping.
- **Cleaner Files.** Consistent list rows with tinted circular icons, centered empty state, better storage permission gate.
- **Smooth tab transitions.** Crossfade between Home, Files and Settings, fast and lightweight.

### Bug fixes

- **Settings label overflow.** Mode and Language labels no longer wrap vertically in cramped rows.
- **Scanner hero contrast.** Text on the scanner card keeps full contrast in every theme.

## v1.1.0

Files now live in the public Download/Pedeef folder, plus update checks and a settings redesign.

### New features

- **Public storage.** Everything Pedeef saves (scans, tool outputs) goes to `Download/Pedeef`, visible in any file manager. Grant "All files access" or keep using in-app storage.
- **Check for updates.** Tap the version row in Settings to check GitHub for a newer release.
- **Sponsor.** Support the developer via GitHub Sponsors, Saweria, SociaBuzz or BagiBagi.
- **GitHub profile.** The Settings About section links to the developer's GitHub.

### Improvements

- **Files in Download/Pedeef.** New permission gate on the Files tab and one-time migration of files saved by earlier versions.
- **Cleaner Settings.** Redesigned layout: header card, grouped sections, consistent spacing.
- **Tab bar hidden on detail screens.** The bottom bar no longer covers the viewer, tool or scanner screens.
- **PDF to Images saves to your phone.** Exported JPEG pages land in Download/Pedeef like everything else.
- **Adaptive icon.** Transparent foreground inside the safe zone; monochrome variant kept for themed launchers.
- **Lint gate.** The build now runs Android lint with zero errors, locally and in CI.

### Bug fixes

- **Portrait lock removed.** Pedeef no longer forces portrait orientation.

## v1.0.0

The first public release. Pedeef rebuilds the PDF toolkit idea as a fully offline, bilingual Android app.

### New features

- **Offline PDF toolkit.** 26 tools: merge, alternate and mix, split (every page, ranges, text, bookmarks, half, size), organize, rotate, flip, multiple pages per sheet, crop and resize, watermark, page numbers, redact, fill and sign, metadata editor, compress, OCR, set and remove password, PDF to ZIP, workflow builder, and batch mode.
- **New tools.** Images to PDF, PDF to Images, Extract Text.
- **Camera scanner.** Edge detection and deskew on-device (ML Kit Document Scanner), gallery import fallback, optional OCR text layer.
- **Built-in viewer.** Scrolling, zoom, search with match navigation, copy page text. Works from Android 7.0 up.
- **Files tree.** Save, folders, search, rename, move, share, delete, export copies. Everything stays in the app's private storage.
- **Bilingual UI.** English and Bahasa Indonesia, switchable in Settings.
- **Three themes.** Ember, Black Cherry, Arctic Blue, plus dynamic color on Android 12+.
- **Privacy by design.** No network permission, no broad storage permission, allowBackup off.
