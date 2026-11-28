package org.enclosurefx.validation;

public record ValidationIssue(
    ValidationSeverity severity,
    String parameter,
    String message
) {

}
