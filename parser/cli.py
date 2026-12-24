import argparse
import json
import sys
import pyperclip
from datetime import datetime
from .models import ParserOutput, Event
from .normalize import normalize_output
from .decide_confirm import check_confirmation_rules

# Mock LLM response for MVP (since we don't have a live API connection in this environment yet)
# In valid implementation this would call `parse_llm.py`
def mock_llm_parse(text: str) -> ParserOutput:
    # return a dummy response based on text content for testing
    if "meeting" in text.lower():
        now = datetime.now()
        return ParserOutput(
            events=[Event(
                title="Meeting",
                start=now.replace(hour=14, minute=0, second=0).isoformat(),
                end=now.replace(hour=15, minute=0, second=0).isoformat(),
                timezone="Asia/Shanghai"
            )],
            confidence=0.9,
            need_user_confirm=False
        )
    else:
        # Fallback
        return ParserOutput(
            events=[Event(
                title=text,
                start=datetime.now().isoformat(),
                end=datetime.now().isoformat()
            )],
            assumptions=["Could not understand fully"],
            confidence=0.5,
            need_user_confirm=True
        )

def main():
    parser = argparse.ArgumentParser(description="Calendar Agent Parser CLI")
    parser.add_argument("--text", type=str, help="Text to parse")
    parser.add_argument("--copy", action="store_true", help="Read from clipboard")
    parser.add_argument("--out-copy", action="store_true", help="Write result JSON to clipboard")
    
    args = parser.parse_args()
    
    input_text = ""
    if args.copy:
        input_text = pyperclip.paste()
    elif args.text:
        input_text = args.text
    else:
        print("Error: Provide --text or --copy")
        sys.exit(1)
        
    print(f"Parsing: {input_text}...")
    
    # 1. Parse (Mock or Real)
    # TODO: Connect real LLM here
    result = mock_llm_parse(input_text)
    
    # 2. Normalize
    result = normalize_output(result)
    
    # 3. Decision
    result = check_confirmation_rules(result)
    
    # Output
    json_out = result.model_dump_json(indent=2)
    print("\n--- JSON OUTPUT ---")
    print(json_out)
    
    if args.out_copy:
        pyperclip.copy(json_out)
        print("\n(Copied to clipboard)")

if __name__ == "__main__":
    main()
