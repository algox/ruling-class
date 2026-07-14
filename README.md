# Ruling-Class

> ## ⚠️ This project is discontinued
>
> Ruling-Class has been succeeded by **[rulii](https://github.com/algox/rulii)** — a complete redesign of this
> library by the same author. All development now happens there, and no further releases of Ruling-Class
> (`org.algorithmx:ruling-class`) will be published.
>
> **Please migrate to [rulii 2.0.0](https://central.sonatype.com/artifact/org.rulii/rulii)** — see the
> [migration guide](#migrating-to-rulii-200) below. Full rulii documentation lives at
> [rulii.com](https://rulii.com).

---

## What is Ruling-Class?

Ruling-Class is a lightweight Java rule engine. It lets you express business logic as small, independent
**rules** — each a *condition* (`@Given`) paired with *actions* (`@Then` / `@Otherwise`) — that run against
named, typed data held in **Bindings**. Rules can be written as plain annotated Java classes or as lambdas,
grouped into **RuleSets**, and executed through a **RuleEngine**. Method parameters are resolved automatically
from the Bindings by name and type, so rules stay decoupled from the code that invokes them.

```java
@Rule(name = "adultRule")
@Description("Person must be an adult.")
public class AdultRule {

    @Given
    public boolean isAdult(int age) {
        return age >= 18;
    }

    @Otherwise
    public void otherwise(ValidationErrorContainer errors) {
        errors.add(new ValidationError("adultRule", "error.100", "Person must be 18 or older."));
    }
}
```

```java
RuleFactory ruleFactory = RuleFactory.defaultFactory();
RuleEngine ruleEngine = RuleEngine.defaultRuleEngine();

RuleSet rules = ruleFactory.rules("personRules").add(AdultRule.class);

Bindings bindings = Bindings.defaultBindings()
        .bind("age", Integer.class, 21)
        .bind("errors", ValidationErrorContainer.class, new ValidationErrorContainer());

ruleEngine.run(RuleContextBuilder.create().bindWith(bindings).build(), rules);
```

These ideas — Bindings, condition/action rules, automatic parameter resolution, RuleSets — carried forward
into rulii, where they were rebuilt on a modern Java 17+ foundation with a consistent builder API,
a much larger validation library, flow orchestration, scripting, and Spring support.

---

# Migrating to rulii 2.0.0

rulii is the direct successor to Ruling-Class. The concepts map one-to-one, but the API surface was
redesigned, so migration is a mechanical-but-manual exercise. This guide covers everything that changed.

**Requirements:** rulii 2.0.0 requires **Java 17+**. rulii has **zero runtime dependencies**.

## 1. Update your dependency

Replace the Ruling-Class coordinates with rulii:

```xml
<!-- Before -->
<dependency>
    <groupId>org.algorithmx</groupId>
    <artifactId>ruling-class</artifactId>
    <version>0.8.5</version>
</dependency>

<!-- After -->
<dependency>
    <groupId>org.rulii</groupId>
    <artifactId>rulii</artifactId>
    <version>2.0.0</version>
</dependency>
```

Gradle:

```groovy
implementation 'org.rulii:rulii:2.0.0'
```

## 2. Update package imports

Everything moved from `org.algorithmx.rules.*` to `org.rulii.*`, and the internal structure was reorganized:

| Ruling-Class package | rulii package |
|---|---|
| `org.algorithmx.rules.annotation` | `org.rulii.annotation` |
| `org.algorithmx.rules.bind` | `org.rulii.bind` |
| `org.algorithmx.rules.core` (Rule, Condition, Action) | `org.rulii.rule`, `org.rulii.model.condition`, `org.rulii.model.action` |
| `org.algorithmx.rules.core` (RuleSet) | `org.rulii.ruleset` |
| `org.algorithmx.rules.core` (RuleContext) | `org.rulii.context` |
| `org.algorithmx.rules.validation` | `org.rulii.validation` and `org.rulii.validation.rules.*` |

A project-wide find-and-replace of `org.algorithmx.rules` → `org.rulii` is a good first pass; the compiler
will point you at the remaining class-level renames covered below.

## 3. Core concept mapping

The biggest structural change: **`RuleFactory` and `RuleEngine` are gone**. Everything in rulii is created
through a static `builder()` on the type itself, and rules/rulesets are executed directly via `run(...)`.

| Ruling-Class | rulii 2.0.0 |
|---|---|
| `RuleFactory.defaultFactory()` | *(removed — use builders)* |
| `RuleEngine.defaultRuleEngine()` | *(removed — call `rule.run(...)` / `ruleSet.run(...)` directly)* |
| `ruleFactory.rule(MyRule.class)` | `Rule.builder().build(MyRule.class)` |
| `ruleFactory.rule(name, condition)` | `Rule.builder().name(name).given(condition).build()` |
| `ruleFactory.rules("name").add(...)` | `RuleSet.builder().with("name").rule(...).build()` |
| `ruleEngine.run(ctx, ruleSet)` | `ruleSet.run(bindings)` or `ruleSet.run(ruleContext)` |
| `Bindings.defaultBindings()` | `Bindings.builder().standard()` |
| `bindings.bind("age", Integer.class, 21)` | `bindings.bind("age", 21)` or `bindings.bind(age -> 21)` |
| `RuleContextBuilder.create().bindWith(bindings).build()` | `RuleContext.builder().build(bindings)` |
| `Conditions.cond0/cond1/.../cond10(...)` | single static `condition(...)` — `import static org.rulii.model.condition.Conditions.condition;` |
| `Actions.act0/act1/.../act10(...)` | single static `action(...)` — `import static org.rulii.model.action.Actions.action;` |
| `ValidationErrorContainer` / `ValidationError` | `RuleViolations` / `RuleViolation` |
| `ResultExtractor` | `resultExtractor(...)` on `RuleSet.builder()` |

The arity-suffixed lambda helpers (`cond2`, `act3`, …) are replaced by a single overloaded `condition(...)` /
`action(...)` that infers parameter names from the lambda, so `cond2((String a, BigDecimal x) -> ...)`
becomes simply `condition((String a, BigDecimal x) -> ...)`.

## 4. Annotated rule classes

The annotation model is nearly identical — `@Rule`, `@Description`, `@Given`, `@Then`, and `@Otherwise` all
still exist in `org.rulii.annotation`. rulii adds `@PreCondition` (a guard that decides whether the rule runs
at all) and `@Param`. The `@Bind` and `@Nullable` annotations were removed.

**Before (Ruling-Class):**

```java
import org.algorithmx.rules.annotation.*;
import org.algorithmx.rules.validation.ValidationError;
import org.algorithmx.rules.validation.ValidationErrorContainer;

@Rule(name = "consistentDateRule")
@Description("fromDate must be before toDate.")
public class ConsistentDateRule {

    @Given
    public boolean isValid(Date fromDate, Date toDate) {
        return fromDate != null && toDate != null && fromDate.before(toDate);
    }

    @Otherwise
    public void otherwise(ValidationErrorContainer errors) {
        errors.add(new ValidationError("consistentDateRule", "errorCode.100", "fromDate must be before toDate"));
    }
}

Rule rule = ruleFactory.rule(ConsistentDateRule.class);
```

**After (rulii 2.0.0):**

```java
import org.rulii.annotation.*;
import org.rulii.validation.RuleViolation;
import org.rulii.validation.RuleViolations;

@Rule
@Description("fromDate must be before toDate.")
public class ConsistentDateRule {

    @PreCondition
    public boolean check(LocalDate fromDate, LocalDate toDate) {
        return fromDate != null && toDate != null;
    }

    @Given
    public boolean isValid(LocalDate fromDate, LocalDate toDate) {
        return fromDate.isBefore(toDate);
    }

    @Otherwise
    public void otherwise(LocalDate fromDate, LocalDate toDate, RuleViolations violations) {
        violations.add(RuleViolation.builder().build("consistentDateRule", "errorCode.100",
                "fromDate [" + fromDate + "] must be before toDate [" + toDate + "]"));
    }
}

Rule rule = Rule.builder().build(ConsistentDateRule.class);
```

Notes:

- Null-guarding logic that used to live inside `@Given` belongs in `@PreCondition` — if it returns `false`,
  the rule is skipped entirely rather than failed.
- `@Otherwise` methods take the `RuleViolations` container as a regular parameter, resolved from the
  Bindings like any other.

## 5. Lambda (functional) rules

**Before:**

```java
import static org.algorithmx.rules.core.Conditions.*;
import static org.algorithmx.rules.core.Actions.*;

Rule rule = ruleFactory.rule("adultRule",
        cond1((Integer age) -> age >= 18))
        .then(act1((String name) -> System.out.println(name + " is an adult")));
```

**After:**

```java
import static org.rulii.model.condition.Conditions.condition;
import static org.rulii.model.action.Actions.action;

Rule rule = Rule.builder()
        .name("adultRule")
        .given(condition((Integer age) -> age >= 18))
        .then(action((String name) -> System.out.println(name + " is an adult")))
        .build();
```

## 6. Running rules

**Before** — build a `RuleContext`, hand everything to the `RuleEngine`:

```java
Bindings bindings = Bindings.defaultBindings()
        .bind("age", Integer.class, 21)
        .bind("errors", ValidationErrorContainer.class, new ValidationErrorContainer());

ruleEngine.run(RuleContextBuilder.create().bindWith(bindings).build(), rules);
```

**After** — run the rule or ruleset directly against Bindings (a `RuleContext` is created for you;
build one explicitly only when you need to customize execution):

```java
Bindings bindings = Bindings.builder().standard();
bindings.bind("age", 21);                        // type is inferred
bindings.bind(name -> "Alice");                  // or: lambda param name becomes the binding name
bindings.bind("violations", new RuleViolations());

RuleResult result = rule.run(bindings);

if (result.status().isPass()) { ... }
```

`rule.run(...)` now returns a `RuleResult` whose status is `PASS`, `FAIL`, `SKIPPED`, or (new in 2.0.0)
`ERROR` — Ruling-Class had no per-rule result object.

## 7. RuleSets

**Before:**

```java
RuleSet rules = ruleFactory.rules("personRules", "Person validation")
        .add(AdultRule.class)
        .add("nameRule", ruleFactory.rule(cond1((String name) -> !name.isEmpty())));

ruleEngine.run(ctx, rules);
```

**After:**

```java
RuleSet<RuleViolations> ruleSet = RuleSet.builder()
        .with("personRules")
        .description("Person validation")
        .rule(Rule.builder().build(AdultRule.class))
        .rule(Rule.builder().name("nameRule")
                .given(condition((String name) -> !name.isEmpty()))
                .build())
        .resultExtractor(function((RuleViolations violations) -> violations))
        .build();

RuleViolations violations = ruleSet.run(bindings);
```

RuleSets in rulii are typed on their result: the old standalone `ResultExtractor` interface became the
`resultExtractor(...)` builder step, and `run(...)` returns that result directly. RuleSets also gained
pre-conditions, initializers/finalizers, stop conditions, and async execution — see the
[RuleSet docs](https://rulii.com/rulesets).

## 8. Validation rules

The handful of validation rules in Ruling-Class grew into **34 built-in validators** in rulii, all created
through the `Validators` static factory instead of `new`:

```java
import static org.rulii.validation.rules.Validators.*;

RuleSet<RuleViolations> ruleSet = RuleSet.builder()
        .with("userValidation")
        .rule(notNull(binding("username")).build())
        .rule(notBlank(binding("username")).build())
        .rule(min(binding("age"), 18L).message("Must be 18 or older").build())
        .rule(email(binding("email")).build())
        .resultExtractor(function((RuleViolations violations) -> violations))
        .build();
```

| Ruling-Class rule | rulii 2.0.0 equivalent |
|---|---|
| `new NotNullRule(errorCode, supplier)` | `notNull(binding("name"))` |
| `new NullRule(...)` | `isNull(binding("name"))` |
| `new MinRule(...)` | `min(binding("name"), value)` |
| `new MaxRule(...)` | `max(binding("name"), value)` |
| `new RangeRule(...)` | combine `min(...)` + `max(...)` |
| `new PastDateRule(...)` | `past(binding("name"))` (also `pastOrPresent`) |
| `new FutureDateRule(...)` | `future(binding("name"))` (also `futureOrPresent`) |
| `new PatternMatchRule(...)` | `pattern(binding("name"), regex)` |
| `new StringHasLengthRule(...)` | `notEmpty(binding("name"))` / `size(binding("name"), min, max)` |
| `new StringHasTextRule(...)` | `notBlank(binding("name"))` |
| `new MustBeDefinedRule(...)` | `new MustBeDefinedRule("bindingName")` *(unchanged — still `new`)* |
| `new MustNotBeDefinedRule(...)` | `new MustNotBeDefinedRule("bindingName")` *(unchanged — still `new`)* |
| `ValidationError` | `RuleViolation` (built via `RuleViolation.builder()`) |
| `ValidationErrorContainer` | `RuleViolations` (`hasErrors()`, iterable) |

rulii also adds validators that had no Ruling-Class counterpart: `email`, `url`, `alpha`, `alphaNumeric`,
`ascii`, `numeric`, `decimal`, `digits`, `positive`/`negative` (and `-OrZero`), `decimalMin`/`decimalMax`,
`in`, `startsWith`/`endsWith`, `upperCase`/`lowerCase`, `blank`, `notEmpty`, `assertTrue`/`assertFalse`,
`assertEquals`/`assertNotEquals`, `fileExists`. Full list in the
[validator reference](https://rulii.com/validation-rules).

### Behavioral differences to be aware of

- **Missing binding** → throws `UnrulyException` (wrapping `NoSuchBindingException`) rather than silently
  failing the rule.
- **Null value** → most validators FAIL on null; add a separate `notNull(...)` rule or a `@PreCondition`
  if you want explicit null handling.
- **Wrong type** → the rule is **SKIPPED** (no violation recorded), not failed.

## 9. Migration checklist

1. Bump your build to **Java 17+**.
2. Swap the dependency to `org.rulii:rulii:2.0.0`.
3. Find-and-replace imports: `org.algorithmx.rules` → `org.rulii` (then fix the reorganized subpackages
   from the [table above](#2-update-package-imports)).
4. Delete `RuleFactory` / `RuleEngine` usage; build with `Rule.builder()` / `RuleSet.builder()` and call
   `run(...)` directly.
5. Replace `cond0..cond10` / `act0..act10` with `condition(...)` / `action(...)`.
6. Replace `Bindings.defaultBindings()` with `Bindings.builder().standard()` and drop the explicit
   `Class<?>` argument from `bind(...)` calls.
7. Replace `ValidationErrorContainer`/`ValidationError` with `RuleViolations`/`RuleViolation`.
8. Replace `new XxxRule(...)` validation rules with the `Validators` factory equivalents.
9. Move null-guards from `@Given` into `@PreCondition` where skipping (rather than failing) is the right
   behavior.
10. Run your test suite — rule outcomes are now inspectable via `RuleResult` / `RuleSetResult`, which
    usually simplifies assertions.

> **Building from this repo's `master`?** The unreleased snapshot on `master` was an intermediate step
> toward rulii (its packages are already `org.rulii.*`). If you depend on it, switch to the released
> `org.rulii:rulii:2.0.0` artifact — the API there is close to what `master` has, plus everything below.

## 10. What you gain

Beyond the API cleanup, rulii 2.0.0 brings capabilities Ruling-Class never had:

- **RuleFlow** — fluent orchestration of Rules, RuleSets, and other RuleFlows into a pipeline with
  conditional branches, loops, scoped bindings, exception handlers, and async steps.
- **34 built-in validators** with customizable messages and error codes.
- **Scripting** — JSR-223 script-backed conditions, actions, and functions (JavaScript, Groovy, …).
- **Spring integration** — [rulii-spring](https://github.com/algox/rulii-spring) with auto-configuration,
  `@RuleScan` rule discovery, and Spring-bean injection into rules.
- **Execution tracing**, condition composition, and rule/ruleset registries.
- **Zero dependencies** and an actively maintained codebase.

## Resources

- 💻 GitHub: [github.com/algox/rulii](https://github.com/algox/rulii)
- 📖 Documentation: [rulii.com](https://rulii.com) (mirror: [rulii.netlify.app](https://rulii.netlify.app/))
- 📦 Maven Central: [org.rulii:rulii](https://central.sonatype.com/artifact/org.rulii/rulii)
- 🧪 Sample projects: [rulii-samples](https://github.com/algox/rulii-samples)
- 🌱 Spring support: [rulii-spring](https://github.com/algox/rulii-spring)
- 📄 Javadoc: [javadoc.io/doc/org.rulii/rulii](https://javadoc.io/doc/org.rulii/rulii/latest)
- 🐛 Issues / questions about migration: [rulii issue tracker](https://github.com/algox/rulii/issues)

---

_Licensed under the [Apache 2.0 License](https://opensource.org/licenses/Apache-2.0)._