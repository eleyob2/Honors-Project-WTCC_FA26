# MindMetrics Honors Project

MindMetrics is a local Java desktop application for recording daily habits and examining how missing records affect summaries. Multiple people can create or log in to local profiles using unique user IDs. Each profile has its own saved records and analysis. It is an educational reflection tool, not a medical product. Its output is descriptive and does not diagnose, treat, or recommend care.

## Honors inquiry

**Question:** How do missing or unevenly logged days affect weekly habit summaries, and how can a tracker make that uncertainty clear?

The built-in study uses the records belonging to the currently logged-in profile as its comparison baseline, then masks rows under three patterns: scattered records, weekends, and the latest seven records. For sleep, exercise, water, study, stress, and mood, it compares the baseline average, the average of available records, and an average that treats masked records as zero. It reports coverage and each method's absolute difference from that profile's baseline. This is a controlled masking exercise; it does not establish values for unknown days or represent other people.

The study does not claim that a coverage-aware average corrects bias. When missingness follows a pattern, the average of the remaining days may still differ from the full-data reference. The report makes that limitation visible instead of filling in guessed values.

## Features

- Add, edit, view, and delete one daily record per date.
- Validate dates and reasonable numeric ranges.
- Create an account with a unique user ID or log in to an existing account.
- Keep each user's records in a separate, versioned CSV file at `data/users/<user-id>/mindmetrics.csv`.
- Log out to return to the account screen; saved records remain available the next time that user logs in.
- Show a rolling seven-day summary with logged-day coverage.
- Run a missing-data comparison using only the currently logged-in user's records.
- Keep profiles and records local. The app does not transmit data.

## Accounts and saved data

Choose **Create account** and enter a display name plus a unique ID, or select an existing profile and log in with its ID. IDs are 3-20 letters, numbers, hyphens, or underscores; they are case-insensitive and stored in lowercase. Each profile's files live in `data/users/<user-id>/`. Record changes are saved immediately. **Log out** returns to the account screen without deleting the profile or its records.

These are local profiles, not secure sign-in accounts: IDs are not passwords, and the saved files are not encrypted.

## Run

Requires Java 17 or newer. From the workspace root, compile and start the application:

```powershell
javac -d MindMetrics_Honors/out MindMetrics_Honors/src/main/java/mindmetrics/*.java
java -cp MindMetrics_Honors/out mindmetrics.MindMetricsApp
```

On the first launch, if `data/mindmetrics.csv` exists and no accounts have been created, MindMetrics imports those records into an account with ID `legacy` and display name `Imported data`. The original CSV is preserved. New records are saved under that account's folder. Each account CSV has a version header and ISO dates (`YYYY-MM-DD`); malformed rows are reported instead of silently skipped. Keep backups before manually changing saved files.

## Design

- `UserAccount` represents a local profile with a unique, case-insensitive ID and display name.
- `UserAccountRepository` creates and loads profiles, lists existing accounts, and resolves each account's separate CSV path.
- `DailyLog` is an immutable, validated model.
- `LogRepository` owns CSV persistence and format validation.
- `TrackerService` manages records by date and coordinates storage.
- `WeeklyAnalytics` produces descriptive summaries.
- `MissingDataStudy` masks the current user's records for comparison.
- `MindMetricsApp` provides the Swing login/account-switching and tracking interface. Changes to records are saved immediately.

The UML diagram shows these classes and their main relationships: [View UML diagram](UML_Diagram.svg).

![MindMetrics UML class diagram](UML_Diagram.svg)

The `CSC-151_Capstone` GUI and user-profile workflow informed this project's account selection, profile creation, and logout flow. MindMetrics stores each profile's daily data separately. For this domain, a single daily record composes all measures; separate subclasses for sleep, exercise, and study would split fields that belong to the same date.

## Evaluation plan

Use one account's CSV records as a reference set. For each masking pattern and metric, the app calculates the absolute difference between each reported average and the unmasked reference average, along with coverage. Discuss where the observed average shifts and why zero-filling changes the result. That account's file is only a comparison baseline: masking it cannot tell us what unrecorded days would have contained. Describe this limit when presenting results.

## Privacy and interpretation

Daily habit and mood ratings can be personal. Profiles and records are stored in local files and are not encrypted. User IDs select profiles but are not passwords or secure authentication; anyone with access to the computer and data folder may be able to read them. Do not use this app for sensitive information on a shared device. Ratings are subjective self-reports. A relationship in a small set of records does not establish cause and effect. The app does not provide clinical guidance.
