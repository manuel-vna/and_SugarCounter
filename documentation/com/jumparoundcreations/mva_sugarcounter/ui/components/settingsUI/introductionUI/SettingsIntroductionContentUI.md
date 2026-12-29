The implementation is quite clever because it uses standard Compose layout mechanisms to draw the numbered circles on top of the screenshots. The screenshot itself remains completely unchanged.

The two functions have separate responsibilities:

- **`AnnotatedScreenshot()`** determines **where** the circles appear and how large they should be.
- **`ScreenshotMarker()`** determines **what** the circles look like and which number they contain.

Let's go through both functions step by step.

# 1. AnnotatedScreenshot()

## Step 1 — Loading the screenshot

```kotlin
val screenshot = painterResource(screenshotId)
```

This loads the screenshot from your drawable resources into a `Painter`.

Besides allowing Compose to display the image, the `Painter` gives you access to its original dimensions through:

```kotlin
screenshot.intrinsicSize.width
screenshot.intrinsicSize.height
```

These dimensions become important in the next step.

## Step 2 — Creating the container

```kotlin
BoxWithConstraints(
    modifier =
        Modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .padding(12.dp)
            .aspectRatio(
                screenshot.intrinsicSize.width /
                    screenshot.intrinsicSize.height
            )
            .clip(RoundedCornerShape(8.dp)),
)
```

You are probably already familiar with a regular `Box`. Unlike a `Column` or `Row`, a `Box` allows you to place composables on top of each other.

Conceptually, this is what happens here:

```text
        Layer 3          ③     ④

        Layer 2       ①     ②

        Layer 1     ┌───────────────┐
                    │               │
                    │  Screenshot   │
                    │               │
                    └───────────────┘
```

`BoxWithConstraints` provides an additional capability. It allows its content to access the layout constraints, including these two properties:

```kotlin
maxWidth
maxHeight
```

Both are available as `Dp` values.

**This is one of the key elements of the entire implementation.** It allows you to calculate the marker positions based on the displayed screenshot dimensions.

Let's also examine the individual modifiers.

| Modifier | Purpose |
|---|---|
| `.widthIn(max = 480.dp)` | Limits the width, particularly on larger screens such as tablets. |
| `.fillMaxWidth()` | Uses the available width within that limit. |
| `.padding(12.dp)` | Adds space around the screenshot. |
| `.aspectRatio(...)` | Preserves the original proportions of the screenshot. |
| `.clip(RoundedCornerShape(8.dp))` | Gives the screenshot container rounded corners. |

### Why is `aspectRatio()` particularly important?

Imagine your original screenshot has the following dimensions.

```text
Width  = 1080 px
Height = 2160 px
```

The calculation would be:

```kotlin
1080f / 2160f = 0.5f
```

If the available display width for the screenshot is `300.dp`, Compose calculates a height of `600.dp` to maintain that ratio.

```text
Original screenshot        Displayed screenshot

      1080 px                    300 dp
    ┌──────────┐               ┌──────┐
    │          │               │      │
    │          │               │      │
    │          │               │      │
2160│          │            600│      │
 px │          │             dp│      │
    │          │               │      │
    │          │               └──────┘
    │          │
    └──────────┘
```

This ensures that the relative positions of individual UI elements within the screenshot remain consistent when it is resized.

## Step 3 — Displaying the screenshot

```kotlin
Image(
    painter = screenshot,
    contentDescription = screenshotDescription,
    modifier = Modifier.matchParentSize(),
)
```

`matchParentSize()` makes the image occupy the size of its parent `BoxWithConstraints`.

Since the parent already has the screenshot's aspect ratio, the image fits the container.

The `Image` is also the first composable declared inside the box. Compose draws subsequent children on top of it by default.

That is how the screenshot becomes the background for the markers.

## Step 4 — Calculating the diameter of the circles

```kotlin
val diameter = maxWidth * 0.08f
```

Each circle's diameter is **8% of the displayed screenshot width**.

For example:

| Screenshot width | Calculation | Circle diameter |
|---:|---:|---:|
| 250.dp | 250 × 0.08 | 20.dp |
| 300.dp | 300 × 0.08 | 24.dp |
| 350.dp | 350 × 0.08 | 28.dp |
| 400.dp | 400 × 0.08 | 32.dp |

This allows the circles to grow and shrink proportionally with the screenshot.

The value `0.08f` is simply a design decision. You could change it to `0.10f` if you wanted larger circles.

## Step 5 — Iterating through the screenshot hints

```kotlin
hints.forEachIndexed { index, hint ->
```

This is where the data from your other file, `SettingsIntroductionScreenshotHints.kt`, comes into play.

For example, your counter screenshot contains these entries:

```kotlin
ScreenshotHint(0.105f, 0.082f, R.string.counter_hint_date),
ScreenshotHint(0.573f, 0.082f, R.string.counter_hint_barcode),
ScreenshotHint(0.091f, 0.187f, R.string.counter_hint_product),
ScreenshotHint(0.500f, 0.270f, R.string.counter_hint_method),
```

The first two parameters represent relative coordinates within the screenshot.

| Hint | X coordinate | Y coordinate | Number |
|---|---:|---:|---:|
| Date | 10.5% | 8.2% | 1 |
| Barcode | 57.3% | 8.2% | 2 |
| Product | 9.1% | 18.7% | 3 |
| Method | 50% | 27% | 4 |

The coordinate system starts in the upper-left corner.

```text
(0,0)                              (1,0)
  ┌──────────────────────────────────┐
  │                                  │
  │   ①                ②             │
  │                                  │
  │  ③                               │
  │                                  │
  │                ④                 │
  │                                  │
  │                                  │
  │                + (0.5, 0.5)      │
  │                                  │
  │                                  │
  │                                  │
  │                                  │
  │                                  │
  └──────────────────────────────────┘
(0,1)                              (1,1)

       X increases towards the right →
       Y increases downwards         ↓
```

These are called **normalized coordinates** because they describe positions using values between `0` and `1`.

For example:

```kotlin
x = 0.5f
y = 0.5f
```

Always represents the center of the screenshot, regardless of its displayed dimensions.

Compose doesn't automatically recognize the date field or barcode button in your screenshot. Their positions have been explicitly defined in your `ScreenshotHint` objects.

## Step 6 — Placing each circle

This is probably the most interesting part of the implementation.

```kotlin
ScreenshotMarker(
    number = index + 1,
    diameter = diameter,
    modifier =
        Modifier.absoluteOffset(
            x = maxWidth * hint.x - diameter / 2,
            y = maxHeight * hint.y - diameter / 2,
        ),
)
```

Let's break this down using your actual first screenshot hint.

```kotlin
ScreenshotHint(
    0.105f,
    0.082f,
    R.string.counter_hint_date,
)
```

Assume that our displayed screenshot has the following hypothetical dimensions:

```kotlin
maxWidth = 300.dp
maxHeight = 600.dp
diameter = 24.dp
```

### Step 6.1 — Determining the number

```kotlin
number = index + 1
```

`forEachIndexed` starts counting at zero.

```text
index = 0 → number = 1
index = 1 → number = 2
index = 2 → number = 3
```

Adding one gives us human-readable numbering.

### Step 6.2 — Calculating the target position

Let's temporarily ignore the subtraction of `diameter / 2`.

```kotlin
x = maxWidth * hint.x
y = maxHeight * hint.y
```

With our example values:

```kotlin
x = 300.dp * 0.105f
  = 31.5.dp

y = 600.dp * 0.082f
  = 49.2.dp
```

We now know that the center of our first marker should be located:

- `31.5.dp` from the left edge.
- `49.2.dp` from the top edge.

### Step 6.3 — Why subtract `diameter / 2`?

This is the slightly tricky mathematical part.

When positioning a composable using `absoluteOffset()` from the upper-left alignment, Compose positions its **upper-left corner**.

However, we want the **center of the circle** to be located at the specified coordinates.

Without subtracting half the diameter, we would get this:

```text
Without correction

 Target position
       ↓
       +───────────┐
       │   ╭───╮   │
       │  │  1  │  │
       │   ╰───╯   │
       └───────────┘
```

The entire circle would be shifted to the right and downwards.

To compensate for that, we move the marker upwards and to the left by its radius.

```text
With correction

       ┌───────────┐
       │   ╭───╮   │
       │  │  1  │  │ ← Target position at center
       │   ╰───╯   │
       └───────────┘
```

Since the radius of a circle is half its diameter:

```kotlin
radius = diameter / 2
       = 24.dp / 2
       = 12.dp
```

We can now calculate the final position:

```kotlin
x = 31.5.dp - 12.dp
  = 19.5.dp

y = 49.2.dp - 12.dp
  = 37.2.dp
```

The result is a circle whose upper-left bounding corner is located at `(19.5, 37.2)` and whose center is located exactly at `(31.5, 49.2)`.

That explains the complete formula:

```kotlin
x = maxWidth * hint.x - diameter / 2
y = maxHeight * hint.y - diameter / 2
```

Or, written a little more verbosely for learning purposes:

```kotlin
val centerX = maxWidth * hint.x
val centerY = maxHeight * hint.y

val radius = diameter / 2

val offsetX = centerX - radius
val offsetY = centerY - radius

ScreenshotMarker(
    number = index + 1,
    diameter = diameter,
    modifier = Modifier.absoluteOffset(
        x = offsetX,
        y = offsetY,
    ),
)
```

This is mathematically equivalent to your existing implementation.

### Step 6.4 — Why `absoluteOffset()` instead of `offset()`?

An interesting detail is the choice of modifier.

```kotlin
Modifier.absoluteOffset()
```

The difference becomes relevant when supporting right-to-left languages such as Arabic.

| Modifier | Horizontal offset behavior |
|---|---|
| `offset()` | Respects the layout direction and reverses the horizontal offset in RTL layouts. |
| `absoluteOffset()` | Always applies positive horizontal offsets towards the right. |

Since the screenshot is a fixed image, using physical coordinates makes sense.

One small caveat is that `BoxWithConstraints` defaults to `Alignment.TopStart`, which itself changes in RTL layouts. For complete RTL independence, the box would also need `contentAlignment = AbsoluteAlignment.TopLeft`. Your currently supported languages are all left-to-right.

# 2. ScreenshotMarker()

Now that we understand how the position is determined, let's look at how the actual purple circle is created.

```kotlin
@Composable
private fun ScreenshotMarker(
    number: Int,
    diameter: Dp,
    modifier: Modifier = Modifier,
)
```

The function receives three pieces of information.

| Parameter | Responsibility |
|---|---|
| `number` | Which number should appear inside the circle. |
| `diameter` | How large the circle should be. |
| `modifier` | Allows the caller to control positioning and other layout behavior. |

Notice that this function knows absolutely nothing about screenshots or coordinates. That makes it reusable.

## Step 1 — Creating the Box

```kotlin
Box(
    modifier =
        modifier
            .size(diameter)
            .background(Color(0xFF493596), CircleShape)
            .border(1.dp, Color.White, CircleShape),
    contentAlignment = Alignment.Center,
)
```

Let's build this box one modifier at a time.

### `.size(diameter)`

```kotlin
modifier.size(diameter)
```

This creates a square with equal width and height.

Assuming a diameter of `24.dp`:

```text
         24.dp
      ┌─────────┐
      │         │
24.dp │         │
      │         │
      └─────────┘
```

### `.background(Color(0xFF493596), CircleShape)`

```kotlin
.background(Color(0xFF493596), CircleShape)
```

This draws a purple circular background inside the square.

The color consists of four hexadecimal components:

| Component | Value |
|---|---|
| Alpha | `FF` — fully opaque |
| Red | `49` |
| Green | `35` |
| Blue | `96` |

`CircleShape` ensures that the background is drawn as a circle.

The underlying layout remains a square. Only the background is circular.

### `.border(1.dp, Color.White, CircleShape)`

```kotlin
.border(1.dp, Color.White, CircleShape)
```

This adds a white circular border with a thickness of `1.dp`.

The border helps distinguish the purple marker from the screenshot underneath it.

### `contentAlignment = Alignment.Center`

```kotlin
contentAlignment = Alignment.Center
```

This tells the `Box` to center its child composable both horizontally and vertically.

The child composable is the `Text` containing the number.

## Step 2 — Calculating the font size

```kotlin
val labelSize = with(LocalDensity.current) {
    (diameter * 0.55f).toSp()
}
```

The font size is calculated based on **55% of the circle's diameter**.

For example:

```kotlin
diameter = 24.dp

diameter * 0.55f = 13.2.dp
```

However, Compose expects font sizes to be specified in `Sp`, whereas the diameter is expressed in `Dp`.

That explains the use of:

```kotlin
with(LocalDensity.current) {
    ...
}
```

`LocalDensity.current` provides access to the device's density and font scaling information, allowing Compose to perform the conversion.

The `.toSp()` conversion keeps the rendered text size proportional to the circle, compensating for the user's font scaling setting. This helps the number fit inside the marker, although it also means the number won't grow independently when the user increases their system font size.

## Step 3 — Displaying the number

```kotlin
Text(
    text = number.toString(),
    color = Color.White,
    fontWeight = FontWeight.Bold,
    fontSize = labelSize,
    lineHeight = labelSize,
)
```

This creates the white number inside the purple circle.

| Property | Purpose |
|---|---|
| `number.toString()` | Converts the integer into displayable text. |
| `Color.White` | Creates contrast against the purple background. |
| `FontWeight.Bold` | Improves readability. |
| `fontSize = labelSize` | Scales the number with the circle. |
| `lineHeight = labelSize` | Keeps the text line compact within the circle. |

The surrounding `Box` takes care of centering the number.

# 3. How the Modifier connects both functions

There is one more detail that is particularly useful for understanding Compose in general.

Inside `AnnotatedScreenshot()` you call:

```kotlin
ScreenshotMarker(
    number = index + 1,
    diameter = diameter,
    modifier = Modifier.absoluteOffset(
        x = maxWidth * hint.x - diameter / 2,
        y = maxHeight * hint.y - diameter / 2,
    ),
)
```

Inside `ScreenshotMarker()` you then use:

```kotlin
modifier =
    modifier
        .size(diameter)
        .background(Color(0xFF493596), CircleShape)
        .border(1.dp, Color.White, CircleShape)
```

Notice the lowercase `modifier` at the beginning of the chain.

This is the modifier passed into the function by its caller. The function extends that existing modifier chain.

Effectively, the resulting modifier looks like this:

```kotlin
Modifier
    .absoluteOffset(
        x = maxWidth * hint.x - diameter / 2,
        y = maxHeight * hint.y - diameter / 2,
    )
    .size(diameter)
    .background(Color(0xFF493596), CircleShape)
    .border(1.dp, Color.White, CircleShape)
```

This is a very useful example of why reusable composables commonly have a parameter like:

```kotlin
modifier: Modifier = Modifier
```

It allows the parent composable to influence the child's layout while the child remains responsible for its own appearance.

# 4. Why you can reuse ScreenshotMarker() below the screenshot

You may have noticed that `ScreenshotGuide()` also contains this call:

```kotlin
ScreenshotMarker(index + 1, 24.dp)
```

Here, you don't pass a modifier.

Consequently, the default parameter is used:

```kotlin
modifier: Modifier = Modifier
```

There is no `absoluteOffset()` applied, so the surrounding `Row` determines the position of the marker.

This allows you to use precisely the same composable in two different situations.

| | On the screenshot | Below the screenshot |
|---|---|---|
| Position | Calculated from coordinates | Determined by the `Row` |
| Diameter | 8% of screenshot width | Fixed at `24.dp` |
| Appearance | Purple circle with white number | Purple circle with white number |
| Number | `index + 1` | `index + 1` |

Because both loops iterate over the same list of hints in the same order, the numbers automatically correspond to their explanations.

# 5. How to determine coordinates for a new marker

If you want to add another marker yourself, you can calculate its normalized coordinates using an image editor that displays the cursor's pixel position.

For example, imagine the following:

```text
Original screenshot width  = 1080 px
Original screenshot height = 2160 px

Desired marker center X = 810 px
Desired marker center Y = 540 px
```

Calculate:

```kotlin
x = 810f / 1080f   // 0.75f
y = 540f / 2160f   // 0.25f
```

Your new entry would be:

```kotlin
ScreenshotHint(
    0.75f,
    0.25f,
    R.string.your_new_hint,
)
```

The circle would appear 75% across the screenshot and 25% down from the top, regardless of the screen size.

---

**The most important takeaway** is that the entire implementation relies on three relatively simple concepts working together:

1. **Layering** using `BoxWithConstraints` to place composables on top of an image.
2. **Relative positioning** using normalized coordinates multiplied by the displayed image dimensions.
3. **Center correction** by subtracting the circle's radius from its target coordinates.

Everything else is ordinary Compose styling and modifier chaining.

No changes to your code were necessary for this explanation.