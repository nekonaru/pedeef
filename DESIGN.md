# Pedeef Design System

The visual language of Pedeef: a warm paper desk for documents, with ink text and one terracotta accent. It is applied through `ui/theme/Theme.kt` and `ui/kit/Kit.kt`, and every screen draws from those tokens.

## Identity

- **Idea:** a PDF toolbox is a desk covered in paper. The interface should feel like good stationery, not like a generic utility app.
- **Motifs:** the folded page corner (cards, empty states, scan hero, onboarding), the stamped ring (lock screen), the dashed note (one-time tips), and the handwritten wordmark.
- **Wordmark:** "Pedeef" is set in Caveat, in the primary color. It is the only place the handwritten face is used for text.
- **Voice of the UI:** plain, short, bilingual. English is the source, Indonesian is the translation.

## Color

Three brand schemes, all on the same warm paper ground. The scheme names in Settings are `ember` (default), `cherry` and `arctic`.

| Role | Ember light | Ember dark | Job |
|---|---|---|---|
| primary | `#B64716` | `#FFB59B` | The action and the brand mark. One per screen. |
| onPrimary | `#FFFFFF` | `#5A1E04` | Text on the accent. |
| primaryContainer | `#FFDBCB` | `#7E2F0F` | Selected pills, icon tiles, tonal marks. |
| secondary | `#6F5A4E` | `#E4C0AE` | Warm neutral for supporting marks. |
| tertiary | `#315F58` | `#9FCFC2` | The third tone in the section rotation and status marks. |
| background | `#FAF5EE` | `#141210` | The desk. |
| surface | `#FFFCF7` | `#1B1815` | A sheet on the desk. |
| surfaceContainerLow | `#FCF7F0` | `#191613` | Card fill. |
| surfaceContainerHighest | `#ECE3D8` | `#332D27` | Icon tiles and quiet fills. |
| outline / outlineVariant | `#8A7A6E` / `#DCCFC2` | `#A29185` / `#52453B` | Hairlines only, never heavy borders. |

Rules:

- One accent per screen. The scan card on Home is the accent there; elsewhere the primary button is.
- Status colors come from the scheme (error for destructive, tertiary for success-like marks). No hand-mixed RGB, so dynamic color and dark mode keep working.
- Icon tiles rotate through `primaryContainer`, `secondaryContainer` and `tertiaryContainer` by tool section. That is how sections are recognized without a legend.

## Type

Poppins for the interface, Caveat for the wordmark only.

| Style | Use |
|---|---|
| display / headline | Screen-defining numbers and onboarding titles. |
| titleLarge | Top bar titles. |
| titleMedium | Card titles, dialog titles. |
| bodyMedium | The default reading size for descriptions. |
| labelMedium | Section labels, uppercase with 1.1 sp tracking. |
| labelSmall | Metadata, badges, step labels. |

Line heights are set so a two-line card description never collides with the title below it.

## Shape and spacing

- A 4 dp grid: `Dimens.Xs` 4, `Sm` 8, `Md` 12, `Lg` 16, `Xl` 24, `Xxl` 32.
- Radii: controls 16, cards 20, large cards 26, sheets 30, chips 16. Nothing is a pill by default; the dock and the search field are the only rounded exceptions.
- Cards are tonal fills with a 1 dp outline at 55 percent. Shadows are reserved for the floating dock, never for every card.
- Screen gutter is 16 dp.

## Motion

One vocabulary in `Motion` and `MotionSpec`.

| Token | Value | Use |
|---|---|---|
| Short | 140 ms | Exits, small state changes. |
| Medium | 240 ms | Entrances, route changes. |
| Long | 340 ms | The largest reveals only. |
| settle() | spring 500, no bounce | Anything that moves into place. |
| press() | spring 900, damping 0.8 | A tap answered. |
| select() | spring 700, damping 0.85 | Chips, indicators, the dock pill. |
| Stagger | 22 ms | The first ten tool cards, once. |

Rules:

- Enter decelerates, exit accelerates and is shorter.
- Animate transform and alpha only. Press feedback uses `graphicsLayer` scale through `Modifier.pressScale`.
- Every duration goes through `MotionSpec`, so the system animation scale and the app's own motion setting collapse everything to a snap when reduced motion is on.
- No looping decoration. The only infinite animation is the loading skeleton, which is a state, not decoration.
- Hero transitions: a tool icon is a shared element between its Home card and the tool header (`SharedTransitionLayout` in `App.kt`). The key is `tool-<id>` on both sides, and the transition is skipped when the scopes are absent.

## Components

`ui/kit/Kit.kt` owns the shared pieces:

- `PaperCard`: tonal card with a hairline, optional click and press scale.
- `Group` and `GroupLabel`: settings sections.
- `ListRow`: icon tile, title, subtitle, trailing slot.
- `Btn`: the 52 dp primary action.
- `EmptyState`: the drawn page stack with an icon stamp.
- `PedeefTopBar`: transparent top bar with title, optional subtitle and back.
- Dialogs: `ConfirmDialog`, `PromptDialog`, `PasswordDialog`, `InfoDialog`.

New screens should compose these instead of restyling Material defaults by hand.

## Accessibility

- Touch targets are at least 48 dp, even when the icon is smaller.
- Body text passes 4.5:1 against its background; large text and UI boundaries pass 3:1. The palette above was checked.
- Every icon-only control has a content description.
- Reduced motion is a first-class path, not an afterthought.
- Text scaling goes up to 1.15 in Settings on top of the system font scale, so layouts must wrap rather than clip.
- System bar icon appearance follows the app's resolved theme (`WindowCompat.getInsetsController` in `PedeefTheme`), never the OS theme alone.

## Shell

- Phone: a floating paper dock with three destinations, an animated tonal pill behind the active icon, and a 48 dp selectable target per item (`Role.Tab`).
- Wide screens (600 dp and up): the same destinations in a `NavigationRail` with the brand mark as its header and the same indicator colors as the dock.
- Pushed screens own their top bar through `PedeefTopBar`; the dock hides while one is open.
- The viewer keeps one bottom control bar: previous and next arrows, the page indicator, a reading-progress hairline, and tap on the indicator opens the thumbnails.
- The Home tool grid follows the user's column setting on phones. From 600 dp it fits up to five columns, so a tablet shows more tools instead of stretching three.

