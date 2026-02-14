# Bonus Assignment B2 - Code Generator

**Course:** SFWRENG 2AA4 - Software Design I
**Assignment:** Bonus Assignment B2 (2026W)

## Overview

A code generator that translates draw.io class diagram models into Java source code. The generator parses `.drawio` XML files and produces Java classes with proper inheritance, associations, visibility modifiers, and accessor methods.

## Project Structure

```
.
├── src/
│   └── CodeGenerator.java          # The code generator
├── examples/
│   ├── default/
│   │   ├── model/
│   │   │   └── university.drawio   # University domain model (10 entities)
│   │   ├── src-gen/                # Generated Java classes
│   │   └── demo/
│   │       └── Main.java           # Demo client code
│   └── new/
│       ├── model/
│       │   └── library.drawio      # Library domain model (10 entities)
│       ├── src-gen/                # Generated Java classes
│       └── demo/
│           └── Main.java           # Demo client code
```

## How to Use

### Compile the generator
```bash
javac src/CodeGenerator.java -d build
```

### Run on a model
```bash
java -cp build CodeGenerator <input.drawio> <output-directory>
```

### Example
```bash
java -cp build CodeGenerator examples/default/model/university.drawio examples/default/src-gen
```

### Run the demo
```bash
# Copy demo Main.java into src-gen and compile together
cp examples/default/demo/Main.java examples/default/src-gen/
javac examples/default/src-gen/*.java
java -cp examples/default/src-gen Main
```

## Modeling Notation

| Concrete Syntax | Abstract Syntax | Well-formedness Rule |
|---|---|---|
| Rectangle | Thing (Class) | Must have a name written in it |
| Simple arrow (open head) | Directed relationship (Association) | Must be drawn between two Things. Can be circular. |
| Arrow with empty triangle head | Specialization (is-a / Inheritance) | Must be drawn between two Things. Must not be circular. |
| Label on an arrow | Name and cardinality of a relationship | Format: `name (cardinality)` where cardinality is `1` or `N` |

## Translation Rules

| Model Element | Java Concept |
|---|---|
| Rectangle | `public class ClassName { }` |
| Inheritance arrow | `extends ParentClass` |
| Association with cardinality (1) | `private TargetType fieldName;` + getter/setter |
| Association with cardinality (N) | `private List<TargetType> fieldName;` + getter/add/remove |
