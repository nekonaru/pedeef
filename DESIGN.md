# Pedeef Design System

The visual language of Pedeef: Signal Studio, a cool porcelain desk with ink text, one signal indigo accent, and amber as the warm counterpoint. It is applied through `ui/theme/Theme.kt` and `ui/kit/Kit.kt`, and every screen draws from those tokens.

## Identity

- **Idea:** a PDF toolbox is a studio desk for documents: bright porcelain worktop, deep ink text, one vivid signal color for the action that matters. Precise and calm, with expressive corners instead of decoration.
- **Motifs:** the folded page corner (scan hero, empty states, recent files, widget), squircle icon tiles, fully round controls, and the geometric wordmark set tight in Poppins.
- **Wordmark:** "Pedeef" is set in Poppins SemiBold with tight tracking (`BrandStyle`), in `onSurface` ink across the masthead, settings card, lock and storage gate. The welcome page leads with a composed document emblem (`WelcomeMark`), not a giant wordmark; the accent there is reserved for the emblem badges and the actions.
- **Voice of the UI:** plain, short, bilingual. English is the source, Indonesian is the translation.

## Color

Three brand schemes, all on the same cool porcelain ground. The scheme names in Settings are `Signal` (default), `Berry` and `Lagoon`. The stored keys stay `ember`, `cherry` and `arctic` so saved settings keep working.

| Role | Signal light | Signal dark | Job |
|---|---|---|---|
| primary | `#4338CA` | `#A5B4FC` | The action and the brand mark. One per screen. |
| onPrimary | `#FFFFFF` | `#1E1B4B` | Text on the accent. |
| primaryContainer | `#E0E7FF` | `#3730A3` | Selected pills, icon tiles, tonal marks. |
| secondary | `#475569` | `#CBD5E1` | Cool slate neutral for supporting marks. |
| tertiary | `#92400E` | `#FCD34D` | Amber: the third tone in the section rotation and status marks. |
| background | `#EEF0F6` | `#0D1017` | The desk. |
| surface | `#FFFFFF` | `#141926` | A sheet on the desk. |
| surfaceContainerLow | `#F7F8FC` | `#12151F` | Card fill. |
| surfaceContainerHighest | `#DDE2EE` | `#272E42` | Icon tiles and quiet fills. |
| outline / outlineVariant | `#7C8698` / `#BCC4D8` | `#8B94A9` / `#39415A` | Hairlines only, never heavy borders. |

Rules:

- One accent per screen. The scan card on Home is the accent there; elsewhere the primary button is.
- Status colors come from the scheme (error for destructive, tertiary for success-like marks). No hand-mixed RGB, so dynamic color and dark mode keep working.
- Icon tiles rotate through `primaryContainer`, `secondaryContainer` and `tertiaryContainer` by tool section. That is how sections are recognized without a legend.
- Every text pair above passes WCAG AA: body text at 4.5:1 or better in light and dark, including the amber and indigo containers.

## Type

Poppins for everything, including the wordmark. Display sizes run larger and tighter than a default Material scale, so screen titles feel authored, not templated.

| Style | Use |
|---|---|
| display / headline | Screen-defining numbers and onboarding titles. |
| titleLarge | Top bar titles and the scan hero title. |
| titleMedium | Card titles, dialog titles. |
| bodyMedium | The default reading size for descriptions. |
| labelMedium | Section labels, uppercase with 1.1 sp tracking. |
| labelSmall | Metadata, badges, step labels. |

Line heights are set so a two-line card description never collides with the title below it.

## Shape and spacing

- A 4 dp grid: `Dimens.Xs` 4, `Sm` 8, `Md` 12, `Lg` 16, `Xl` 24, `Xxl` 32.
- Radii: controls 20 dp, cards 28, large cards 32, sheets 36, chips fully round. Primary buttons and the search field are pills; cards stay squircle so the hierarchy still reads at a glance.
- The scan hero is the one deliberate asymmetry: 12 dp on the leading corners, 32 dp on the trailing pair.
- Cards are tonal fills with a 1 dp outline at 55 percent. Shadows are reserved for the floating dock, never for every card.
- Screen gutter is 20 dp.

## Motion

One vocabulary in `Motion` and `MotionSpec`.

| Token | Value | Use |
|---|---|---|
| Short | 140 ms | Exits, small state changes. |
| Medium | 240 ms | Entrances, route changes. |
| Long | 340 ms | The largest reveals only. |
| settle() | spring 500, damping 0.9 | Anything that moves into place. |
| press() | spring 800, damping 0.7 | A tap answered with a clear squash and spring back. |
| select() | spring 600, damping 0.75 | Chips, indicators, the dock pill, the pin mark. |
| Stagger | 22 ms | The first ten tool cards, once. |

Rules:

- Enter decelerates, exit accelerates and is shorter.
- Animate transform and alpha only. Press feedback uses `graphicsLayer` scale through `Modifier.pressScale`.
- Every duration goes through `MotionSpec`, so the system animation scale and the app's own motion setting collapse everything to a snap when reduced motion is on.
- No looping decoration. The only infinite animation is the loading skeleton, which is a state, not decoration.
- Hero transitions: a tool icon is a shared element between its Home card and the tool screen header (`SharedTransitionLayout` in `App.kt`). The key is `tool-<id>` on both sides, and the transition is skipped when the scopes are absent.

## Components

`ui/kit/Kit.kt` owns the shared pieces:

- `PaperCard`: tonal card with a hairline, optional click and press scale.
- `Group` and `GroupLabel`: settings sections.
- `ListRow`: tinted squircle icon tile, title, subtitle, trailing slot.
- `Btn`: the 56 dp pill primary action.
- `PedeefChip`: the one filter chip style for the whole app, fully round, white when idle and solid primary with on-primary content when selected. Home section chips, Files smart filters, settings motion and section chips all use it.
- `EmptyState`: the drawn page stack with an icon stamp.
- `PedeefTopBar`: transparent top bar with title, optional subtitle, and a circular back chip.
- Dialogs: `ConfirmDialog`, `PromptDialog`, `PasswordDialog`, `InfoDialog`.

Rows of secondary actions that do not fit three equal columns use `FlowRow` with wrapping pills, never weighted buttons with ellipsized labels.

New screens should compose these instead of restyling Material defaults by hand.

## Accessibility

- Touch targets are at least 48 dp, even when the icon is smaller.
- Body text passes 4.5:1 against its background; large text and UI boundaries pass 3:1. The palette above was checked pair by pair in both modes.
- Every icon-only control has a content description.
- Reduced motion is a first-class path, not an afterthought.
- Text scaling goes up to 1.15 in Settings on top of the system font scale, so layouts must wrap rather than clip.
- System bar icon appearance follows the app's resolved theme (`WindowCompat.getInsetsController` in `PedeefTheme`), never the OS theme alone.

## Shell

- Phone: a floating inverse-surface dock with three destinations, a solid primary pill behind the active icon, and a 48 dp selectable target per item (`Role.Tab`). It is dark ink on the light theme and light porcelain on the dark theme, so it always separates from the page. Switching tabs answers with a short haptic tick.
- Wide screens (600 dp and up): the same destinations in a `NavigationRail` with the brand mark in a tonal squircle as its header and the same indicator colors as the dock.
- Pushed screens own their top bar through `PedeefTopBar`; the dock hides while one is open.
- The viewer keeps one bottom control bar: previous and next arrows, the page indicator, a reading-progress hairline, and tap on the indicator opens the thumbnails.
- The Home tool grid follows the user's column setting on phones. From 600 dp it fits up to five columns, so a tablet shows more tools instead of stretching three.
