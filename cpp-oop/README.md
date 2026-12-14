# cpp-oop: Canvas and Figure hierarchy

An abstract `Canvas` with an ASCII implementation, and a hierarchy of `Figure`s that draw themselves through virtual
dispatch (`Rectangle` <- `Square`, `Triangle`, `Circle`). Pictures can be rendered to a stream or saved to a file.

```bash
make test     # 15 tests
make run      # draws examples/scene.txt
build/canvas_demo examples/scene.txt out.txt   # write the picture to a file
```

Scene file format (`#` at the start of a line is a comment, figures are drawn in order):

```
canvas  <width> <height> [fill-char]
square  <x> <y> <side> <symbol>
rectangle <x> <y> <width> <height> <symbol>
triangle  <x> <y> <height> <symbol>
circle    <cx> <cy> <radius> <symbol>
```

Example output of `make run`:

```
|==============================|
|..............................|
|..########....................|
|..########....@@@.............|
|..########....@@@...*.........|
|..########....@@@...**........|
|........o...........***.......|
|......ooooo.........****......|
|......ooooo.........*****.....|
|.....ooooooo........******....|
|......ooooo...................|
|......ooooo...................|
|........o.....................|
|==============================|
```

Design notes: figures clip against the canvas instead of failing; `Canvas` copies are allowed but the class is abstract;
parse errors report the offending line number.
