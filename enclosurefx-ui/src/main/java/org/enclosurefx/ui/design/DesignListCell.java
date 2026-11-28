package org.enclosurefx.ui.design;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.stage.Popup;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.ui.i18n.Messages;
import org.enclosurefx.workspace.graph.DesignLineStyle;
import org.enclosurefx.workspace.graph.DesignColourSlot;

final class DesignListCell extends ListCell<LoudspeakerDesign> {
  private final Set<LoudspeakerDesignId> graphedDesignIds;
  private final Consumer<LoudspeakerDesign> onIsolate;
  private final Function<LoudspeakerDesignId, String> colourForDesign;
  private final Function<LoudspeakerDesignId, DesignColourSlot> colourSlotForDesign;
  private final BiConsumer<LoudspeakerDesignId, DesignColourSlot> onColourChanged;
  private final Supplier<List<String>> colourPalette;
  private final Function<LoudspeakerDesignId, DesignLineStyle> lineStyleForDesign;
  private final Function<LoudspeakerDesignId, DesignLineStyle> lineSlotForDesign;
  private final BiConsumer<LoudspeakerDesignId, DesignLineStyle> onLineStyleChanged;
  private final Supplier<List<DesignLineStyle>> linePalette;
  private final BiConsumer<LoudspeakerDesignId, Boolean> onVisibilityChanged;
  private final DesignListCellContent content = DesignListCellContent.create();
  private Popup activePopup;

  DesignListCell(Set<LoudspeakerDesignId> graphedDesignIds,
      BiConsumer<LoudspeakerDesignId, Boolean> onVisibilityChanged,
      Consumer<LoudspeakerDesign> onIsolate,
      Function<LoudspeakerDesignId, String> colourForDesign,
      Function<LoudspeakerDesignId, DesignColourSlot> colourSlotForDesign,
      BiConsumer<LoudspeakerDesignId, DesignColourSlot> onColourChanged,
      Supplier<List<String>> colourPalette,
      Function<LoudspeakerDesignId, DesignLineStyle> lineStyleForDesign,
      Function<LoudspeakerDesignId, DesignLineStyle> lineSlotForDesign,
      BiConsumer<LoudspeakerDesignId, DesignLineStyle> onLineStyleChanged,
      Supplier<List<DesignLineStyle>> linePalette) {
    this.graphedDesignIds = graphedDesignIds;
    this.onVisibilityChanged = onVisibilityChanged;
    this.onIsolate = onIsolate;
    this.colourForDesign = colourForDesign;
    this.colourSlotForDesign = colourSlotForDesign;
    this.onColourChanged = onColourChanged;
    this.colourPalette = colourPalette;
    this.lineStyleForDesign = lineStyleForDesign;
    this.lineSlotForDesign = lineSlotForDesign;
    this.onLineStyleChanged = onLineStyleChanged;
    this.linePalette = linePalette;

    content.colourButton().setAccessibleText(Messages.get("design_colour_picker"));
    content.lineButton().setAccessibleText(Messages.get("design_line_picker"));
    content.colourButton().setOnAction(event -> showColourPalette());
    content.lineButton().setOnAction(event -> showLinePalette());

    setOnMouseClicked(event -> {
      if (event.getClickCount() == 2 && !isEmpty() && getItem() != null
          && !inside(content.checkBox(), event.getSceneX(), event.getSceneY())
          && !inside(content.colourButton(), event.getSceneX(), event.getSceneY())
          && !inside(content.lineButton(), event.getSceneX(), event.getSceneY())) {
        onIsolate.accept(getItem());
      }
    });
    content.checkBox().setOnAction(event -> updateGraphSelection());
  }

  private static boolean inside(Node node, double x, double y) {
    return node.localToScene(node.getBoundsInLocal()).contains(x, y);
  }

  @Override
  protected void updateItem(LoudspeakerDesign design, boolean empty) {
    super.updateItem(design, empty);
    if (empty || design == null) {
      hidePopup();
      setGraphic(null);
      setText(null);
      return;
    }
    content.label().setText(design.loudspeaker().name());
    content.colourSwatch().setFill(Color.web(colourForDesign.apply(design.id())));
    content.linePreview().getStrokeDashArray().setAll(dashArray(lineStyleForDesign.apply(design.id())));
    content.checkBox().setSelected(graphedDesignIds.contains(design.id()));
    setGraphic(content.root());
    setText(null);
  }

  private void showColourPalette() {
    var design = getItem();
    if (design == null) return;
    var id = design.id();
    var grid = newPaletteGrid();
    grid.getStyleClass().add("design-colour-palette");
    grid.setHgap(2);
    grid.setVgap(2);
    grid.setPadding(new Insets(5));
    var colours = colourPalette.get();
    var selectedSlot = colourSlotForDesign.apply(id);
    for (int index = 0; index < colours.size(); index++) {
      final var slot = DesignColourSlot.atPalettePosition(index);
      var colour = colours.get(index);
      var choice = new Button();
      choice.setGraphic(new Rectangle(15, 15, Color.web(colour)));
      choice.getStyleClass().addAll("design-palette-choice", "design-colour-choice");
      if (slot == selectedSlot) {
        choice.getStyleClass().add("design-colour-choice-selected");
      }
      choice.setAccessibleText(Messages.get("settings_graph_palette_entry", index + 1));
      choice.setOnAction(event -> {
        hidePopup();
        onColourChanged.accept(id, slot);
      });
      grid.add(choice, index % 4, index / 4);
    }
    showPopup(content.colourButton(), grid);
  }

  private void showLinePalette() {
    var design = getItem();
    if (design == null) return;
    var id = design.id();
    var grid = newPaletteGrid();
    var styles = linePalette.get();
    var selectedStyle = lineSlotForDesign.apply(id);
    for (int index = 0; index < styles.size(); index++) {
      var style = styles.get(index);
      var line = new Line(2, 9, 46, 9);
      line.setStrokeWidth(2);
      line.getStyleClass().add("design-line-preview-stroke");
      line.getStrokeDashArray().setAll(dashArray(style));
      var choice = new Button();
      choice.setGraphic(line);
      choice.getStyleClass().addAll("design-palette-choice", "design-pattern-choice");
      if (style == selectedStyle) choice.getStyleClass().add("design-pattern-choice-selected");
      var name = Messages.get("design_line_style_" + style.name().toLowerCase(Locale.ROOT));
      choice.setAccessibleText(name);
      Tooltip.install(choice, new Tooltip(name));
      choice.setOnAction(event -> {
        hidePopup();
        onLineStyleChanged.accept(id, style);
      });
      grid.add(choice, 0, index);
    }
    showPopup(content.lineButton(), grid);
  }

  private static GridPane newPaletteGrid() {
    var grid = new GridPane();
    grid.setHgap(5);
    grid.setVgap(5);
    grid.setPadding(new Insets(8));
    grid.getStyleClass().add("design-palette-popup");
    return grid;
  }

  private void showPopup(Node anchor, GridPane palette) {
    hidePopup();
    if (anchor.getScene() == null || anchor.getScene().getWindow() == null) return;
    Bounds bounds = anchor.localToScreen(anchor.getBoundsInLocal());
    if (bounds == null) return;
    var popup = new Popup();
    popup.setAutoHide(true);
    popup.setHideOnEscape(true);
    popup.getContent().add(palette);
    popup.getScene().getStylesheets().setAll(anchor.getScene().getStylesheets());
    activePopup = popup;
    popup.setOnHidden(event -> {
      if (activePopup == popup) activePopup = null;
    });
    popup.show(anchor.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY() + 2);
  }

  private void hidePopup() {
    if (activePopup != null) {
      activePopup.hide();
      activePopup = null;
    }
  }

  static List<Double> dashArray(DesignLineStyle style) {
    return switch (style) {
      case SOLID -> List.of();
      case DASHED -> List.of(8.0, 5.0);
      case DOTTED -> List.of(2.0, 4.0);
      case DASH_DOT -> List.of(8.0, 4.0, 2.0, 4.0);
    };
  }

  private void updateGraphSelection() {
    var design = getItem();
    if (design != null) onVisibilityChanged.accept(design.id(), content.checkBox().isSelected());
  }
}
