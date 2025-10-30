# Contributing to JVM Performance Profiler

First off, thank you for considering contributing to the JVM Performance Profiler! It's people like you that make this tool better for everyone.

## Code of Conduct

This project and everyone participating in it is governed by our Code of Conduct. By participating, you are expected to uphold this code. Please report unacceptable behavior to the project maintainers.

## How Can I Contribute?

### Reporting Bugs

Before creating bug reports, please check the existing issues to avoid duplicates. When you create a bug report, include as many details as possible:

**Bug Report Template:**
```markdown
**Describe the bug**
A clear and concise description of what the bug is.

**To Reproduce**
Steps to reproduce the behavior:
1. Run command '...'
2. Click on '....'
3. See error

**Expected behavior**
What you expected to happen.

**Screenshots**
If applicable, add screenshots.

**Environment:**
- OS: [e.g. Windows 10, Ubuntu 20.04]
- Java Version: [e.g. OpenJDK 11.0.12]
- Maven Version: [e.g. 3.8.1]

**Additional context**
Any other context about the problem.
```

### Suggesting Enhancements

Enhancement suggestions are tracked as GitHub issues. When creating an enhancement suggestion:

- Use a clear and descriptive title
- Provide a detailed description of the suggested enhancement
- Explain why this enhancement would be useful
- List any alternative solutions you've considered

### Pull Requests

1. **Fork the repository** and create your branch from `main`
2. **Make your changes** following our coding standards
3. **Add tests** if you've added code that should be tested
4. **Update documentation** if you've changed APIs or added features
5. **Ensure the test suite passes** (`mvn test`)
6. **Format your code** following Java conventions
7. **Submit a pull request**

## Development Setup

### Prerequisites
- Java JDK 11 or higher
- Apache Maven 3.6 or higher
- Git

### Setup Steps

```bash
# Clone your fork
git clone https://github.com/YOUR_USERNAME/jvm-profiler.git
cd jvm-profiler

# Build the project
mvn clean package

# Run tests
mvn test

# Run the application
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar
```

## Coding Standards

### Java Style Guide

We follow standard Java conventions with some specific guidelines:

#### 1. **Comments**
- Every class must have a detailed JavaDoc comment explaining its purpose
- Every public method must have a JavaDoc comment
- Complex logic should have inline comments explaining the "why", not the "what"

**Good Example:**
```java
/**
 * Calculate GC efficiency as percentage of memory reclaimed.
 * This helps identify ineffective GC runs where little memory is freed,
 * which may indicate a memory leak or improper heap sizing.
 * 
 * @return Percentage of memory reclaimed (0.0 to 100.0)
 */
public double getGcEfficiency() {
    if (memoryBefore == 0) return 0.0;
    return (getMemoryReclaimed() * 100.0) / memoryBefore;
}
```

#### 2. **Naming Conventions**
- Classes: `PascalCase` (e.g., `JVMMetricsCollector`)
- Methods: `camelCase` (e.g., `collectMetrics()`)
- Constants: `UPPER_SNAKE_CASE` (e.g., `MAX_DATA_POINTS`)
- Variables: `camelCase` (e.g., `heapUsed`)

#### 3. **Code Organization**
```java
public class ExampleClass {
    // 1. Constants
    private static final int MAX_SIZE = 100;
    
    // 2. Static variables
    private static Logger logger = LogManager.getLogger();
    
    // 3. Instance variables
    private int count;
    private String name;
    
    // 4. Constructor(s)
    public ExampleClass() { }
    
    // 5. Public methods
    public void publicMethod() { }
    
    // 6. Private methods
    private void privateMethod() { }
    
    // 7. Getters and setters
    public int getCount() { return count; }
}
```

#### 4. **Error Handling**
```java
// Good - Specific exception with logging
try {
    // risky operation
} catch (SpecificException e) {
    logger.error("Failed to collect metrics", e);
    return createEmptyMetrics();
}

// Bad - Generic exception swallowing
try {
    // operation
} catch (Exception e) {
    // empty catch - never do this!
}
```

#### 5. **Testing**
- Write unit tests for new features
- Maintain test coverage above 70%
- Use descriptive test method names

```java
@Test
public void testHeapUsagePercentageCalculation() {
    // Arrange
    JVMMetrics metrics = createTestMetrics();
    
    // Act
    double result = metrics.getHeapUsagePercent();
    
    // Assert
    assertTrue(result >= 0 && result <= 100);
}
```

## Project Structure

```
jvm-profiler/
├── src/main/java/com/jvminsights/
│   ├── JVMProfilerMain.java         # Entry point
│   ├── model/                        # Data models
│   ├── collector/                    # Metrics collection
│   ├── analyzer/                     # Analysis engines
│   ├── gui/                          # GUI components
│   ├── cli/                          # CLI components
│   ├── report/                       # Report generation
│   └── demo/                         # Demo application
├── src/main/resources/               # Configuration files
├── src/test/java/                    # Unit tests
└── scripts/                          # Shell scripts
```

## Adding New Features

### Example: Adding a New Metric

1. **Update Model** (`model/JVMMetrics.java`):
```java
private final long newMetric;

public long getNewMetric() {
    return newMetric;
}
```

2. **Update Collector** (`collector/JMXMetricsCollector.java`):
```java
public JVMMetrics collectMetrics() {
    // ... existing code ...
    long newMetric = calculateNewMetric();
    
    return new JVMMetrics(
        // ... existing parameters ...
        newMetric
    );
}
```

3. **Update GUI** (`gui/PerformanceMonitorGUI.java`):
```java
private void updateLiveMetrics(JVMMetrics metrics) {
    // ... existing code ...
    newMetricLabel.setText("New: " + metrics.getNewMetric());
}
```

4. **Add Tests**:
```java
@Test
public void testNewMetric() {
    JVMMetrics metrics = collector.collectMetrics();
    assertTrue(metrics.getNewMetric() >= 0);
}
```

5. **Update Documentation**:
- Update README.md with new metric description
- Update JavaDoc comments
- Add to CHANGELOG.md

## Git Commit Messages

### Format
```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types
- **feat**: New feature
- **fix**: Bug fix
- **docs**: Documentation changes
- **style**: Code style changes (formatting)
- **refactor**: Code refactoring
- **test**: Adding or updating tests
- **chore**: Maintenance tasks

### Examples
```
feat(gui): add memory leak alert notification

Added visual notification in GUI when memory leak is detected.
Shows red alert banner with recommended actions.

Closes #42
```

```
fix(collector): handle null GC bean names

Some JVM implementations return null for GC names.
Added null check to prevent NullPointerException.

Fixes #38
```

## Release Process

1. Update version in `pom.xml`
2. Update CHANGELOG.md
3. Create release branch: `git checkout -b release/v1.x.x`
4. Build and test: `mvn clean package`
5. Tag release: `git tag -a v1.x.x -m "Release version 1.x.x"`
6. Push: `git push origin v1.x.x`
7. Create GitHub release with changelog

## Questions?

Feel free to open an issue with the `question` label if you need help or clarification on anything.

## Recognition

Contributors will be added to the README.md contributors section. Thank you for your contributions!

---

**Happy Coding! 🚀**
