# Contributing

Thanks for helping improve kiwi-registry!

## Setup

```bash
git clone https://github.com/KiwiWhale/kiwi-registry.git
cd kiwi-registry
./gradlew build
```

The project uses a Java 25 toolchain; Gradle downloads it automatically if missing.

## Before opening a pull request

- Run `./gradlew build` (compiles and runs all tests).
- Add or update tests for behavior changes.
- Add KDoc to every public declaration; the API site is generated from it
  (`./gradlew :dokkaGeneratePublicationHtml`, output in `build/dokka/html`).
- Update `CHANGELOG.md` under **Unreleased**.
- Keep API changes small and mention any breaking change in the PR description.

## Reporting bugs

Use the issue templates. Include a minimal reproduction.
