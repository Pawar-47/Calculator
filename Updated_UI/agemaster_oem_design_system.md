---
name: "AgeMaster OEM"
description: "Flagship mobile design system for AgeMaster combining Apple-grade typographic clarity, Samsung One UI grouped inset surfaces, and crisp tabular precision."
---

## Overview

AgeMaster is a precision personal timekeeper, age calculator, and life-milestone companion designed to feel like a native flagship OEM utility (on par with Apple iOS, Samsung One UI, and Huawei HarmonyOS). The aesthetic is **Modern / Technical** with **Tonal Layering**: a soft lavender-mist canvas (`#F9F9FE`) supports pure white (`#FFFFFF`) squircle-inspired inset cards, anchored by deep royal indigo (`#1F108E` / `#3730A3`) and crisp cyan-teal (`#006780`) accents. Every screen prioritizes one-handed reachability, effortless scannability, and zero visual clutter.

## Colors

The palette uses a deep royal indigo primary for authoritative focus and key metrics, paired with a crisp cyan-teal secondary for analytical and planetary accents. Surfaces step cleanly from the soft-tinted canvas (`surface`) to pure white elevated cards (`surface-container-lowest`) and subtle tonal wells (`surface-container-low`), eliminating harsh borders.

- **Primary:** Deep royal indigo for active navigation, primary actions, and hero age numerals.
- **Secondary:** Crisp cyan-teal for secondary tool badges, milestone highlights, and analytical tags.
- **Surfaces:** Soft lavender-mist canvas with pure white grouped inset cards for unmistakable OEM depth.

```yaml
colors:
  accent: "#0891B2"
  emerald-swatch: "#059669"
  sunset-swatch: "#EA580C"
  indigo-swatch: "#3730A3"
  light:
    primary: "#1F108E"
    on-primary: "#FFFFFF"
    primary-container: "#3730A3"
    on-primary-container: "#E2DFFF"
    primary-tint: "#F2EFFF"
    on-primary-tint: "#1F108E"
    secondary: "#006780"
    on-secondary: "#FFFFFF"
    secondary-container: "#DDF4FF"
    on-secondary-container: "#004E61"
    tertiary: "#7A3003"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#FFEDE6"
    on-tertiary-container: "#571F00"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#F9F9FE"
    on-background: "#1A1C1F"
    surface: "#F9F9FE"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F3F3F8"
    surface-container: "#EDEDF2"
    surface-container-high: "#E8E8ED"
    on-surface: "#1A1C1F"
    on-surface-variant: "#464553"
    outline: "#777584"
    outline-variant: "#E2E2E7"
    hero-surface: "#EEF1FF"
    hero-surface-end: "#E5E6FA"
    on-hero-surface: "#14113B"
    rose-tint: "#FCE7F3"
    on-rose-tint: "#BE185D"
    mint-tint: "#DCFCE7"
    on-mint-tint: "#15803D"
    amber-tint: "#FEF3C7"
    on-amber-tint: "#B45309"
    sky-tint: "#E0F2FE"
    on-sky-tint: "#0369A1"
    violet-tint: "#EDE9FE"
    on-violet-tint: "#6D28D9"
  dark:
    primary: "#C3C0FF"
    on-primary: "#231691"
    primary-container: "#3730A3"
    on-primary-container: "#E2DFFF"
    primary-tint: "#231691"
    on-primary-tint: "#E2DFFF"
    secondary: "#6CD3F7"
    on-secondary: "#003543"
    secondary-container: "#004E61"
    on-secondary-container: "#B7EAFF"
    tertiary: "#FFB694"
    on-tertiary: "#571F00"
    tertiary-container: "#7A3003"
    on-tertiary-container: "#FFDBCC"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#111317"
    on-background: "#E2E2E7"
    surface: "#111317"
    surface-container-lowest: "#1A1C1F"
    surface-container-low: "#1E2023"
    surface-container: "#282A2E"
    surface-container-high: "#333539"
    on-surface: "#E2E2E7"
    on-surface-variant: "#C8C4D5"
    outline: "#918F9E"
    outline-variant: "#302F3C"
    hero-surface: "#1B1B2F"
    hero-surface-end: "#23223D"
    on-hero-surface: "#ECEBFF"
    rose-tint: "#3B1528"
    on-rose-tint: "#F9A8D4"
    mint-tint: "#0E3322"
    on-mint-tint: "#86EFAC"
    amber-tint: "#38230A"
    on-amber-tint: "#FCD34D"
    sky-tint: "#0E2B3D"
    on-sky-tint: "#7DD3FC"
    violet-tint: "#281B45"
    on-violet-tint: "#C4B5FD"
```

## Typography

A three-role contrast pairing engineered for OEM precision: **Sora** delivers geometric authority for screen titles and hero numerals; **Instrument Sans** provides effortless neo-grotesque legibility for labels, descriptions, and settings rows; and **Spline Sans Mono** anchors tabular timestamps and precision counters.

```yaml
typography:
  display-lg:
    fontFamily: "Sora"
    fontSize: 48px
    fontWeight: 700
    lineHeight: 52px
    letterSpacing: -1.5px
  display-lg-mobile:
    fontFamily: "Sora"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 36px
    letterSpacing: -1px
  display-md:
    fontFamily: "Sora"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 40px
    letterSpacing: -0.75px
  display-md-mobile:
    fontFamily: "Sora"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 32px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "Sora"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.5px
  headline-md:
    fontFamily: "Sora"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: -0.25px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  title-sm:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 11px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.4px
  mono-md:
    fontFamily: "Spline Sans Mono"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0px
```

## Layout & Spacing

Mobile-first **Fluid Grid** (`390px` viewport) with generous `20px` horizontal page margins (`page-margin`) and `16px` section spacing (`gutter-md`), inspired by Apple iOS grouped inset lists and Samsung One UI one-handed reachability. Related rows sit inside unified white inset cards separated by subtle `1px` tonal dividers (`outline-variant`), rather than floating as disconnected boxes.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 20px
  gutter-xl: 24px
  section: 32px
  page-margin: 20px
```

## Elevation & Depth

Hierarchy is established primarily through **Tonal Layering**: the `surface` canvas (`#F9F9FE`) sits behind pure white `surface-container-lowest` (`#FFFFFF`) grouped cards, while nested icon wells and inactive pills use `surface-container-low` (`#F3F3F8`). Only the primary hero Exact Age card and the floating bottom navigation bar carry a whisper-soft ambient shadow (`0 8px 24px rgba(31, 16, 142, 0.06)`), never heavy drop shadows or dark borders.

## Shapes

Squircle-inspired soft geometry throughout: `24px` (`xl`) for hero cards and major grouped containers, `16px` (`lg`) for secondary stat cards and empty-state panels, `12px` (`md`) for icon badges and search fields, and `9999px` (`full`) for segmented theme pills, switches, and circular header actions.

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Interactions feel immediate and spring-damped like native OEM hardware. Tap targets respond within `100ms` with subtle scale or background tint transitions, while sheets and tab panels settle smoothly in `220ms`. Only `transform`, `opacity`, and color properties animate; decorative looping animations are avoided.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone:** Crisp, calm, and precise — confident without fluff or exclamation marks.
- **Capitalisation:** Title Case for screen titles, tool names, and navigation labels; Sentence case for descriptions, empty-state guidance, and settings subtitles.
- **Numbers & Dates:** Always use tabular numerals (`tabular-nums`) for ages, counts, and timestamps; format dates consistently as `DD MMM YYYY` (e.g., `01 Jan 2001`, `14 Dec 2026`).
- **Action Labels:** Clear, outcome-oriented verbs (`Add First Profile`, `View All`, `Reset`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **List** → `@components/list.html` — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- **Searchbar** → `@components/searchbar.html` — `searchbar-standard`, `searchbar-with-suggestions`
- **Toggle** → `@components/toggle.html` — `toggle-standard`, `toggle-label`, `toggle-description`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
