package org.enclosurefx.validation;

import java.util.List;

public record ValidationResult(
    List<ValidationIssue> issues
) {

  public ValidationResult {
    issues = List.copyOf(issues);
  }

  public boolean isValid() {
    return issues.stream()
        .noneMatch(issue ->
            issue.severity() == ValidationSeverity.ERROR
        );
  }

  public boolean hasWarnings() {
    return issues.stream()
        .anyMatch(issue ->
            issue.severity() == ValidationSeverity.WARNING
        );
  }
}
