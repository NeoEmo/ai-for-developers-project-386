# Optional Skills

Сейчас в проекте установлены только:

- `setup-matt-pocock-skills`
- `triage`
- `implement-spec`

Остальные скиллы `mattpocock/skills` не установлены. Если на этапе **Plan** выяснится, что для задачи нужен один из них, его можно установить после обсуждения и согласования в Plan:

```bash
npx skills@latest add mattpocock/skills --agent opencode --project --skill <name>
```

Можно указать несколько `--skill` или выбрать скиллы интерактивно; после установки обновляется `skills-lock.json`.

> Примечание: `implement-spec` при полном запуске ссылается на `tdd` и `code-review`, а `triage` — на `grilling` и `domain-modeling`. Они не установлены; если понадобится полный сценарий, добавь их после обсуждения в Plan.

Скиллы из `misc/`, `in-progress/` и `deprecated/` в таблицу не включены и по умолчанию не рекомендуются.

| name | description |
|---|---|
| `ask-matt` | Ask which skill or flow fits your situation. A router over the user-invoked skills in this repo. |
| `grill-with-docs` | Grilling session that also builds the project's domain model, sharpening terminology and updating `GLOSSARY.md` and ADRs inline. |
| `improve-codebase-architecture` | Scan a codebase for deepening opportunities, present them as a visual HTML report, then grill through whichever one you pick. |
| `to-spec` | Turn the current conversation into a spec and publish it to the issue tracker. No interview, just synthesis of what you've already discussed. |
| `to-tickets` | Break a plan, spec, or conversation into a set of tracer-bullet tickets, each declaring its blocking edges, published to the tracker. |
| `implement` | Build the work described by a spec or set of tickets, driving `/tdd` at pre-agreed seams and closing out with `/code-review` before committing. |
| `wayfinder` | Plan a huge chunk of work as a shared map of decision tickets on the issue tracker, resolving them one at a time. |
| `retro` | Suggest improvements to the coding agent's environment (navigation, checks, standards, tooling) after a session, most severe first. |
| `prototype` | Build a throwaway prototype to answer a design question: a single HTML file or several toggleable UI variations. |
| `diagnosing-bugs` | Disciplined diagnosis loop for hard bugs and performance regressions: reproduce, minimise, hypothesise, instrument, fix, regression-test. |
| `research` | Investigate a question against high-trust primary sources and capture the findings as a cited Markdown file in the repo. |
| `tdd` | Test-driven development with a red-green-refactor loop; builds features or fixes bugs one vertical slice at a time. |
| `domain-modeling` | Actively build and sharpen the project's domain model: challenge terms against the glossary, stress-test scenarios, update `GLOSSARY.md` and ADRs. |
| `codebase-design` | Shared discipline and vocabulary for designing deep modules: a lot of behaviour behind a small interface, placed at a clean seam. |
| `code-review` | Two-axis review of changes since a fixed point: Standards (repo standards + Fowler smells) and Spec (matches originating issue/spec), via parallel sub-agents. |
| `pr` | Shape of a pull request body: smallest visual summary, before/after evidence, and merge-danger call. |
| `wizard` | Generate an interactive bash wizard for steps only a human can perform: provisioning, credentials, CI secrets, dashboards, migrations. |
| `grill-me` | Get relentlessly interviewed about a plan or design until every branch of the design tree is resolved. |
| `handoff` | Compact the current conversation into a handoff document so another agent can continue the work. |
| `teach` | Teach the user a new skill or concept over multiple sessions, using the current directory as a stateful workspace. |
| `to-questionnaire` | Turn a decision into a Markdown questionnaire for the one person who can answer it. |
| `wait-what` | Re-pitch a message that didn't land with the missing context, using the project's `GLOSSARY.md` vocabulary. |
| `grilling` | Reusable interview primitive behind `grill-me`, `grill-with-docs`, `triage`, `wayfinder` and `improve-codebase-architecture`. |
| `writing-for-agents` | Writing documents for agents: skills, `AGENTS.md`/`CLAUDE.md`, and docs reached by a pointer. |

Перед установкой скилла на этапе Plan проверь, не дублирует ли он уже существующий проектный скилл: `spring-jte-structure`, `cve-research`, `github-issue`. Например, `pr` задаёт свой формат PR-описания, а `research` частично пересекается с `cve-research` по теме исследований.
