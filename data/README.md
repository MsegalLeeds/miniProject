# Data

The app stores its data here as CSV files, one per feature (for example
`bookings.csv`). Files are created automatically the first time something is
saved. Use `CsvStore` (in `src/CsvStore.kt`) to read and write them rather than
writing your own file code.

Commit a few rows of realistic example data so the app isn't empty when someone
runs it, but don't commit real personal details.
