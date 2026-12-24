from datetime import datetime, timedelta
import pytz
from typing import List, Optional
from .models import Event, ParserOutput

DEFAULT_DURATION_MINUTES = 60
# In a real app, this might come from the device or user config.
# For MVP, we'll default to system local or a fixed one if not provided.
DEFAULT_TIMEZONE = "Asia/Shanghai" 

def normalize_event(event: Event, assumptions: List[str]) -> Event:
    """
    Applies defaults and normalizations to a single event.
    Modifies the event in-place or returns a new one.
    Strings appended to 'assumptions' list.
    """
    
    # 1. Handle Timezone
    if not event.timezone:
        event.timezone = DEFAULT_TIMEZONE
        # assumptions.append(f"Defaulted timezone to {DEFAULT_TIMEZONE}") 
        # (Optional: don't clutter assumptions if it's a safe default)
        
    # 2. Handle missing End time
    if event.start and not event.end and not event.all_day:
        try:
            start_dt = datetime.fromisoformat(event.start)
            end_dt = start_dt + timedelta(minutes=DEFAULT_DURATION_MINUTES)
            event.end = end_dt.isoformat()
            assumptions.append(f"Defaulted duration to {DEFAULT_DURATION_MINUTES} minutes")
        except ValueError:
            pass # Start format might be invalid, let validation catch it later
            
    # 3. Handle relative dates or missing years (Simple heuristic if LLM left it vague)
    # Ideally the LLM should resolve "tomorrow" to a date, but if we see placeholders:
    # This logic is usually handled better by the LLM, but here we can enforce format.
    
    return event

def normalize_output(output: ParserOutput) -> ParserOutput:
    """
    Run normalization on all events in the output.
    """
    for event in output.events:
        normalize_event(event, output.assumptions)
    return output
