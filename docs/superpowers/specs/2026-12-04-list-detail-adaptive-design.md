# Movie list + detail side by side on wide screens: design

**Status:** approved
**Date:** 2026-12-04

## Intent

The app should work well on tablets and foldables. On a wide window, the movie list screen ("See all") shows the list in a narrow column on the left and the selected movie's detail in a wider area on the right. Tapping a movie swaps the right side in place instead of opening a new full screen. Phones, and narrow windows in general, keep today's flow exactly.

## Decisions made with the user

- **What switches on the split:** window width, not orientation. The split is on when the window is **at least 840dp wide** (the "expanded" width class). That covers tablets and unfolded foldables in either orientation. Phones never split, even in landscape.
- **Ratio:** list : detail = **1 : 2** (list takes one third). The user first suggested 2:1 or 3:1. 3:1 was dropped because at 840dp the list would be about 210dp wide, too narrow for the poster, title and rating in each row.
- **Nothing selected yet:** the right side shows a **placeholder**, an empty pane with a short message in the app's colors, light and dark.
- **Approach A (custom split):** a custom Navigation 3 `Scene` plus `SceneStrategy`, following the official Navigation 3 list-detail example, with our ratio and our placeholder. Rejected alternatives:
  - **B: Material 3 `adaptive-navigation3` `ListDetailSceneStrategy`.** It needs new, still-changing dependencies. Its default is a fixed-width list pane (about 360dp), not a ratio, and it brings more than we need (extra pane, draggable divider).
  - **C: handle it inside `MovieListScreen`** with its own selected-movie state. It bypasses navigation, so back, rotation and fold changes would have to be handled by hand, and detail would be wired in two places.

## Goals

1. At 840dp or wider, the movie list screen shows **list | detail** at a 1:2 width ratio.
2. Before any movie is picked, the detail side shows a placeholder with the message **"Select a movie to see details"**, in light and dark mode.
3. Tapping a movie in the list while split **replaces** the detail. Detail entries never pile up on the back stack.
4. **Back** while a detail is showing in the split, from either the system gesture or the detail's own back button, closes the detail and brings back the placeholder. Back again leaves the list screen (to Home), as today.
5. **Window changes keep working:** fold to unfold, unfold to fold, rotation and multi-window resize all leave the same back stack in place, laid out the way the new width calls for. For example, with list + detail open, folding to phone width shows the detail full screen. Back from there shows the list.
6. **Narrow windows behave exactly as today.**

## Non-goals

- Home screen layout on wide screens. Home stays as it is.
- A detail opened **from Home**. It stays full screen on any width: the split only applies when a detail sits directly on top of the movie list.
- Highlighting the selected movie in the list. The detail key has no movie id today. This can come later.
- Making the detail screen itself follow dark mode (it uses hard-coded colors), or redesigning it for pane width.
- A draggable divider, or a third pane.
- Animating the detail swap. Swapping is instant.

## Anti-goals (failure even if it "works")

- Detail screens stacking up as the user taps through movies in split mode, so that Back walks through every movie they looked at.
- In split mode, the status bar icons turning invisible over the light list pane in light mode. Today the detail screen forces light (white) icons, which only suits it when it is full screen over its dark backdrop.
- The back stack emptying, or the app leaving unexpectedly, when back is pressed in split mode. The existing "never pop the root" guard must keep holding.
- Any change in behavior on a phone.

## Constraints

- No new dependencies. Measure the window width with what Compose and the window APIs already in the project provide.
- Navigation 3 stays the single source of truth for what is on screen (`MainActivity`'s back stack). Feature screens still never navigate themselves.
- Follows the existing toolbar and theme work: `MovieAppTheme.colors` (`surface`, `background`, `text`, `textSecondary`) and typography, dark mode included.

## Design

### Where the split lives

The `Scene` and `SceneStrategy` live in **`:app`**, next to `MainActivity`. *(Builder's call: earlier in the conversation this was described as `:core:navigation`, but that module only holds the `NavKey`s and has no Compose dependencies. `:app` is the only user, and it already depends on the design system the placeholder needs.)* `NavDisplay` in `MainActivity` gets the strategy through `sceneStrategies`. The list entry is tagged as the list pane, and the detail entry is tagged as the detail pane.

### When the split is used

The strategy returns a split scene only when the window is at least 840dp wide **and** one of these holds:
- the **top** entry is the movie list. The scene shows list + placeholder.
- the **top** entry is a movie detail **and the entry directly below it** is the movie list. The scene shows list + detail.

In every other case, including a detail that came from Home, it returns nothing, and the normal single-pane display applies.

The scene key is the list entry's key, so a change of detail recomposes the right pane in place instead of animating the whole scene.

### Layout

A `Row`: the list pane gets weight 1 and the detail pane gets weight 2. Between them is a thin vertical divider in a theme color *(builder's call: exact color and width)*. Each pane handles its own top inset. The list's `MovieToolbar` and the detail's floating buttons already pad for the status bar, so behavior under edge-to-edge is unchanged.

### Selecting a movie

When the list asks to open a detail, `MainActivity` first removes a movie detail that is already on top of the list, then adds the new one. On a narrow window the list is never visible while a detail is on top, so this rule never fires there, and phone behavior is unchanged.

### Placeholder

A small composable that fills the detail pane: background `colors.surface`, the message centered in `colors.textSecondary`, with a muted icon above it *(builder's call: which icon)*. The message string lives in `strings.xml` of the module that owns the placeholder.

### Detail screen inside a pane

Status bar icon color is a single window-wide setting, so the two panes can't each have their own. **Decision (user): solid strip.** In split mode:
- The detail screen does **not** force light status bar icons. Icons follow the theme: dark in light mode, light in dark mode.
- The top of the detail pane is a solid strip in `colors.surface`, exactly the status bar's height. The backdrop and the floating back/share buttons start below it, so the backdrop no longer runs under the status bar in split mode.
- Icons are readable across the whole status bar: over the list's surface-colored toolbar on the left, and over the strip on the right.

Full screen, the detail screen is unchanged: the backdrop runs under the status bar and light icons are forced.

The detail screen needs to know whether it is full screen or in a pane, for example through a parameter or a CompositionLocal set by the scene *(builder's call: which)*. **Decision (user, after implementation): the detail's back button is hidden in a pane** and shown only when the detail fills the screen. Share stays on the right. In a pane, system back still pops the detail (goal 4), through the existing `popBackStack` behavior.

## Verification

- Unit tests for the strategy's decision: list on top, detail-over-list, detail-over-Home, and narrow width.
- Unit test for the "replace detail on select" back stack rule.
- On the **Pixel_Tablet_API_30** AVD (already installed), in light and dark mode and in both orientations: open "See all", check the placeholder, tap several movies, press back twice. Check that the status bar icons are readable across the full width (over the list toolbar and over the detail pane's surface strip), and that a full-screen detail still forces light icons over its backdrop.
- On the **Pixel_3a_API_34** phone AVD, in portrait and landscape: confirm nothing changed.
- Fold and unfold isn't available on these AVDs. Resizing the window covers the same code path, through rotating the tablet (portrait Pixel Tablet is 800dp, below the breakpoint) and multi-window if available.

## Left to the builder

- The exact way the window width is read, without new dependencies.
- Divider color and width, placeholder icon, and spacing.
- Whether the placeholder composable lives in `:app`, `:feature:movie` or `:core:designsystem`.
- How the detail screen learns it is in a pane.
