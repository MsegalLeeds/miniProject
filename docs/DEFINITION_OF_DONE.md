# Definition of done

A feature (or any change) is only **done** when every box is ticked. "It works
on my laptop" is not done.

- [ ] It meets the acceptance criteria of its user story
- [ ] It's merged into `main` through a pull request
- [ ] Someone else has reviewed and approved it
- [ ] All tests pass (`./kotlin test`), including new tests for this feature
- [ ] It runs from a fresh clone with `./run`
- [ ] No debug `println`s, commented-out code, test data or `TODO`s left in
      (open an issue instead of a `TODO`)
- [ ] Every file has a comment at the top and every function has a doc comment
- [ ] Variable and function names explain what they are (`roomName`, not `x`)
- [ ] Nullable values are handled safely (no `!!`)
- [ ] No passwords, keys or personal data committed
- [ ] The README's feature table is updated
- [ ] It's linked from the home page (`src/Features.kt`)
