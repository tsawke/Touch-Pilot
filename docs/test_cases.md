# Test Cases

## Case 1: Simple Explicit (Auto-write)
**Input**: "Meeting with Bob on 2025-12-28 at 2pm for 1 hour"
**Expected**:
- Events: 1
- Title: "Meeting with Bob"
- Start: "2025-12-28T14:00:00"
- End: "2025-12-28T15:00:00"
- Confirm: `false`

## Case 2: Implicit Date (Confirm)
**Input**: "Lunch tomorrow at 12"
**Expected**:
- Events: 1
- Start: [Tomorrow's Date]T12:00:00
- Assumptions: ["Inferred date as tomorrow"]
- Confirm: `true` (Rule 4)

## Case 3: Default Duration (Confirm)
**Input**: "Call Alice at 4pm"
**Expected**:
- Events: 1
- Start: [Next occurrence]T16:00:00
- End: [Start + 60m]
- Assumptions: ["Defaulted duration to 60m", "Inferred date"]
- Confirm: `true` (Rule 4)

## Case 4: Recurrence (Confirm)
**Input**: "Weekly team sync every Monday at 10am"
**Expected**:
- Events: 1
- Recurrence: "FREQ=WEEKLY;BYDAY=MO"
- Confirm: `true` (Rule 2)

## Case 5: Multiple Events (Confirm)
**Input**: "Gym at 6pm today, Dinner at 8pm"
**Expected**:
- Events: 2
- Confirm: `true` (Rule 1)

## Case 6: All Day (Auto-write if explicit date)
**Input**: "Holiday on 2025-12-25"
**Expected**:
- Events: 1
- AllDay: `true`
- Start: "2025-12-25..."
- Confirm: `false` (if date is explicit)

## Case 7: All Day Implicit (Confirm)
**Input**: "Holiday tomorrow"
**Expected**:
- Events: 1
- AllDay: `true`
- Assumptions: ["Inferred date"]
- Confirm: `true`

## Case 8: Complex/Low Confidence (Confirm)
**Input**: "Meeting sometime next week maybe tuesday morning"
**Expected**:
- Events: 1
- Title: "Meeting"
- Confidence: < 0.75
- Confirm: `true`

## Case 9: Reminders
**Input**: "Dentist on 2025-12-30 at 10am, remind me 1 day before"
**Expected**:
- Reminders: [{"minutes": 1440, "method": "alert"}]
- Confirm: `false` (if otherwise simple)

## Case 10: Full Detail (Auto-write)
**Input**: "Flight to NYC on 2025-12-29 08:00 to 11:00"
**Expected**:
- Title: "Flight to NYC"
- Start: "2025-12-29T08:00:00"
- End: "2025-12-29T11:00:00"
- Confirm: `false`
