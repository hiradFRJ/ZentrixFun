# Contributing to ZentrixFun

1. Use Java 25 and Maven 3.9+.
2. Keep public addon contracts in `zentrixfun-api`.
3. Keep Paper-dependent runtime behavior in `zentrixfun-core`.
4. Do not make addons depend on Core implementation classes.
5. Validate IDs, recipes and configuration before registering them.
6. Run `mvn --batch-mode clean verify` before opening a pull request.
7. Update `CHANGELOG.md` for user-visible changes.

For new item families, update the deterministic catalog generator and keep the catalog-size formula in sync with the documentation.
