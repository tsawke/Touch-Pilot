# Event JSON Schema

This schema defines the structure for calendar events to be created by the Agent.

```json
{
  "events": [
    {
      "title": "string",
      "start": "ISO8601 string (2025-12-26T09:00:00)",
      "end": "ISO8601 string (2025-12-26T10:00:00)",
      "timezone": "string (e.g. Asia/Shanghai) or null",
      "all_day": "boolean",
      "location": "string or null",
      "description": "string or null",
      "reminders": [
          {
              "method": "alert | email", 
              "minutes": "integer (minutes before event)"
          }
      ],
      "recurrence": "string (RRULE) or null"
    }
  ],
  "assumptions": ["string list of assumptions made by parser"],
  "confidence": "float (0.0 - 1.0)",
  "need_user_confirm": "boolean"
}
```

## Field Details
- **title**: Event title.
- **start/end**: ISO 8601 formatted date-time string. 
    - For non-all-day events: `YYYY-MM-DDTHH:MM:SS`
    - For all-day events: `YYYY-MM-DDTHH:MM:SS` (Time is usually 00:00:00, or handled by `all_day` flag logic).
- **timezone**: IANA Timezone ID. If null, use device default.
- **all_day**: If true, event is all-day.
- **recurrence**: RF5545 RRULE string. Example: `FREQ=WEEKLY;BYDAY=MO,WE`.
- **reminders**: List of reminders. `minutes` is offset before start.
- **assumptions**: List of strings describing defaults applied (e.g. "Defaulted duration to 1 hour", "Assumed year 2025").
- **confidence**: 0.0 to 1.0. Used for confirmation logic.
- **need_user_confirm**: Pre-calculated flag. If true, App *must* pause for review.

## Example
```json
{
  "events": [
    {
      "title": "Weekly Meeting",
      "start": "2025-01-01T10:00:00",
      "end": "2025-01-01T11:00:00",
      "timezone": "Asia/Shanghai",
      "all_day": false,
      "location": "Meeting Room A",
      "description": "Discussing project status",
      "reminders": [{"method":"alert","minutes":10}],
      "recurrence": "FREQ=WEEKLY;BYDAY=MO"
    }
  ],
  "assumptions": [],
  "confidence": 0.95,
  "need_user_confirm": false
}
```
