# UniLeeds+

A web app to replace the UniLeeds app, built for the COMP2850 Software
Engineering mini project. It brings the things students and staff actually need
into one place that works on phones and laptops.

This is a minimum viable product (MVP): each team member builds one small,
tested feature. Data is stored in CSV files in `data/` instead of a real
database.

## Who it's for

Undergraduates, postgraduates, lecturers and support staff. Our personas and
user stories are on the [wiki](../../wiki) (and the originals are in
`userStories/`).

## How to run it

You need a JDK installed (the same setup as the Ktor lab tasks). The first run
downloads the Kotlin toolchain, so it takes a while.

```bash
./run            # macOS / Linux
run.bat          # Windows
```

Then open <http://localhost:8080>.

## How to run the tests

```bash
./kotlin test    # macOS / Linux
kotlin.bat test  # Windows
```

## Project layout

```
src/
  Application.kt      starts the server
  Routing.kt          home page + registers each feature's routes
  Features.kt         list of features shown on the home page
  CsvStore.kt         shared helper for reading/writing CSV files
  <Feature>Routes.kt  one file per feature (add yours)
resources/
  templates/base.peb  shared layout - every page extends this
  templates/home.peb  home page
  templates/<feature>/  one folder of templates per feature
test/                 Kotest tests, one file per feature
data/                 CSV files the app reads and writes
userStories/          original persona and user story files
```

## Features

| Feature | Owner | Status |
|---|---|---|
| Timetable | Zak ([@Zak06123](https://github.com/Zak06123)) | In progress |
| Log in | Jonathan ([@CodePy3](https://github.com/CodePy3)) | Not started |
| Alerts | Marc ([@MsegalLeeds](https://github.com/MsegalLeeds)) | Awaiting Merge |
| Settings and portal | Ollie ([@OllieRae-Moore](https://github.com/OllieRae-Moore)) | Not started |

## Known issues

- No login: anyone can see and submit anything. This is fine for the MVP.
- CSV storage is not suitable for many users at once.

## Next steps

_To fill in at the end of the project._

## Working on this project

Read [CONTRIBUTING.md](CONTRIBUTING.md) before you start, and check your work
against the [definition of done](docs/DEFINITION_OF_DONE.md) before you open a
pull request.
