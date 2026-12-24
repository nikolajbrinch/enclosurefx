package org.enclosurefx.driver.persistence.v1.repositories;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.driver.*;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.domain.quantity.*;
import org.enclosurefx.persistence.jdbc.RowMapper;
import org.enclosurefx.driver.persistence.v1.documents.parameter.ParameterDocument;
import org.enclosurefx.driver.persistence.v1.mappers.parameter.ParameterDocumentMapper;
import tools.jackson.databind.json.JsonMapper;

final class DriverRowMapper implements RowMapper<DriverCatalogEntry> {
  static final String[] PARAMETER_COLUMNS = {"NOMINAL_DIAMETER", "NOMINAL_IMPEDANCE", "FS", "QES", "QMS", "QTS", "VAS", "RE", "LE", "SD", "MMS", "CMS", "BL", "RMS", "XMAX", "AES_POWER", "PROGRAM_POWER", "REFERENCE_EFFICIENCY", "SENSITIVITY", "VOLTAGE_SENSITIVITY"};
  private final JsonMapper json;
  private final ParameterDocumentMapper parameters = new ParameterDocumentMapper();

  DriverRowMapper(JsonMapper json) {
    this.json = json;
  }

  private ParameterDocument read(ResultSet rs, String column) throws SQLException {
    String value = rs.getString(column);
    if (value == null) throw new SQLException("Missing parameter " + column);
    return json.readValue(value, ParameterDocument.class);
  }

  @Override public DriverCatalogEntry map(ResultSet rs) throws SQLException {
    var driver = new LoudspeakerDriver(
        rs.getString("MANUFACTURER"), rs.getString("MODEL"), rs.getBoolean("ACTIVE"),
        parameters.toDomain(read(rs, "NOMINAL_DIAMETER"), Length::metres),
        parameters.toDomain(read(rs, "NOMINAL_IMPEDANCE"), NominalImpedance::ohms),
        new ThieleSmallParameters(
            parameters.toDomain(read(rs, "FS"), Frequency::new),
            parameters.toDomain(read(rs, "QES"), QFactor::new),
            parameters.toDomain(read(rs, "QMS"), QFactor::new),
            parameters.toDomain(read(rs, "QTS"), QFactor::new),
            parameters.toDomain(read(rs, "VAS"), Volume::new),
            parameters.toDomain(read(rs, "RE"), Resistance::new),
            parameters.toDomain(read(rs, "LE"), Inductance::new),
            parameters.toDomain(read(rs, "SD"), Area::new),
            parameters.toDomain(read(rs, "MMS"), Mass::new),
            parameters.toDomain(read(rs, "CMS"), Compliance::new),
            parameters.toDomain(read(rs, "BL"), ForceFactor::new),
            parameters.toDomain(read(rs, "RMS"), MechanicalResistance::new)),
        new DriverLimits(
            parameters.toDomain(read(rs, "XMAX"), Length::metres),
            parameters.toDomain(read(rs, "AES_POWER"), Power::watts),
            parameters.toDomain(read(rs, "PROGRAM_POWER"), Power::watts)),
        new DriverCharacteristics(
            parameters.toDomain(read(rs, "REFERENCE_EFFICIENCY"), Efficiency::ratio),
            parameters.toDomain(read(rs, "SENSITIVITY"), Decibel::decibels),
            parameters.toDomain(read(rs, "VOLTAGE_SENSITIVITY"), Decibel::decibels))
    );
    return new DriverCatalogEntry(new DriverId(UUID.fromString(rs.getString("ID"))),
        DriverSource.valueOf(rs.getString("SOURCE")), driver);
  }

  String[] write(Driver driver) {
    return new String[] {
      json.writeValueAsString(parameters.toDocument(driver.nominalDiameter(), Length::metres)),
      json.writeValueAsString(parameters.toDocument(driver.nominalImpedance(), NominalImpedance::ohms)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().fs(), Frequency::hertz)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().qes(), QFactor::value)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().qms(), QFactor::value)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().qts(), QFactor::value)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().vas(), Volume::cubicMetres)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().re(), Resistance::ohms)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().le(), Inductance::henries)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().sd(), Area::squareMetres)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().mms(), Mass::kilograms)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().cms(), Compliance::metresPerNewton)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().bl(), ForceFactor::teslaMetres)),
      json.writeValueAsString(parameters.toDocument(driver.parameters().rms(), MechanicalResistance::newtonSecondsPerMetre)),
      json.writeValueAsString(parameters.toDocument(driver.limits().xmax(), Length::metres)),
      json.writeValueAsString(parameters.toDocument(driver.limits().aesPower(), Power::watts)),
      json.writeValueAsString(parameters.toDocument(driver.limits().programPower(), Power::watts)),
      json.writeValueAsString(parameters.toDocument(driver.characteristics().referenceEfficiency(), Efficiency::ratio)),
      json.writeValueAsString(parameters.toDocument(driver.characteristics().sensitivity(), Decibel::decibels)),
      json.writeValueAsString(parameters.toDocument(driver.characteristics().voltageSensitivity(), Decibel::decibels))
    };
  }
}
