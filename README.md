# IDEA ignores `@RequiresNonNull` on a `@Nullable` field

A minimal reproducer for IntelliJ IDEA reporting a possible `NullPointerException` when code
dereferences a `@Nullable` field inside a method annotated with Checker Framework's
`@RequiresNonNull`. [NullAway](https://github.com/uber/NullAway) treats the field as non-null
there and accepts the code.

## The code

[`Holder.java`](src/main/java/com/example/Holder.java) is in a `@NullMarked` package
(JSpecify):

```java
private @Nullable String foo;

@EnsuresNonNull("foo")
private void init() {
    foo = "foo";
}

@RequiresNonNull("foo")
private int useFoo() {
    return foo.length(); // <-- IDEA warns here
}

public int run() {
    init();
    return useFoo();
}
```

`@RequiresNonNull("foo")` says that callers must ensure `foo` is non-null before calling
`useFoo()`. Inside the method body, `foo` can be treated as non-null.

## Expected behavior

IDEA does not report anything on `foo.length()` in `useFoo()`, because the
`@RequiresNonNull("foo")` precondition guarantees that `foo` is non-null.

## Actual behavior

IDEA reports `Method invocation 'length' may produce 'NullPointerException'` on `foo.length()`
and suggests `Assert 'foo != null'`:

![IDEA warning on foo.length()](docs/idea-warning.png)

NullAway compiles the same code without errors:

```console
$ ./gradlew compileJava
BUILD SUCCESSFUL
```

## Reproducing

1. Open the project in IntelliJ IDEA and let it import the Gradle build.
2. Open `src/main/java/com/example/Holder.java`.
3. Look at `foo.length()` in `useFoo()`: it has the warning above.
4. Run `./gradlew compileJava`: the build succeeds and NullAway reports nothing.

### Checking that NullAway is active

`Holder.java` contains two commented-out negative controls. When you uncomment them,
`./gradlew compileJava` fails with:

- `Expected field foo to be non-null at call site due to @RequiresNonNull annotation on invoked method`
  when `useFoo()` is called without `init()`.
- `dereferenced expression 'foo' is @Nullable` when `foo` is dereferenced in a method without
  `@RequiresNonNull("foo")`.

## Environment

- Reproduces in:
  - IntelliJ IDEA 2026.2.1 (build 262.9437.185)
  - IntelliJ IDEA 2026.3.1 Preview (build IU-263.8311.30, built on November 19, 2026)
- macOS 26.7.3, aarch64
- Gradle 9.9.2, Java 25
- Error Prone 2.53.0 with NullAway 0.14.4, configured with `NullAway:OnlyNullMarked=true`
- JSpecify 1.0.1 (`@NullMarked`, `@Nullable`)
- Checker Framework qualifiers 4.4.0 (`@RequiresNonNull`, `@EnsuresNonNull`)

## License

[0BSD](LICENSE), except for the Gradle wrapper files (`gradlew`, `gradlew.bat`, `gradle/wrapper/`),
which are distributed under Apache License 2.0.
