package org.enclosurefx.driver.persistence.v1.documents.math;


import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(
        value = RationalDocument.class,
        name = "rational"
    ),
    @JsonSubTypes.Type(
        value = DecimalLiteralDocument.class,
        name = "decimal"
    ),
    @JsonSubTypes.Type(
        value = PiDocument.class,
        name = "pi"
    ),
    @JsonSubTypes.Type(
        value = EDocument.class,
        name = "e"
    ),
    @JsonSubTypes.Type(
        value = AdditionDocument.class,
        name = "addition"
    ),
    @JsonSubTypes.Type(
        value = SubtractionDocument.class,
        name = "subtraction"
    ),
    @JsonSubTypes.Type(
        value = MultiplicationDocument.class,
        name = "multiplication"
    ),
    @JsonSubTypes.Type(
        value = DivisionDocument.class,
        name = "division"
    ),
    @JsonSubTypes.Type(
        value = PowerDocument.class,
        name = "power"
    ),
    @JsonSubTypes.Type(
        value = SquareRootDocument.class,
        name = "sqrt"
    ),
    @JsonSubTypes.Type(
        value = LogDocument.class,
        name = "log"
    ),
    @JsonSubTypes.Type(
        value = AbsoluteDocument.class,
        name = "absolute"
    ),
    @JsonSubTypes.Type(value = ComplexValueDocument.class, name = "complex")
})
public sealed interface ValueDocument
    permits AbsoluteDocument, AdditionDocument, ComplexValueDocument, DecimalLiteralDocument, DivisionDocument, EDocument, LogDocument,
    MultiplicationDocument, PiDocument, PowerDocument, RationalDocument, SquareRootDocument, SubtractionDocument {

}
