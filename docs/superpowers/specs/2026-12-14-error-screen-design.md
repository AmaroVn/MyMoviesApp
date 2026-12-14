# Default error screen — design

## Intent
Add a reusable full-screen error state to the design system so any feature can show it when
something fails. This is the first step: no screen shows errors today, and using it in the
features comes later.

## Decisions (user)
- The screen lives in `:core:designsystem` as a composable.
- It has an optional centered icon, a title and a subtitle (both with default text), a toolbar
  with a back button, and two optional buttons at the bottom: **retry** and **OK**.
- The approved design (below) was accepted as proposed. That includes the default icon, which
  you hide by passing `null`.

## Goals
`MovieErrorScreen` in package `com.andura.designsystem.error` (file
`core/designsystem/src/main/java/com/andura/designsystem/error/MovieErrorScreen.kt`):

```kotlin
@Composable
fun MovieErrorScreen(
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Outlined.ErrorOutline,   // null = no icon
    title: String = stringResource(R.string.error_default_title),
    subtitle: String = stringResource(R.string.error_default_subtitle),
    toolbarTitle: String? = null,
    onBackClick: (() -> Unit)? = null,   // shows the toolbar back button
    onRetryClick: (() -> Unit)? = null,  // shows the retry button
    onOkClick: (() -> Unit)? = null,     // shows the OK button
    retryLabel: String = stringResource(R.string.error_retry),
    okLabel: String = stringResource(R.string.error_ok)
)
```

- **Default text:** the first `res/values/strings.xml` in `:core:designsystem`:
  - `error_default_title` = "Something went wrong"
  - `error_default_subtitle` = "We couldn't load this right now. Check your connection and try again."
  - `error_retry` = "Try again"
  - `error_ok` = "OK"
- **Layout:**
  - `MovieToolbar(title = toolbarTitle, onBackClick = onBackClick)` sits at the top. With
    neither argument passed it still shows the empty bar, which keeps the status bar inset.
  - In the middle, centered vertically and horizontally: the icon (64dp, `colors.secondary`),
    then the title (`title01Style`, `colors.text`), then the subtitle (`bodyText02Style`,
    `colors.textSecondary`). The text is center-aligned, and this area scrolls when the content
    doesn't fit.
  - At the bottom: full-width stacked buttons with `spacing8` between them and `spacing16`
    padding, above the navigation bar inset.
    - Retry is a filled button on top, in `colors.secondary`.
    - OK is an outlined button below it.
    - Each shows only when its callback isn't null. With neither, there's no bottom area.
- **Theme:** only `MovieAppTheme` colors, typography and dimens, with the background in
  `colors.surface`, so light and dark mode both work.
- **Accessibility:** the icon is decorative (`contentDescription = null`), because the title
  carries the meaning.

## Non-goals
- Using it in any feature screen.
- Mapping errors to messages (network vs server).

## Approaches
1. **One composable with nullable callbacks (chosen).** This matches how `MovieToolbar` already
   handles optional parts: `null` hides them. It's one call site for features.
2. Slot-based: pass the icon and buttons as composable lambdas. That's more flexible, but every
   caller rebuilds the same buttons, which works against having one default error screen.
3. A state object (`ErrorScreenState`): extra indirection with no benefit for a stateless
   component.

## Verification
- Previews in light and dark for: all options, no icon, retry only, and no buttons.
- An instrumented Compose test (`MovieErrorScreenTest`) checks that:
  - the default texts show;
  - the custom texts show;
  - each button and the back button only appear when their callback is passed;
  - taps call the right callback;
  - `icon = null` shows no icon.
- `./gradlew detekt` passes with no new baseline entries.

## Left to the builder
The exact test tags or semantics used to find the icon, and the internal private composables.
