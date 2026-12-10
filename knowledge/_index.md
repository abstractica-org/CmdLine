---
type: project-node
summary: "Runs a terminal command from Java and reports its output and exit code; the lowest layer under JavaOpenSCAD and JavaCSG."
---

# cmdline

Runs a terminal command from Java and reports its output and exit code; the lowest layer under JavaOpenSCAD and JavaCSG.

It belongs to the CSG family in abstractica-org, coordinated by the private project `csgworkshop` (its `PLAN.md` and `survey/2026-12-10/base.md`).

## Where things are

- `src/main/java/org/abstractica/cmdline/CmdLine.java` — the one class
  that matters: `runCommand(String cmd)` and
  `runCommand(String cmd, TextOutput out)`, returning the exit code.
- `src/main/java/org/abstractica/base/io/` — a small copy of a generic
  text input/output interface family; only `TextOutput` and
  `TerminalOutput` are used.
- `src/main/java/.../Test.java` — a demo `main` (runs `dir`), in
  `src/main`.

## Shape

It prefixes the command with `cmd.exe /c ` on Windows or `sh -c ` elsewhere and passes the whole string to `Runtime.exec(String)`.

## Known problems (survey, 2026-12-10)

- **Arguments dropped on Linux and macOS** (verified 2026-12-10): `Runtime.exec(String)` splits the string on spaces, so `sh -c` receives only the first word as its script; `runCommand("echo hello world")` prints an empty line.
- **stderr is never read**: messages a command writes there (OpenSCAD writes most of its own there) are lost, and a command that writes a lot to stderr can block.
- No tests; the demo `main` lives in `src/main`; no licence file.

This tree holds what is learned about the library as work on it
proceeds; the survey is the starting point.
