---
description: Before starting a coding task, like editing any files of a project, of any coding language
inclusion: always
applyTo: "**"
alwaysApply: true
---

# Code Quality

Apply every rule while writing. Once the functionality is attested, run each rule again as a review
pass over the whole change and fix what fails.

| Rule | Do | Passes when |
| --- | --- | --- |
| Simplicity (KISS) | Build the simplest thing that meets the requirement. No abstraction, layer, option or extension point without a current second use. | Removing any part breaks a requirement. |
| Terseness | Let names and structure carry the meaning, config files included. At most a one-line docstring, only where the name is not enough. | No comment restates the code. |
| Rationale | Keep the why out of the source: a past bug, a constraint or a rejected alternative goes in the commit message, the ticket, or the README when a developer needs it to run the project. Never delete rationale without moving it first. | No comment or docstring narrates history or alternatives. |
| Clean Code | Small functions, intention-revealing names, no duplication, no dead code. | Each function does one thing at one level of abstraction. |
| Early Return | Handle invalid or edge conditions first and return early to keep the main path flat. | Functions avoid unnecessary nesting; the happy path stays easy to scan. |
| SOLID | Single responsibility above all; depend on abstractions only where a second production implementation exists; a test double does not count. | Each module has exactly one reason to change. |
| DDD | Name folders and files after the domain, layered by responsibility. | A file's path tells its domain concept and layer. |
| File size | Keep files under `src/` below ~200 lines; split along responsibilities, not to hit the number. Tests and documentation are exempt. | No `src/` file holds more than one extractable responsibility. |
| File ending | End every file with exactly one newline. | Every file ends in a single `\n`, with no blank line before it. |
| Error handling | Never swallow an error; handle it where it can be acted on, or fail with a clear message. | No bare or empty `except`/`catch`. |
| Security | Validate every external input at the boundary it enters. | No unvalidated input reaches logic, storage or output. |
| Scalability | Impose safe limits on sizes, counts, rates and recursion, or make the implementation handle growth. | Every unbounded input has a limit or a proven scaling path. |
| Performance | Remove avoidable work: repeated calls, needless I/O, quadratic loops. | No hot path does work it could skip or reuse. |
| Readability | Write for the next human reader. | The code reads top to bottom without needing the author. |
| Maintainability | Keep modules decoupled and changes local. | A likely change touches one module. |

Simplicity bounds the rest: apply SOLID, DDD, scalability and performance only as far as the
requirement at hand needs them.
