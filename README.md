# CmdLine

CmdLine runs a terminal command from a Java program, passes on what the command prints, and returns its exit code. It is the lowest layer of the JavaCSG family: JavaOpenSCAD uses it to start OpenSCAD, and JavaCSG uses JavaOpenSCAD.

This repository belongs to the CSG family in abstractica-org, coordinated by the private project `csgworkshop` (its `PLAN.md` and `survey/2026-12-10/base.md`).

## Status

**Being onboarded** — unchanged since March 2023 and without tests. On Linux and macOS it drops every argument after the first word, so OpenSCAD cannot be started from it there; on Windows it works. Fixing that is the first planned step. (2026-12-10)

## Quick start

```xml
<repositories>
    <repository><id>jitpack.io</id><url>https://jitpack.io</url></repository>
</repositories>
<dependency>
    <groupId>com.github.abstractica-org</groupId>
    <artifactId>CmdLine</artifactId>
    <version>v0.1.0</version>
</dependency>
```

## Documentation

- [Knowledge tree](knowledge/)
- [Open decisions](decisions/)
- [For AI sessions](CLAUDE.md)

## Licence

Apache License 2.0 — see LICENSE. Copyright 2022-2026 Tog Grundtvig.
