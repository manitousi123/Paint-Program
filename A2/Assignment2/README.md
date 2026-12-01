# Paint — Assignment 2

> **⚠️ PROPRIETARY — ALL RIGHTS RESERVED**
>
> This code is the property of the **University of Toronto (UofT)**. It was produced as
> coursework and is **not** open source. No licence is granted to anyone.
>
> You may **not** fork, copy, clone, download, reproduce, modify, distribute, publish,
> submit, or otherwise use this code or any part of it, in whole or in part, for any
> purpose, without prior written permission from the University of Toronto.
>
> Copying this work for your own coursework is an academic offence under the
> University of Toronto *Code of Behaviour on Academic Matters*.

---

## About

A JavaFX paint program. Users can draw shapes, lines, arrows, freehand squiggles and
text, then select, move, resize, rotate, cut/copy/paste, and undo/redo their changes.
The program also has accessibility features such as zoom, keyboard-only drawing and a
dark mode.

## Features

- **Drawing tools:** rectangle, square, oval, circle, triangle, straight line, arrow,
  squiggle (freehand) and text box
- **Colour dropper:** pick up a colour from the drawing
- **Select tool:** move, resize (Shift keeps proportions on corners) and rotate
  (Shift snaps to 15°) shapes; lines and arrows have endpoint handles
- **Cut / Copy / Paste:** pasted copies are offset so they do not overlap exactly
- **Undo / Redo / Clear:** every change is a command and can be undone; Clear also
  wipes the history
- **Text tool:** click or drag to create a box; font, size, bold, italic, underline,
  text colour and background. Ctrl/Cmd+Enter finishes, Escape cancels
- **Zoom:** 25% to 400% from the controls in the bottom right
- **Keyboard drawing:** with "Keyboard drawing" on, arrow keys move a cursor
  (Shift moves 10), Enter/Space starts and finishes a shape, Escape cancels
- **Dark mode:** toggle on the right side of the ribbon

## Requirements

- JDK 22
- Maven (the included wrapper `mvnw` works) — JavaFX 22.0.1 is pulled in by Maven

## Running

The simplest way is from IntelliJ IDEA:

1. Open the `A2/Assignment2` folder as a Maven project.
2. Run `cs.utoronto.utm.assignment2.paint.Paint` (its `main` method starts the program).

Building from the command line:

```bash
cd A2/Assignment2
./mvnw clean compile
```

Note: `./mvnw javafx:run` launches the template `HelloApplication` configured in
`pom.xml`, not the paint program.

## Project structure

```
A2/
├── members.txt                    team members
└── Assignment2/
    ├── pom.xml
    ├── finalArchitecture/         architecture and design pattern notes
    ├── scrum/                     backlogs, sprint notes and scrum meetings
    └── src/main/
        ├── java/cs/utoronto/utm/assignment2/
        │   ├── paint/             the paint program (model, view, tools, commands)
        │   └── scribble/          starter scribble example
        └── resources/…/paint/paint.css
```

The program follows MVC: `PaintModel` holds the list of shapes, the view classes redraw
it, and each drawing mode is a `DrawingTool` controller. All changes go through
`Command` objects so they can be undone. See
[`finalArchitecture/architecture.txt`](finalArchitecture/architecture.txt) for details.

## Authors

Sharone Abhilash, Belal Ibrahim and Mani Tousi-Panah — University of Toronto Mississauga.

## Copyright

Copyright © 2026 University of Toronto. All rights reserved.

This repository and all of its contents are the property of the University of Toronto.
No permission is granted to fork, copy, reproduce, modify, distribute or use any part of
this code. Unauthorized use is prohibited.
