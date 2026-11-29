package controller;

import java.math.BigDecimal;

import java.math.RoundingMode;
import application.Main;
import facade.SalesFacade;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.InventoryItem;
import model.Sale;
import model.SaleItem;
import model.SalesReceipt;
import service.DiscountTaxPolicyService.PolicyException;
import service.SaleService.CommitFailedException;

// controller of ProcessSaleView.fxml (UC13 Process Sale, with UC14-UC17);
// every action goes through the SalesFacade, and the show... methods update the screen
public class ProcessSaleController {
	private SalesFacade facade;

	// header
	@FXML private BorderPane mainPane;
	@FXML private Label saleIdLabel;
	@FXML private Label saleStatusLabel;
	@FXML private Button newSaleButton;
	@FXML private Button backButton;

	// item entry and sale lines
	@FXML private TextField codeField;
	@FXML private TextField qtyField;
	@FXML private Button addItemButton;
	@FXML private Label entryErrorLabel;
	@FXML private Button removeItemButton;
	@FXML private TableView<SaleItem> linesTable;
	@FXML private TableColumn<SaleItem, String> itemIdColumn;
	@FXML private TableColumn<SaleItem, String> nameColumn;
	@FXML private TableColumn<SaleItem, Integer> qtyColumn;
	@FXML private TableColumn<SaleItem, BigDecimal> unitPriceColumn;
	@FXML private TableColumn<SaleItem, BigDecimal> lineTotalColumn;

	// payable amount, sale actions and status bar
	@FXML private Label subtotalLabel;
	@FXML private Label discountLabel;
	@FXML private Label taxLabel;
	@FXML private Label totalLabel;
	@FXML private Button calculateTotalButton;
	@FXML private Button confirmSaleButton;
	@FXML private Button showReceiptButton;
	@FXML private Button cancelSaleButton;
	@FXML private Label statusLabel;

	// pop-ups
	@FXML private StackPane confirmPane;
	@FXML private StackPane errorPane;
	@FXML private Label errorTitleLabel;
	@FXML private Label errorMessageLabel;
	@FXML private StackPane receiptPane;
	@FXML private TextArea receiptArea;

	// receives the shared SalesFacade from whoever loads this screen; call it right after loading the FXML
	public void setFacade(SalesFacade facade) {
		this.facade = facade;
	}

	// called by FXMLLoader once the controls exist: tells each table column what to show from a sale line
	@FXML
	private void initialize() {
		itemIdColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getItem().getItemId()));
		nameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getItem().getName()));
		qtyColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getQuantity()));
		unitPriceColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(twoDecimals(cell.getValue().getUnitPrice())));
		lineTotalColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(twoDecimals(cell.getValue().calculateSubtotal())));
		linesTable.getSelectionModel().selectedItemProperty().addListener((observable, oldLine, newLine) -> updateRemoveButton());
	}

	// ---------- actions: the controller operations from the class diagram ----------

	// UC13: starts a new pending sale and clears the screen for it (New Sale button)
	public void startSale() {
		if (facade == null) {
			showError("Not connected", "This screen has no SalesFacade. Call setFacade(...) after loading the FXML.");
			return;
		}
		Sale sale = facade.startSale();
		linesTable.getItems().clear();
		clearEntry();
		showAmounts(sale);
		saleIdLabel.setText("Sale " + sale.getSaleId());
		saleStatusLabel.setText("PENDING");
		statusLabel.setText("Sale " + sale.getSaleId() + " started. Enter the first item.");
		showReceiptButton.setDisable(true);
		setSaleControls(true);
		codeField.requestFocus();
	}

	// reads the code and quantity typed in and enters them (Add Item button, or Enter in either field)
	@FXML
	private void handleAddItem() {
		int qty;
		try {
			qty = Integer.parseInt(qtyField.getText().trim());
		} catch (NumberFormatException e) {
			showQuantityError("Invalid value. Quantity must be a whole number.");
			return;
		}
		enterItem(codeField.getText().trim(), qty);
	}

	// UC13/UC14: adds the item and quantity to the current sale; UC14 checks the code, the quantity and the stock
	public void enterItem(String code, int qty) {
		try {
			showLine(facade.enterItem(code, qty));
		} catch (IllegalArgumentException e) {
			// UC14 rejected the entry and its message says why; the inventory is only used to pick which error it is
			if (isInInventory(code)) {
				showQuantityError(e.getMessage());
			} else {
				showUnknownItem(e.getMessage());
			}
		}
	}

	// removes the line selected in the table (Remove Line button)
	@FXML
	private void handleRemoveItem() {
		SaleItem line = linesTable.getSelectionModel().getSelectedItem();
		if (line == null) {
			showEntryError("Select a line in the table to remove it.");
			return;
		}
		removeItem(line.getItem().getItemId());
	}

	// UC13: removes an item's line from the current sale; the total then needs calculating again
	public void removeItem(String code) {
		try {
			facade.removeItem(code);
			refreshLines();
			showAmounts(facade.getCurrentSale());
			entryErrorLabel.setText("");
			statusLabel.setText("Item " + code + " removed from the sale.");
		} catch (IllegalArgumentException e) {
			showEntryError(e.getMessage());
		}
	}

	// UC15/UC16: calculates the current sale's payable amount (Calculate Total button)
	public void requestTotal() {
		try {
			showPayableAmount(facade.requestTotal());
		} catch (PolicyException | IllegalStateException e) {
			showCalculationError(e.getMessage());
		}
	}

	// UC13: completes the current sale (Confirm Sale button); the facade recalculates the total, rechecks
	// and deducts the stock and records the sale and its receipt, undoing everything if a step fails
	public void confirmSale() {
		try {
			facade.confirmSale();
			showCompletion();
		} catch (CommitFailedException e) {
			showCommitError(e.getMessage());
		} catch (IllegalArgumentException e) {
			showStockError(e.getMessage());
		} catch (PolicyException | IllegalStateException e) {
			showCalculationError(e.getMessage());
		}
	}

	// UC13: shows the receipt of the completed sale (Show Receipt button)
	public void requestReceipt() {
		SalesReceipt receipt = facade.requestReceipt();
		if (receipt == null) {
			showError("No receipt", "Sale " + facade.getCurrentSale().getSaleId() + " has no receipt because it was not completed.");
			return;
		}
		displayReceipt(receipt);
	}

	// UC17: asks the salesperson to confirm before the pending sale is cancelled (Cancel Sale button)
	public void requestCancellation() {
		if (facade.requestCancellation()) {
			askForConfirmation();
		} else {
			statusLabel.setText("There is no pending sale to cancel.");
		}
	}

	// UC17: cancels the pending sale if the salesperson confirmed; if they declined, it stays pending
	public void confirmOrDeclineCancellation(boolean confirmed) {
		closePopUp(confirmPane);
		try {
			facade.confirmCancellation(confirmed);
		} catch (IllegalStateException e) {
			// the cancellation could not be recorded, so the facade reopened the sale
			showError("Sale not cancelled", e.getMessage());
			keepSalePending();
			return;
		}
		if (confirmed) {
			showCancellation();
		} else {
			keepSalePending();
		}
	}

	// Keep Sale button in the confirmation pop-up
	@FXML
	private void handleKeepSale() {
		confirmOrDeclineCancellation(false);
	}

	// Cancel Sale button in the confirmation pop-up
	@FXML
	private void handleConfirmCancel() {
		confirmOrDeclineCancellation(true);
	}

	// OK button in the error pop-up
	@FXML
	private void closeError() {
		closePopUp(errorPane);
	}

	// Close button in the receipt pop-up
	@FXML
	private void closeReceipt() {
		closePopUp(receiptPane);
	}

	// ---------- screen updates: the view operations from the class diagram ----------
	
	// Back button: returns to the main menu
	@FXML
	private void handleBackToMain() {
		try {
			Stage stage = (Stage) mainPane.getScene().getWindow();
			Main.showMainMenu(stage);
		} catch (Exception e) {
			showError("Main menu not opened", e.getMessage());
		}
	}
	
	// shows the line of the item just entered; an item entered again updates its existing row
	private void showLine(SaleItem line) {
		refreshLines();
		linesTable.getSelectionModel().select(line);
		linesTable.scrollTo(line);
		showAmounts(facade.getCurrentSale());
		clearEntry();
		statusLabel.setText(line.getItem().getName() + " added. Quantity in this sale: " + line.getQuantity() + ".");
		codeField.requestFocus();
	}

	// UC14: the code is missing or no inventory item has it
	private void showUnknownItem(String message) {
		showEntryError(message);
	}

	// UC14: the quantity isn't a positive whole number, or there isn't enough stock for it
	private void showQuantityError(String message) {
		showEntryError(message);
	}

	// UC15: shows the subtotal, discount, tax and total that were just calculated
	private void showPayableAmount(BigDecimal amount) {
		showAmounts(facade.getCurrentSale());
		statusLabel.setText("Amount due: " + money(amount) + ".");
	}

	// UC15/UC16: the discount and tax rules could not be applied, or the sale has no items
	private void showCalculationError(String message) {
		showError("Total not calculated", message);
	}

	// UC17: opens the confirmation pop-up
	private void askForConfirmation() {
		showPopUp(confirmPane);
	}

	// UC17: the sale was cancelled and recorded without touching the stock
	private void showCancellation() {
		Sale sale = facade.getCurrentSale();
		saleStatusLabel.setText("CANCELLED");
		statusLabel.setText("Sale " + sale.getSaleId() + " cancelled. Stock was not changed.");
		setSaleControls(false);
	}

	// UC17: the salesperson declined, or the cancellation failed, so the sale carries on
	private void keepSalePending() {
		statusLabel.setText("Sale " + facade.getCurrentSale().getSaleId() + " is still pending.");
	}

	// UC13: the sale was completed, so its controls lock and its receipt can be shown
	private void showCompletion() {
		Sale sale = facade.getCurrentSale();
		showAmounts(sale);
		saleStatusLabel.setText("COMPLETED");
		statusLabel.setText("Sale " + sale.getSaleId() + " completed. Total paid: " + money(sale.getTotalAmount()) + ".");
		setSaleControls(false);
		showReceiptButton.setDisable(false);
	}

	// UC13: recording the sale failed, so the facade undid every change and the sale is still pending
	private void showCommitError(String message) {
		showError("Sale not completed", message);
	}

	// UC13: an item left the inventory or no longer has enough stock; nothing was deducted
	private void showStockError(String message) {
		showError("Stock check failed", message);
	}

	// UC13: shows the receipt text in the receipt pop-up
	private void displayReceipt(SalesReceipt receipt) {
		receiptArea.setText(receipt.generateReceipt());
		showPopUp(receiptPane);
	}

	// ---------- helpers ----------

	// shows a problem with the entered item on the red line under the entry fields
	private void showEntryError(String message) {
		entryErrorLabel.setText(message);
	}

	// shows the error pop-up with a title and the message from the system
	private void showError(String title, String message) {
		errorTitleLabel.setText(title);
		errorMessageLabel.setText(message);
		showPopUp(errorPane);
	}

	// opens a pop-up and disables the window behind it until the pop-up is closed
	private void showPopUp(StackPane popUp) {
		mainPane.setDisable(true);
		popUp.setVisible(true);
	}

	// closes a pop-up and gives the keyboard back to the code field if a sale is pending
	private void closePopUp(StackPane popUp) {
		popUp.setVisible(false);
		mainPane.setDisable(false);
		if (!codeField.isDisabled()) {
			codeField.requestFocus();
		}
	}

	// enables the controls of a pending sale, or only New Sale once the sale is completed or cancelled
	private void setSaleControls(boolean pending) {
		newSaleButton.setDisable(pending);
		backButton.setDisable(pending);
		codeField.setDisable(!pending);
		qtyField.setDisable(!pending);
		addItemButton.setDisable(!pending);
		calculateTotalButton.setDisable(!pending);
		confirmSaleButton.setDisable(!pending);
		cancelSaleButton.setDisable(!pending);
		updateRemoveButton();
	}

	// Remove Line works only while the sale is pending and a line is selected
	private void updateRemoveButton() {
		boolean pending = facade != null && facade.getCurrentSale() != null && facade.getCurrentSale().isPending();
		removeItemButton.setDisable(!pending || linesTable.getSelectionModel().getSelectedItem() == null);
	}

	// shows the current sale's lines again, since a line's quantity may have changed in place
	private void refreshLines() {
		linesTable.getItems().setAll(facade.getCurrentSale().getLines());
		linesTable.refresh();
	}

	// shows the sale's amounts, or "-" while they need calculating because the lines changed
	private void showAmounts(Sale sale) {
		boolean calculated = sale.isTotalCalculated();
		subtotalLabel.setText(calculated ? money(sale.getSubtotal()) : "-");
		discountLabel.setText(calculated ? money(sale.getDiscountAmount()) : "-");
		taxLabel.setText(calculated ? money(sale.getTaxAmount()) : "-");
		totalLabel.setText(calculated ? money(sale.getTotalAmount()) : "-");
	}

	// empties the code field, puts the quantity back to 1 and clears the error line
	private void clearEntry() {
		codeField.clear();
		qtyField.setText("1");
		entryErrorLabel.setText("");
	}

	// returns true if an inventory item has this ID or barcode; only used to choose between the two UC14 errors
	private boolean isInInventory(String code) {
		for (InventoryItem item : facade.getInventory()) {
			if (code.equals(item.getItemId()) || code.equals(item.getBarcode())) {
				return true;
			}
		}
		return false;
	}

	private static BigDecimal twoDecimals(BigDecimal amount) {
		return amount.setScale(2, RoundingMode.HALF_UP);
	}

	private static String money(BigDecimal amount) {
		return twoDecimals(amount).toPlainString();
	}
}
