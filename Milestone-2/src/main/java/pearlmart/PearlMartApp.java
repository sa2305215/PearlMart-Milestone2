package pearlmart;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Objects;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public final class PearlMartApp extends Application {
    private final Inventory inventory = new Inventory();
    private final SalesFacade sales = new SalesFacade(inventory, new SalesFacade.PricingRules(
        new BigDecimal("0.05"), new BigDecimal("100"), BigDecimal.ZERO));
    private final ListView<String> stock = new ListView<>();
    private final ListView<SalesFacade.Line> lines = new ListView<>();
    private final Label feedback = new Label();
    private final TextArea totals = new TextArea();

    @Override public void start(Stage stage) throws IOException {
        loadSample();
        refreshStock();
        stock.setPrefHeight(135);
        totals.setEditable(false);
        totals.setPrefRowCount(7);
        lines.setPrefHeight(130);
        lines.setCellFactory(view -> new ListCell<>() {
            @Override protected void updateItem(SalesFacade.Line line, boolean empty) {
                super.updateItem(line, empty);
                setText(empty ? null : "%s (%s) × %d @ %s = %s".formatted(
                    line.name(), line.itemId(), line.quantity(), line.price(), line.amount()));
            }
        });
        TabPane tabs = new TabPane(new Tab("Add Goods", goodsPane()), new Tab("Process Sale", salePane()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        feedback.setWrapText(true);
        VBox root = new VBox(10, new Label("Shared inventory · QAR"), stock, tabs, feedback);
        root.setPadding(new Insets(16));
        VBox.setVgrow(tabs, Priority.ALWAYS);
        stage.setTitle("PearlMart");
        stage.setScene(new Scene(root, 840, 760));
        stage.show();
    }

    private VBox goodsPane() {
        TextField key = field("Item ID");
        TextField barcode = field("Barcode");
        TextField name = field("Name");
        TextField price = field("Selling price");
        TextField manufacturer = field("Manufacturer");
        TextField origin = field("Origin");
        DatePicker expiration = new DatePicker();
        expiration.setEditable(false);
        TextField comments = field("Comments");
        TextField quantity = field("Quantity");
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        int row = 0;
        for (TextField input : new TextField[]{key, barcode, name, price, manufacturer, origin, comments, quantity})
            form.addRow(row++, new Label(input.getPromptText()), input);
        form.addRow(row, new Label("Expiration (optional)"), expiration);
        Button register = action("Register new item", () -> {
            Inventory.Item item = inventory.register(new Inventory.Item(key.getText(), barcode.getText(), name.getText(),
                new BigDecimal(price.getText().strip()), manufacturer.getText(), origin.getText(),
                expiration.getValue(), comments.getText(), quantity(quantity)));
            showStockUpdate(item);
        });
        Button restock = action("Increase existing stock", () -> showStockUpdate(inventory.restock(key.getText(), quantity(quantity))));
        Button lookup = action("Look up item", () -> {
            Inventory.Item item = inventory.require(key.getText());
            feedback.setText(item.name() + " · available " + item.quantity() + " · QAR " + item.price());
        });
        return new VBox(10, new Label("Enter an item ID or barcode to look up or restock existing goods."),
            form, new HBox(8, lookup, register, restock));
    }

    private VBox salePane() {
        TextField key = field("Item ID or barcode");
        TextField quantity = field("Quantity");
        Button start = action("Start sale", () -> {
            sales.start();
            totals.clear();
            feedback.setText("Sale started.");
        });
        Button add = action("Set item quantity", () -> {
            sales.setLine(key.getText(), quantity(quantity));
            refreshLines();
            feedback.setText("Sale line saved.");
        });
        Button remove = action("Remove selected line", () -> {
            SalesFacade.Line selected = lines.getSelectionModel().getSelectedItem();
            if (selected == null) throw new IllegalArgumentException("Select a line to remove.");
            sales.removeLine(selected.itemId());
            refreshLines();
        });
        Button calculate = action("Calculate total", () -> totals.setText(formatTotals(sales.quote())));
        Button confirm = action("Confirm sale", () -> {
            SalesFacade.SalesReceipt receipt = sales.confirm();
            refreshStock();
            refreshLines();
            StringBuilder text = new StringBuilder("Sales receipt ").append(receipt.id()).append('\n');
            for (SalesFacade.Line line : receipt.lines())
                text.append("%s × %d @ %s = %s%n".formatted(line.name(), line.quantity(), line.price(), line.amount()));
            totals.setText(text.append(formatTotals(receipt.totals())).toString());
            feedback.setText("Sale completed and stock updated.");
        });
        Button cancel = action("Cancel pending sale", () -> {
            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION, "Cancel the pending sale?", ButtonType.YES, ButtonType.NO);
            if (dialog.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                SalesFacade.Cancellation cancellation = sales.cancel();
                refreshLines();
                feedback.setText("Cancellation recorded: " + cancellation.id());
            }
        });
        return new VBox(8, new HBox(8, start, key, quantity, add, remove), lines,
            new HBox(8, calculate, confirm, cancel), totals);
    }

    private static String formatTotals(SalesFacade.Totals value) {
        return "Subtotal: %s%nDiscount: %s%nTax: %s%nPayable: %s QAR".formatted(
            value.subtotal(), value.discount(), value.tax(), value.payable());
    }

    private Button action(String title, Runnable body) {
        Button button = new Button(title);
        button.setOnAction(event -> {
            feedback.setText("");
            try { body.run(); }
            catch (IllegalArgumentException error) { feedback.setText(error.getMessage() == null ? "Enter valid values." : error.getMessage()); }
        });
        return button;
    }

    private static TextField field(String prompt) {
        TextField input = new TextField();
        input.setPromptText(prompt);
        input.setAccessibleText(prompt);
        return input;
    }

    private static int quantity(TextField input) {
        try { return Integer.parseInt(input.getText().strip()); }
        catch (NumberFormatException error) { throw new IllegalArgumentException("Enter a whole-number quantity."); }
    }

    private void showStockUpdate(Inventory.Item item) {
        refreshStock();
        feedback.setText(item.name() + " · available " + item.quantity() + " · stock movement recorded.");
    }

    private void refreshStock() {
        stock.getItems().setAll(inventory.items().stream().map(item ->
            "%s · %s · %d available · QAR %s".formatted(item.id(), item.name(), item.quantity(), item.price())).toList());
    }

    private void refreshLines() {
        lines.getItems().setAll(sales.lines());
        totals.clear();
    }

    private void loadSample() throws IOException {
        var stream = Objects.requireNonNull(getClass().getResourceAsStream("/sample-inventory.tsv"));
        try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            reader.readLine();
            for (String row; (row = reader.readLine()) != null; ) {
                String[] value = row.split("\t", -1);
                inventory.register(new Inventory.Item(value[0], value[1], value[2], new BigDecimal(value[3]),
                    value[4], value[5], value[6].isEmpty() ? null : LocalDate.parse(value[6]),
                    value[7], Integer.parseInt(value[8])));
            }
        }
    }

    public static void main(String[] args) { launch(args); }
}
