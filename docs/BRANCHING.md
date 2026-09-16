# Branching model

ProofLayer uses three long-lived lines plus one feature branch per **job role**.

| Branch | Purpose |
|---|---|
| `main` | Stable product explanation and basic repository info. Releases land here after `develop`. |
| `develop` | Integration line. Features merge here only after thorough testing. |
| `feature/<job-role>` | Implementation for one role at a time. |

## Current work

- Role in progress: **Java Backend Engineer**
- Branch: `feature/java-backend-engineer`

## Rules

1. Do not develop a new job role on `main` or `develop`.
2. Name the feature branch after the role, for example `feature/java-backend-engineer`, `feature/data-analyst`.
3. Merge `feature/<job-role>` → `develop` only after the role slice is thoroughly tested.
4. Merge `develop` → `main` when the integrated work is ready to present as the product baseline.
5. Until the first role is merged, `develop` matches `main`.
