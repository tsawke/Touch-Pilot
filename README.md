# Touch-Pilot

Touch Pilot turns text into a proposed calendar event. The Python command-line demo uses a mock parser and applies normalization and confirmation rules. The Android calendar client lives in [android_calendar_agent](android_calendar_agent/).

## Getting started

In a Python environment, install the dependencies with `python -m pip install 'pydantic>=2' pytz pyperclip`. From the repository root, run `python -m parser.cli --text "Sample meeting"`. The example prints a proposed meeting and a confirmation flag. It does not write to a calendar.

## How to read the result

Compare the output with the [event schema](docs/event_schema.md) and [confirmation policy](docs/confirm_policy.md). The [test cases](docs/test_cases.md) describe intended behavior. The mock parser recognizes a limited set of inputs, so use synthetic examples and check the proposed date and time before testing a calendar write.
