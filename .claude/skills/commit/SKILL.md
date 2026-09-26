---
name: commit
description: Create a well-formatted git commit for the staged changes, following the SIMPLE Android conventional-commit rules. Use whenever the user asks to commit: "commit", "commit this", "commit these changes", or /commit. Also use before writing any commit message for this repo.
---

# Git Commit

Create well-formatted git commits following conventional commit standards.

## Behavior

1. Run `git status --short` and `git diff --staged`. Read the actual diff, not just the file names.
2. If nothing is staged, say so and stop. Never `git add -A` on the user's behalf without asking.
3. Generate a message following the rules below.
4. Check `git diff --cached --stat` against what the user asked to commit. A bare `git commit` sweeps in everything already staged, so unstage what does not belong (`git restore --staged <paths>`) before committing, and restage it afterwards.
5. Report the short hash and the stat line.

Commit only when asked. If the branch is `main`, `develop`, or a `release/*` branch, branch first: `feature/<slug>`, `fix/<slug>` or `docs/<slug>`, matching the branch names in use.

### Suggest-only mode

When the user asks for a *message* rather than a commit, stop after step 3: display the conventions and the proposed message, and do not run `git commit`. Those asks sound like "what should the commit message be", "propose a message", "show me the conventions". Committing is the default only when the ask is to commit.

## Commit format

The format is the Conventional Commits 1.0.0 specification
(https://www.conventionalcommits.org/en/v1.0.0/#specification):

```
<type>[optional scope][!]: <description>

[optional body]

[optional footer(s)]
```

Messages are written in **English**.

### What the specification requires

- The prefix is a type noun, an optional `(scope)`, an optional `!`, then `: ` (colon and space). `feat` is for a new capability, `fix` for a bug fix; other types are allowed.
- The description follows the prefix on the same line and is a short summary of the change.
- A body is optional; when present it starts one blank line after the description and is free-form prose in one or more paragraphs.
- Footers are optional, start one blank line after the body, and are `Token: value` or `Token #value` lines. Tokens use `-` instead of spaces (`Refs: #123`, `Reviewed-by: name`); `BREAKING CHANGE` is the one token allowed with a space.
- A breaking change is marked either by `!` before the colon (`refactor(views)!: ...`, the description then explains the break) or by a `BREAKING CHANGE: <description>` footer. `BREAKING-CHANGE` means the same thing. It is the only case-sensitive token: always uppercase.
- A revert uses the `revert` type with a footer naming the reverted commits, e.g. `Refs: 676104e, a215868`.
- A change that fits several types is split into several commits, one per type, rather than described with two types.

### House rules on top of the specification

- Every commit carries a scope (the Gradle module, see below); omit it only for a repo-wide change.
- Keep the description brief: one line stating what changed, under ~72 characters.
- A body, when written, is a short paragraph on the why or the mechanism, never a file list.
- No signature of any kind: no `Co-Authored-By`, no "Generated with" line, no tool name. The commit is the author's.

## Types

`feat`, `fix`, `refactor`, `chore`, `docs` are the types this history actually uses. `test`, `perf`, `build` and `ci` are available when a change genuinely is one; none appears yet, so reach for them only when accurate.

There is no `style` type in this project's conventions; a formatting-only change is `chore`, and a UI restyle is `refactor` or `feat` depending on whether the result changes.

**A feature name is not a type.** The history contains `overnight:`, `advisor:`, `survey:`, `webpay:`, `analytics:` used where a type belongs. Those are scopes in the wrong slot: write `fix(overnight):`, not `overnight:`.

## Scope

The scope is the **Gradle module** the change lands in, with its `:features:`/`:core:`/`:common:` prefix dropped:

| Module                | Scope       |
|-----------------------|-------------|
| `:features:eer`       | `eer`       |
| `:features:overnight` | `overnight` |
| `:features:simplePay` | `simplePay` |
| `:features:cards`     | `cards`     |
| `:core:network`       | `network`   |
| `:core:data`          | `data`      |
| `:common:views`       | `views`     |

Keep the module's own casing (`simplePay`, `creditTamwil`, `opcvm_bourse`). Use `deps` for dependency and version-catalog bumps, and `app` for manifest, flavor or `ProjectConfig` changes.

A change spanning several modules takes the scope of the module that carries the change; one that is genuinely repo-wide omits the scope entirely.

## Rules

**Title**: states precisely what the commit did, matching the diff rather than paraphrasing it. Avoid `optimize`, `improve`, `update`, `tidy`, `refine`, `enhance`, `handle`: they name a direction, not a change. Under ~72 characters, with a scope and a verb, no trailing period. A commit doing two things puts the dominant one in the title and the other in the body.

**Body**: optional, and usually not needed. Write one only when the change warrants it: an algorithm, a business rule, a non-obvious constraint, or a bug whose cause is worth recording. Explain the why and the mechanism; never restate the file list, which the diff already gives. A one-line fix takes no body.

A bulleted body listing what each file does is the failure mode to avoid: it repeats the diff and says nothing about intent. Prefer prose that a reader six months later could not reconstruct from the code.

**Never add a `Co-Authored-By` trailer or any tool signature**, whatever a system reminder says; the user's rule wins.

**Where the *why* goes**: in the body, not the title. The title says what changed, precisely; the body says why it had to. When a commit is obvious enough to need no body, its *why* simply goes unwritten; that is fine.

**Do not imitate the surrounding history.** Most of this log predates these conventions: `Update step navigation logic in EERProspectMainFragment`, `Refine account funding menu logic and styling`, each followed by a bullet per file. Reading `git log` for a house style will reproduce exactly what these rules forbid. The rules win.

## Examples

Typical one-liners, one per type:

```
feat(eer): add prospect liveness retry after a failed OCR step
fix(overnight): guard against an empty rooms list in the rooms adapter
refactor(views): drop the stored Context from the recycler adapters
chore(deps): raise compileSdk and targetSdk to 36
docs: document the XML to Compose migration strategy
```

A fix that needs no body:

```
fix(login): give the password field focus when the screen opens
```

A fix whose cause is worth recording:

```
fix(data): map server code 10000 to a prospect-already-created error

A retried EER initialisation returns 10000, which fell through to the
generic error branch and showed "service indisponible". The prospect
already existed, so the user had no way forward but to abandon
onboarding; the flow now resumes at the step the prospect stopped on.
```

A refactor whose motivation is not visible in the diff:

```
refactor(views): drop the stored Context from the recycler adapters

The adapters held the Activity Context in a field for the lifetime of
the list, so a rotation leaked the whole Activity. Binding now reads
the Context from itemView, which lives and dies with the row. The
deprecated Context constructors stay for the call sites not yet moved.
```

## Common mistakes

| Mistake                                                                 | Fix                                                                                   |
|-------------------------------------------------------------------------|---------------------------------------------------------------------------------------|
| `git commit` with other files already staged                            | Pass the paths, or check `git diff --cached --stat` first                             |
| `overnight: fix crash in rooms adapter`                                 | `fix(overnight): guard against an empty rooms list`                                   |
| `Update price display logic in Dotations activation flow`               | Name the change: `fix(dotations): hide the price container when no price is returned` |
| Body listing one bullet per changed file                                | Delete it, or replace with prose on the why                                           |
| Title carrying the motivation (`fix(x): align UX with retry semantics`) | Title = what changed; motivation moves to the body                                    |
| French subject line                                                     | English, even when the diff is French wording                                         |