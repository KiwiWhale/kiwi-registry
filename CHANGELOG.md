# Changelog

All notable changes to this project are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

## [2.1.0] - 2026-12-21

### Added
- `RegistryGraph.edit(key, contributor, block)` returns a new graph in which a single registry has been edited.
  The registry is created when absent, duplicate entries and type mismatches are rejected, and no graph is created when the block throws.
- `RegistryProvider.edit(key, contributor, block)` atomically edits one registry of the current graph.
- `RegistryProvider.get(key)` returns the current snapshot of a registry.
- Tests for `RegistryGraph.edit`, `RegistryProvider.edit` and `RegistryProvider.get`, including concurrent edits.
- CI workflow that runs `./gradlew build` on pushes and pull requests.
- Documentation landing page, package summaries, and source links in the Dokka site.
- CONTRIBUTING guide.

### Changed
- `RegistryEntries.contains` is now an `operator`, so `key in entries` can be used inside registry blocks.
- `RegistryGraph` no longer copies registries that are already immutable snapshots, so graphs derived from existing ones share untouched registries.
- README: documented `edit`, fixed outdated installation wording, added an exceptions table and CI badge.
- `.idea/` is no longer tracked.

[Unreleased]: https://github.com/KiwiWhale/kiwi-registry/compare/v2.1.0...HEAD
[2.1.0]: https://github.com/KiwiWhale/kiwi-registry/compare/v2.0.0...v2.1.0