# Confirmation Policy

This document defines when the Calendar Agent must request user confirmation before creating events.

## Trigger Confirmation (Any condition met)

Confirm if ANY of the following are true:

1.  **Multiple Events**: `events.length >= 2`.
2.  **Recurrence**: Any event has `recurrence != null`.
3.  **Cross-Day**: Any event triggers `end.date != start.date` OR (`all_day=true` AND duration > 1 day).
4.  **Incomplete/Inferred Time**:
    - Missing explicit date (e.g. "Tomorrow", "Next Friday").
    - Missing explicit duration (defaulted to 1h).
    - Ambiguous start time.
5.  **Low Confidence**: `confidence < 0.75`.
6.  **Conflicts**: Parser detected conflicting info.

## Auto-Create (All conditions met)

Directly write to calendar ONLY if ALL are true:

1.  **Single Event**: `events.length == 1`.
2.  **No Recurrence**: `recurrence == null`.
3.  **Same Day**: Start and End are on the same calendar date.
4.  **Explicit Time**: Date and Time are explicitly stated in text (or fully resolvable without guessing).
5.  **High Confidence**: `confidence >= 0.75`.

## Implementation
The `decide_confirm.py` module in the parser will apply these rules and set the `need_user_confirm` flag in the output JSON.
The Android App will respect this flag:
- `true`: Show Preview, wait for "Create" tap.
- `false`: Immediately write to Calendar (toast "Event created").
