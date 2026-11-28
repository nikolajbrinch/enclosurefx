package org.enclosurefx.domain.driver;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Inductance;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.MechanicalResistance;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Volume;

public record ThieleSmallParameters(
    ParameterValue<Frequency> fs,
    ParameterValue<QFactor> qes,
    ParameterValue<QFactor> qms,
    ParameterValue<QFactor> qts,
    ParameterValue<Volume> vas,
    ParameterValue<Resistance> re,
    ParameterValue<Inductance> le,
    ParameterValue<Area> sd,
    ParameterValue<Mass> mms,
    ParameterValue<Compliance> cms,
    ParameterValue<ForceFactor> bl,
    ParameterValue<MechanicalResistance> rms
) {

  public ThieleSmallParameters withFs(ParameterValue<Frequency> value) {
    return new ThieleSmallParameters(value, qes, qms, qts, vas, re, le, sd, mms, cms, bl, rms);
  }

  public ThieleSmallParameters withQes(ParameterValue<QFactor> value) {
    return new ThieleSmallParameters(fs, value, qms, qts, vas, re, le, sd, mms, cms, bl, rms);
  }

  public ThieleSmallParameters withQms(ParameterValue<QFactor> value) {
    return new ThieleSmallParameters(fs, qes, value, qts, vas, re, le, sd, mms, cms, bl, rms);
  }

  public ThieleSmallParameters withQts(ParameterValue<QFactor> value) {
    return new ThieleSmallParameters(fs, qes, qms, value, vas, re, le, sd, mms, cms, bl, rms);
  }

  public ThieleSmallParameters withVas(ParameterValue<Volume> value) {
    return new ThieleSmallParameters(fs, qes, qms, qts, value, re, le, sd, mms, cms, bl, rms);
  }

  public ThieleSmallParameters withRe(ParameterValue<Resistance> value) {
    return new ThieleSmallParameters(fs, qes, qms, qts, vas, value, le, sd, mms, cms, bl, rms);
  }

  public ThieleSmallParameters withLe(ParameterValue<Inductance> value) {
    return new ThieleSmallParameters(fs, qes, qms, qts, vas, re, value, sd, mms, cms, bl, rms);
  }

  public ThieleSmallParameters withSd(ParameterValue<Area> value) {
    return new ThieleSmallParameters(fs, qes, qms, qts, vas, re, le, value, mms, cms, bl, rms);
  }

  public ThieleSmallParameters withMms(ParameterValue<Mass> value) {
    return new ThieleSmallParameters(fs, qes, qms, qts, vas, re, le, sd, value, cms, bl, rms);
  }

  public ThieleSmallParameters withCms(ParameterValue<Compliance> value) {
    return new ThieleSmallParameters(fs, qes, qms, qts, vas, re, le, sd, mms, value, bl, rms);
  }

  public ThieleSmallParameters withBl(ParameterValue<ForceFactor> value) {
    return new ThieleSmallParameters(fs, qes, qms, qts, vas, re, le, sd, mms, cms, value, rms);
  }

  public ThieleSmallParameters withRms(ParameterValue<MechanicalResistance> value) {
    return new ThieleSmallParameters(fs, qes, qms, qts, vas, re, le, sd, mms, cms, bl, value);
  }
}
