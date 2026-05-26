---
description: Create the next Flyway migration with the correct version number.
argument-hint: <short_description>
---

Create a new Flyway migration:

1. List existing files in `src/main/resources/db/migration/` to find the next `V{n}` number.
2. Create `V{n}__$ARGUMENTS.sql` (use snake_case, no spaces in the suffix).
3. Add a one-line SQL comment at the top describing the change.
4. Stop. Do not write the migration body yet — show me the empty file first,
   then I'll describe what should go in it.
