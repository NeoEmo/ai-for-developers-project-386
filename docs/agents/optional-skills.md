# Optional Skills

Приоритеты правил, скиллов и агентов описаны в [precedence.md](precedence.md).

Сейчас в проекте установлены только:

- `setup-matt-pocock-skills`
- `triage`
- `implement-spec`
- `grill-with-docs`
- `grilling`
- `domain-modeling`
- `implement`
- `tdd`
- `code-review`
- `wayfinder`

Остальные скиллы `mattpocock/skills` не установлены. Если на этапе **Plan** выяснится, что для задачи нужен один из них, его можно установить после обсуждения и согласования в Plan:

```bash
npx skills@latest add mattpocock/skills --agent opencode --project --skill <name>
```

Можно указать несколько `--skill` или выбрать скиллы интерактивно; после установки обновляется `skills-lock.json`.

> Примечание: `implement` и `implement-spec` при полном запуске ссылаются на `tdd` и `code-review` — они установлены. `tdd` может обращаться к `codebase-design` (не установлен; опциональный справочник). `triage` ссылается на `grilling` и `domain-modeling` — они установлены. `wayfinder` использует `grilling` и `domain-modeling` (установлены), а для тикетов типов `research` и `prototype` ссылается на одноимённые скиллы `research` и `prototype` (не установлены).

Скиллы из `misc/`, `in-progress/` и `deprecated/` в таблицу не включены и по умолчанию не рекомендуются.

| name | description |
|---|---|
| `ask-matt` | Ask which skill or flow fits your situation. A router over the user-invoked skills in this repo. |
| `improve-codebase-architecture` | Scan a codebase for deepening opportunities, present them as a visual HTML report, then grill through whichever one you pick. |
| `to-spec` | Turn the current conversation into a spec and publish it to the issue tracker. No interview, just synthesis of what you've already discussed. |
| `to-tickets` | Break a plan, spec, or conversation into a set of tracer-bullet tickets, each declaring its blocking edges, published to the tracker. |
| `retro` | Suggest improvements to the coding agent's environment (navigation, checks, standards, tooling) after a session, most severe first. |
| `prototype` | Build a throwaway prototype to answer a design question: a single HTML file or several toggleable UI variations. |
| `diagnosing-bugs` | Disciplined diagnosis loop for hard bugs and performance regressions: reproduce, minimise, hypothesise, instrument, fix, regression-test. |
| `research` | Investigate a question against high-trust primary sources and capture the findings as a cited Markdown file in the repo. |
| `codebase-design` | Shared discipline and vocabulary for designing deep modules: a lot of behaviour behind a small interface, placed at a clean seam. |
| `pr` | Shape of a pull request body: smallest visual summary, before/after evidence, and merge-danger call. |
| `wizard` | Generate an interactive bash wizard for steps only a human can perform: provisioning, credentials, CI secrets, dashboards, migrations. |
| `grill-me` | Get relentlessly interviewed about a plan or design until every branch of the design tree is resolved. |
| `handoff` | Compact the current conversation into a handoff document so another agent can continue the work. |
| `teach` | Teach the user a new skill or concept over multiple sessions, using the current directory as a stateful workspace. |
| `to-questionnaire` | Turn a decision into a Markdown questionnaire for the one person who can answer it. |
| `wait-what` | Re-pitch a message that didn't land with the missing context, using the project's `GLOSSARY.md` vocabulary. |
| `writing-for-agents` | Writing documents for agents: skills, `AGENTS.md`/`CLAUDE.md`, and docs reached by a pointer. |

Перед установкой скилла на этапе Plan проверь, не дублирует ли он уже существующий проектный скилл: `spring-jte-structure`, `cve-research`, `github-issue`. Например, `pr` задаёт свой формат PR-описания, а `research` частично пересекается с `cve-research` по теме исследований.
