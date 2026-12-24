User: Meeting with Bob tomorrow at 2pm
Output:
{
  "events": [
    {
      "title": "Meeting with Bob",
      "start": "2025-12-26T14:00:00",
      "end": "2025-12-26T15:00:00",
      "timezone": null,
      "all_day": false,
      "location": null,
      "description": null,
      "reminders": [],
      "recurrence": null
    }
  ],
  "assumptions": ["Inferred date as 2025-12-26", "Defaulted duration to 1 hour"],
  "confidence": 0.8,
  "need_user_confirm": false
}

User: Buy milk
Output:
{
  "events": [
    {
      "title": "Buy milk",
      "start": "2025-12-25T18:00:00",
      "end": "2025-12-25T18:30:00",
      "timezone": null,
      "all_day": false,
      "location": null,
      "description": null,
      "reminders": [],
      "recurrence": null
    }
  ],
  "assumptions": ["Inferred time as this evening", "Defaulted duration to 30 mins"],
  "confidence": 0.6,
  "need_user_confirm": true
}
