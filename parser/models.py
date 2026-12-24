from typing import List, Optional
from pydantic import BaseModel, Field

class Reminder(BaseModel):
    method: str = Field(..., description="Method of reminder (alert, email)")
    minutes: int = Field(..., description="Minutes before the event to remind")

class Event(BaseModel):
    title: str = Field(..., description="Title of the event")
    start: str = Field(..., description="ISO 8601 start time")
    end: str = Field(..., description="ISO 8601 end time")
    timezone: Optional[str] = Field(None, description="IANA Timezone")
    all_day: bool = Field(False, description="Is it an all-day event?")
    location: Optional[str] = Field(None, description="Location of the event")
    description: Optional[str] = Field(None, description="Description or notes")
    reminders: List[Reminder] = Field(default_factory=list, description="List of reminders")
    recurrence: Optional[str] = Field(None, description="RRULE string for recurrence")

class ParserOutput(BaseModel):
    events: List[Event] = Field(default_factory=list)
    assumptions: List[str] = Field(default_factory=list, description="List of assumptions made")
    confidence: float = Field(..., description="Confidence score 0.0-1.0")
    need_user_confirm: bool = Field(False, description="Whether user confirmation is required")
