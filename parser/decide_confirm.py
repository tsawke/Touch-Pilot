from datetime import datetime
from .models import ParserOutput, Event

CONFIRM_THRESHOLD = 0.75

def is_cross_day(event: Event) -> bool:
    try:
        start_date = event.start.split('T')[0]
        end_date = event.end.split('T')[0] if event.end else start_date
        return start_date != end_date
    except:
        return False

def check_confirmation_rules(output: ParserOutput) -> ParserOutput:
    """
    Applies the Confirmation Policy rules to set `need_user_confirm`.
    """
    reasons = []

    # 1. Multiple Events
    if len(output.events) >= 2:
        reasons.append("Multiple events detected")

    # 2. Recurrence
    if any(e.recurrence for e in output.events):
        reasons.append("Recurrence rule present")

    # 3. Cross-day
    if any(is_cross_day(e) for e in output.events):
        reasons.append("Event spans multiple days")

    # 4. Incomplete/Inferred Time (checked via assumptions)
    # We look for specific keywords in assumptions that indicate guessing
    trigger_keywords = ["inferred", "defaulted", "assumed", "guess"]
    if any(any(k in a.lower() for k in trigger_keywords) for a in output.assumptions):
        reasons.append("Time/Date was inferred/defaulted")

    # 5. Low Confidence
    if output.confidence < CONFIRM_THRESHOLD:
        reasons.append(f"Confidence {output.confidence} is below threshold {CONFIRM_THRESHOLD}")

    # Set Flag
    if reasons:
        output.need_user_confirm = True
        # Optionally append reasons to assumptions for debugging/visibility
        # output.assumptions.extend([f"Confirm trigger: {r}" for r in reasons])
    
    return output
