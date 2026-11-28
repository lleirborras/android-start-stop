# No Start-Stop

## Every change ships with its docs
A change is not done until these match it, in the same PR:
- `README.md`: every feature, screen, setting and message it describes.
- `docs/*.png` screenshots: retake any screen whose look or text changed, and add one for a new screen.
- In-app Help (`HelpActivity`) and any other documentation that mentions the changed behaviour.
- Translations: every user-visible string added or changed exists in every supported language.
