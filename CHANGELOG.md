# Changelog

## Unreleased

Planned:

- Load rules from a JSON file so they can change without a release
- Add a velocity rule (too many events per hour)
- Log rule hits for tuning
- Unit tests for each rule

## 0.1.0

First version.

- Readable risk rules in plain Kotlin
- State machine: idle, need face, checking, cleared, blocked
- A match for someone else is a block
- Works with any sign-in you already have
