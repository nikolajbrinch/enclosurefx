package org.enclosurefx.ui.driver;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import org.enclosurefx.physics.calculations.PhysicalInputValidation;
import org.enclosurefx.physics.calculations.ThieleSmallQValidation;
import org.enclosurefx.ui.i18n.Messages;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.driver.DriverCharacteristics;
import org.enclosurefx.domain.driver.DriverLimits;
import org.enclosurefx.domain.driver.LoudspeakerDriver;
import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.MissingValue;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.parameter.Parameters;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Inductance;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.MechanicalResistance;
import org.enclosurefx.domain.quantity.NominalImpedance;
import org.enclosurefx.domain.quantity.Power;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.UnitConversions;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.enclosurefx.ui.DecimalParser;

public final class DriverEditorDialogController {

  private final BigDecimalEvaluator evaluator =
      new BigDecimalEvaluator(DecimalMath.MC);

  private final DecimalParser decimalParser = new DecimalParser();

  private final List<Runnable> parameterCommits = new ArrayList<>();

  private final Set<TextField> modifiedFields = new HashSet<>();

  @FXML
  private ComboBox<String> manufacturerField;

  @FXML
  private TextField modelField;

  @FXML
  private TextField nominalDiameterField;

  @FXML
  private TextField nominalImpedanceField;

  @FXML
  private TextField fsField;

  @FXML
  private TextField qesField;

  @FXML
  private TextField qmsField;

  @FXML
  private TextField qtsField;

  @FXML
  private TextField vasField;

  @FXML
  private TextField reField;

  @FXML
  private TextField leField;

  @FXML
  private TextField sdField;

  @FXML
  private TextField mmsField;

  @FXML
  private TextField cmsField;

  @FXML
  private TextField blField;

  @FXML
  private TextField rmsField;

  @FXML
  private TextField xmaxField;

  @FXML
  private TextField aesPowerField;

  @FXML
  private TextField programPowerField;

  @FXML
  private Label nominalDiameterOriginLabel;

  @FXML
  private Label nominalImpedanceOriginLabel;

  @FXML
  private Label fsOriginLabel;

  @FXML
  private Label qesOriginLabel;

  @FXML
  private Label qmsOriginLabel;

  @FXML
  private Label qtsOriginLabel;

  @FXML
  private Label vasOriginLabel;

  @FXML
  private Label reOriginLabel;

  @FXML
  private Label leOriginLabel;

  @FXML
  private Label sdOriginLabel;

  @FXML
  private Label mmsOriginLabel;

  @FXML
  private Label cmsOriginLabel;

  @FXML
  private Label blOriginLabel;

  @FXML
  private Label rmsOriginLabel;

  @FXML
  private Label xmaxOriginLabel;

  @FXML
  private Label aesPowerOriginLabel;

  @FXML
  private Label programPowerOriginLabel;

  @FXML
  private CheckBox activeCheckBox;

  private DriverCatalogEntry result;
  private DriverCatalogEntry template;

  private DriverParameterEditor parameterEditor;

  private DriverCharacteristics characteristics =
      new DriverCharacteristics(missing(), missing(), missing());

  private boolean refreshing;
  private boolean editing;

  @FXML
  private void initialize() {
    installParameterListeners();
    installModifiedListeners();
  }

  private void installParameterListeners() {
    onCommit(
        fsField,
        parameters -> parameters.withFs(
            parameter(fsField, value ->
                Frequency.hertz(decimalParser.parse(value))
            )
        )
    );

    onCommit(
        qesField,
        parameters -> parameters.withQes(
            parameter(qesField, value ->
                QFactor.of(decimalParser.parse(value))
            )
        )
    );

    onCommit(
        qmsField,
        parameters -> parameters.withQms(
            parameter(qmsField, value ->
                QFactor.of(decimalParser.parse(value))
            )
        )
    );

    onCommit(
        qtsField,
        parameters -> parameters.withQts(
            parameter(qtsField, value ->
                QFactor.of(decimalParser.parse(value))
            )
        )
    );

    onCommit(
        vasField,
        parameters -> parameters.withVas(
            parameter(vasField, value ->
                new Volume(
                    decimalParser.parse(value)
                        .multiply(UnitConversions.CUBIC_METRES_PER_LITRE)
                )
            )
        )
    );

    onCommit(
        reField,
        parameters -> parameters.withRe(
            parameter(reField, value ->
                Resistance.ohms(decimalParser.parse(value))
            )
        )
    );

    onCommit(
        leField,
        parameters -> parameters.withLe(
            parameter(leField, value ->
                new Inductance(
                    decimalParser.parse(value)
                        .multiply(UnitConversions.HENRIES_PER_MILLIHENRY)
                )
            )
        )
    );

    onCommit(
        sdField,
        parameters -> parameters.withSd(
            parameter(sdField, value ->
                new Area(
                    decimalParser.parse(value)
                        .multiply(
                            UnitConversions.SQUARE_METRES_PER_SQUARE_CENTIMETRE
                        )
                )
            )
        )
    );

    onCommit(
        mmsField,
        parameters -> parameters.withMms(
            parameter(mmsField, value ->
                new Mass(
                    decimalParser.parse(value)
                        .multiply(UnitConversions.KILOGRAMS_PER_GRAM)
                )
            )
        )
    );

    onCommit(
        cmsField,
        parameters -> parameters.withCms(
            parameter(cmsField, value ->
                new Compliance(
                    decimalParser.parse(value)
                        .multiply(UnitConversions.METRES_PER_MILLIMETRE)
                )
            )
        )
    );

    onCommit(
        blField,
        parameters -> parameters.withBl(
            parameter(blField, value ->
                new ForceFactor(decimalParser.parse(value))
            )
        )
    );

    onCommit(
        rmsField,
        parameters -> parameters.withRms(
            parameter(rmsField, value ->
                new MechanicalResistance(decimalParser.parse(value))
            )
        )
    );
  }

  private void onCommit(
      TextField field,
      UnaryOperator<ThieleSmallParameters> change
  ) {
    var modified = new SimpleBooleanProperty(false);

    field.textProperty().addListener((observable, oldValue, newValue) -> {
      if (!refreshing) {
        modified.set(true);
      }
    });

    Runnable commit = () -> {
      if (!modified.get() || parameterEditor == null) {
        return;
      }

      parameterEditor.update(change);

      modified.set(false);
      modifiedFields.remove(field);
    };

    parameterCommits.add(commit);

    field.focusedProperty().addListener((observable, wasFocused, isFocused) -> {
      if (!isFocused && modified.get()) {
        commit.run();
        refreshParameters();
      }
    });

    field.setOnAction(event -> {
      if (modified.get()) {
        commit.run();
        refreshParameters();
      }
    });
  }

  private void installModifiedListeners() {
    List.of(
        nominalDiameterField,
        nominalImpedanceField,
        xmaxField,
        aesPowerField,
        programPowerField
    ).forEach(field ->
        field.textProperty().addListener((observable, oldValue, newValue) -> {
          if (!refreshing) {
            modifiedFields.add(field);
          }
        })
    );
  }

  public void setTemplate(DriverCatalogEntry entry) {
    this.template = entry;

    var initialParameters = entry == null
        ? emptyParameters()
        : entry.driver().parameters();

    parameterEditor = new DriverParameterEditor(initialParameters);

    refreshing = true;

    try {
      activeCheckBox.setSelected(true);

      if (entry != null) {
        var driver = entry.driver();

        characteristics = driver.characteristics();

        manufacturerField.getEditor().setText(driver.manufacturer());
        modelField.setText(driver.model());
        activeCheckBox.setSelected(driver.active());

        set(
            nominalDiameterField,
            nominalDiameterOriginLabel,
            driver.nominalDiameter(),
            length -> length.metres()
                .divide(UnitConversions.METRES_PER_INCH)
        );

        set(
            nominalImpedanceField,
            nominalImpedanceOriginLabel,
            driver.nominalImpedance(),
            NominalImpedance::ohms
        );

        var limits = driver.limits();

        set(
            xmaxField,
            xmaxOriginLabel,
            limits.xmax(),
            length -> length.metres()
                .divide(UnitConversions.METRES_PER_MILLIMETRE)
        );

        set(
            aesPowerField,
            aesPowerOriginLabel,
            limits.aesPower(),
            Power::watts
        );

        set(
            programPowerField,
            programPowerOriginLabel,
            limits.programPower(),
            Power::watts
        );
      }

      refreshParameters();

      modifiedFields.clear();

    } finally {
      refreshing = false;
    }
  }

  private ThieleSmallParameters emptyParameters() {
    return new ThieleSmallParameters(
        missing(),
        missing(),
        missing(),
        missing(),
        missing(),
        missing(),
        missing(),
        missing(),
        missing(),
        missing(),
        missing(),
        missing()
    );
  }

  private void refreshParameters() {
    var wasRefreshing = refreshing;
    refreshing = true;

    try {
      var parameters = parameterEditor.parameters();

      set(fsField, fsOriginLabel, parameters.fs(), Frequency::hertz);

      set(qesField, qesOriginLabel, parameters.qes(), QFactor::value);

      set(qmsField, qmsOriginLabel, parameters.qms(), QFactor::value);

      set(qtsField, qtsOriginLabel, parameters.qts(), QFactor::value);

      set(
          vasField,
          vasOriginLabel,
          parameters.vas(),
          volume -> volume.cubicMetres()
              .divide(UnitConversions.CUBIC_METRES_PER_LITRE)
      );

      set(reField, reOriginLabel, parameters.re(), Resistance::ohms);

      set(
          leField,
          leOriginLabel,
          parameters.le(),
          inductance -> inductance.henries()
              .divide(UnitConversions.HENRIES_PER_MILLIHENRY)
      );

      set(
          sdField,
          sdOriginLabel,
          parameters.sd(),
          area -> area.squareMetres()
              .divide(UnitConversions.SQUARE_METRES_PER_SQUARE_CENTIMETRE)
      );

      set(
          mmsField,
          mmsOriginLabel,
          parameters.mms(),
          mass -> mass.kilograms()
              .divide(UnitConversions.KILOGRAMS_PER_GRAM)
      );

      set(
          cmsField,
          cmsOriginLabel,
          parameters.cms(),
          compliance -> compliance.metresPerNewton()
              .divide(UnitConversions.METRES_PER_MILLIMETRE)
      );

      set(blField, blOriginLabel, parameters.bl(), ForceFactor::teslaMetres);

      set(
          rmsField,
          rmsOriginLabel,
          parameters.rms(),
          MechanicalResistance::newtonSecondsPerMetre
      );

      showDriverValidation(fsField, fsOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.fs(), Frequency::hertz), null);
      showDriverValidation(qesField, qesOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.qes(), QFactor::value),
          ThieleSmallQValidation.cannotDeriveQes(parameters)
              ? "validation_qes_not_derivable" : null);
      showDriverValidation(qmsField, qmsOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.qms(), QFactor::value),
          ThieleSmallQValidation.cannotDeriveQms(parameters)
              ? "validation_qms_not_derivable" : null);
      showDriverValidation(qtsField, qtsOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.qts(), QFactor::value), null);
      showDriverValidation(vasField, vasOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.vas(), Volume::cubicMetres), null);
      showDriverValidation(reField, reOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.re(), Resistance::ohms), null);
      showDriverValidation(sdField, sdOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.sd(), Area::squareMetres), null);
      showDriverValidation(mmsField, mmsOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.mms(), Mass::kilograms), null);
      showDriverValidation(cmsField, cmsOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.cms(), Compliance::metresPerNewton), null);
      showDriverValidation(blField, blOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.bl(), ForceFactor::teslaMetres), null);
      showDriverValidation(rmsField, rmsOriginLabel,
          PhysicalInputValidation.nonPositive(parameters.rms(),
              MechanicalResistance::newtonSecondsPerMetre), null);

    } finally {
      refreshing = wasRefreshing;
    }
  }

  /**
   * Exactly one diagnosis per field. Nonphysical values take precedence
   * over an error deriving a missing Q parameter.
   */
  private static void showDriverValidation(TextField field, Label originLabel,
      boolean invalidValue, String derivationMessageKey) {
    var messageKey = DriverFieldValidation.messageKey(invalidValue, derivationMessageKey);
    var message = messageKey == null ? null : Messages.get(messageKey);

    field.setTooltip(message == null ? null : new Tooltip(message));
    originLabel.setTooltip(message == null ? null : new Tooltip(message));
    field.getStyleClass().remove("validation-error");
    originLabel.getStyleClass().remove("validation-error");
    if (message != null) {
      field.getStyleClass().add("validation-error");
      originLabel.getStyleClass().add("validation-error");
      originLabel.setText("!");
    }
  }

  public void setManufacturers(List<String> manufacturers) {
    manufacturerField.setItems(FXCollections.observableArrayList(manufacturers));
    manufacturerField.setEditable(true);
  }

  @FXML
  private void ok() {
    var manufacturer = manufacturer();
    var model = text(modelField);

    if (manufacturer.isEmpty() || model.isEmpty()) {
      return;
    }

    // Commit pending T/S edits before creating the driver.
    parameterCommits.forEach(Runnable::run);

    refreshParameters();

    result = new DriverCatalogEntry(
        editing ? template.id() : null,
        DriverSource.USER,
        new LoudspeakerDriver(
            manufacturer.orElseThrow(),
            model.orElseThrow(),
            activeCheckBox.isSelected(),
            nominalDiameter(),
            nominalImpedance(),
            parameterEditor.parameters(),
            limits(),
            characteristics
        ),
        editing ? template.catalogData() : DriverCatalogData.empty()
    );

    close();
  }

  @FXML
  private void cancel() {
    result = null;
    close();
  }

  public Optional<DriverCatalogEntry> result() {
    return Optional.ofNullable(result);
  }

  private Optional<String> manufacturer() {
    var value = manufacturerField.getEditor().getText();

    if (value == null || value.isBlank()) {
      return Optional.empty();
    }

    return Optional.of(value.trim());
  }

  private ParameterValue<Length> nominalDiameter() {
    return parameter(
        nominalDiameterField,
        original(
            driver -> driver.nominalDiameter()
        ),
        value -> new Length(
            decimalParser.parse(value)
                .multiply(UnitConversions.METRES_PER_INCH)
        )
    );
  }

  private ParameterValue<NominalImpedance> nominalImpedance() {
    return parameter(
        nominalImpedanceField,
        original(
            driver -> driver.nominalImpedance()
        ),
        value -> new NominalImpedance(decimalParser.parse(value))
    );
  }

  private DriverLimits limits() {
    return new DriverLimits(
        parameter(
            xmaxField,
            original(driver -> driver.limits().xmax()),
            value -> new Length(
                decimalParser.parse(value)
                    .multiply(UnitConversions.METRES_PER_MILLIMETRE)
            )
        ),
        parameter(
            aesPowerField,
            original(driver -> driver.limits().aesPower()),
            value -> Power.watts(decimalParser.parse(value))
        ),
        parameter(
            programPowerField,
            original(driver -> driver.limits().programPower()),
            value -> Power.watts(decimalParser.parse(value))
        )
    );
  }

  private <T> ParameterValue<T> original(
      Function<LoudspeakerDriver, ParameterValue<T>> extractor
  ) {
    if (template == null) {
      return missing();
    }

    return extractor.apply((LoudspeakerDriver) template.driver());
  }

  private <T> ParameterValue<T> parameter(
      TextField field,
      ParameterValue<T> original,
      Function<String, T> mapper
  ) {
    if (!modifiedFields.contains(field)) {
      return original;
    }

    return parameter(field, mapper);
  }

  private <T> ParameterValue<T> parameter(
      TextField field,
      Function<String, T> mapper
  ) {
    return text(field)
        .map(value -> supplied(mapper.apply(value)))
        .orElseGet(Parameters::missing);
  }

  private <T> void set(
      TextField field,
      Label originLabel,
      ParameterValue<T> parameter,
      Function<T, Value> valueMapper
  ) {
    field.clear();

    parameter.optional()
        .map(valueMapper)
        .map(evaluator::apply)
        .map(this::format)
        .ifPresent(field::setText);

    originLabel.setText(switch (parameter) {
      case SuppliedValue<?> ignored -> "S";
      case CalculatedValue<?> ignored -> "C";
      case MissingValue<?> ignored -> "M";
    });
  }

  private Optional<String> text(TextField field) {
    var value = field.getText();

    if (value == null || value.isBlank()) {
      return Optional.empty();
    }

    return Optional.of(value.trim());
  }

  private String format(BigDecimal value) {
    return value.stripTrailingZeros().toPlainString();
  }

  private void close() {
    modelField.getScene().getWindow().hide();
  }

  public void setEditing(boolean editing) {
    this.editing = editing;
  }
}
