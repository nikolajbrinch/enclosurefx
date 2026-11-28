package org.enclosurefx.domain.quantity;

public record ComplexQuantity<Q>(
    Q real,
    Q imaginary
) {

}
