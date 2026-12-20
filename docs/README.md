# Enhanced Copper Golems

Copper golems sort into more than chests, and take the same item from several slots.

Start here and read only the page you need. Details of a single file are in that file's own comments.

| To learn                                            | Read                                                      |
| --------------------------------------------------- | --------------------------------------------------------- |
| Which file does what                                | [structure.md](structure.md)                              |
| How a golem sorts, what we change about it, and why | [sorting.md](sorting.md)                                  |
| How to test, and what goes wrong in tests           | [tests.md](tests.md)                                      |
| What changed in a version                           | [changelog/](changelog/), one file per version            |
| How to keep these docs short and true               | [rules/docs.md](../foundation/docs/rules/docs.md)         |
| What to explain in comments                         | [rules/comments.md](../foundation/docs/rules/comments.md) |

## Always true

- It feels like vanilla: vanilla sounds and animations, and no new blocks, items or menus.
- Without changed settings, a golem carries as much as in vanilla.
- A golem only takes items out of copper chests, and never puts any in.

## Commands

| Command                               | Does                                                         |
| ------------------------------------- | ------------------------------------------------------------ |
| `gradlew build`                       | Runs the tests, checks the docs, and refreshes `foundation/` |
| `gradlew runClient`                   | Plays the mod                                                |
| `gradlew -q startVersion -Pto=1.2.3`  | Starts a version on its own branch, `release/1.2.3`          |
| `gradlew -q renameVersion -Pto=1.3.0` | Gives that version another number                            |
| `gradlew -q checkVersion`             | Says what's missing before it can be released                |
| `gradlew -q finishVersion`            | Merges it into `main` and waits until it is on GitHub and CurseForge |
