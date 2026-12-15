# Roomly – Assessment 2 development branch

Branch: `assessment-2-foundation`

This branch extends the existing Java/XML Roomly app with role-based employee and manager workflows and SQLite persistence.

See [docs/ASSESSMENT2_IMPLEMENTATION.md](docs/ASSESSMENT2_IMPLEMENTATION.md).

**Known API constraint:** the supplied COMP2000 PDF defines user CRUD endpoints only, not room or booking endpoints. Room booking data is therefore persisted locally in SQLite; the network client is for the documented user CRUD API. The API does not document login/authentication, so the role toggle is a demonstration-only login gate and must not be described as secure authentication.

The student will conduct the required usability evaluation and provide genuine results/evidence.