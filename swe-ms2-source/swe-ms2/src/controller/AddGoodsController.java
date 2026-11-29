package controller;

import javafx.scene.control.Label;
import java.math.BigDecimal;

import application.Main;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.InventoryItem;
import model.ItemDetails;
import service.InventoryService;


public class AddGoodsController {

	//skeleton from controller class taken from SceneBuilder implementation
    @FXML
    private Button backButton;

    @FXML
    private TextField barcodeField;

    @FXML
    private TextArea commentsField;

    @FXML
    private Button confirmButton;

    @FXML
    private DatePicker expirationDateField;

    @FXML
    private TextField itemIdField;

    @FXML
    private TextField itemNameField;

    @FXML
    private TextField manufacturerField;

    @FXML
    private TextField placeOfOriginField;

    @FXML
    private Button previewButton;

    @FXML
    private TextField priceField;

    @FXML
    private TextField quantityField;

    @FXML
    private Button searchButton;
    
    @FXML
    private Label resultLabel;
    
    private InventoryService inventoryService;

	private boolean previewDone=false;
	private boolean itemSearched=false;
	private boolean newItem=false;
    
	public void setInventoryService(InventoryService inventoryService) {
    	this.inventoryService=inventoryService;
    }
	
	//Helper methods
	
	@FXML
    private void initialize() {
    	resetPreview();
    }
    
    private void resetPreview() {
		// TODO Auto-generated method stub
    	itemIdField.clear();
    	clearDetails();
        itemIdField.setEditable(true);

        barcodeField.setEditable(false);
        itemNameField.setEditable(false);
        priceField.setEditable(false);
        quantityField.setEditable(false);
        manufacturerField.setEditable(false);
        placeOfOriginField.setEditable(false);
        expirationDateField.setDisable(true);
        commentsField.setEditable(false);
        
        previewDone = false;
        itemSearched = false;
        newItem = false;

    	confirmButton.setDisable(true);
    	
	}
    private void clearDetails() {

        barcodeField.clear();
        itemNameField.clear();
        priceField.clear();
        quantityField.clear();
        manufacturerField.clear();
        placeOfOriginField.clear();
        expirationDateField.setValue(null);
        commentsField.clear();
    }
    private void enableFields(boolean enableStatus) {
    	quantityField.setEditable(true);
    	barcodeField.setEditable(enableStatus);
        itemNameField.setEditable(enableStatus);
        priceField.setEditable(enableStatus);
        manufacturerField.setEditable(enableStatus);
        placeOfOriginField.setEditable(enableStatus);
        expirationDateField.setDisable(!enableStatus);
        commentsField.setEditable(enableStatus);	
    }
    private void lockFields() {
    	itemIdField.setEditable(false);
    	quantityField.setEditable(false);
    	barcodeField.setEditable(false);
        itemNameField.setEditable(false);
        priceField.setEditable(false);
        quantityField.setEditable(false);
        manufacturerField.setEditable(false);
        placeOfOriginField.setEditable(false);
        expirationDateField.setDisable(true);
        commentsField.setEditable(false);
    	
    }


    
   //primary methods
    
  
    @FXML
    void handleConfirm(ActionEvent event) {
    	
    	if (!previewDone) {
    		resultLabel.setText("Preview the addition first.");
    		return;
    	}
    	
    	previewDone=false;
    	confirmButton.setDisable(true);
    	
    	try {
    		InventoryItem item = inventoryService.commitAddition();
    		System.out.println("Saved item name: " + item.getName());
    		resetPreview();
    		resultLabel.setText(String.format("Goods added successfully. Item: %s. Updated quantity: %d.",item.getName(),item.getAvailableQuantity()));
    	} catch (RuntimeException exception) {
    		 exception.printStackTrace();

    		    itemIdField.setEditable(true);
    		    enableFields(newItem);

    		    resultLabel.setText(
    		        "Error: " + exception.getClass().getSimpleName()
    		        + " - " + exception.getMessage());
    		        
    	}

    }

    @FXML
    void handlePreview(ActionEvent event) {
    	previewDone=false;
		confirmButton.setDisable(true);
    	
		if (!itemSearched) {
    		resultLabel.setText("Search for the item you want to preview first.");
    		return;
    	}
		
    	try {	
    		String id = itemIdField.getText().trim();
    		int quantity = Integer.parseInt(quantityField.getText().trim());
    		InventoryItem existingItem = inventoryService.findByCode(id);
    		BigDecimal price;
    		
    		if (existingItem==null ) {
    			price = new BigDecimal(priceField.getText().trim());
    			
    		}
    		else {
    			price=existingItem.getPrice();
    		}
    		
    		ItemDetails details =new ItemDetails(id,barcodeField.getText().trim(),
    		itemNameField.getText().trim(),price,manufacturerField.getText().trim(),
    		placeOfOriginField.getText().trim(),expirationDateField.getValue(),
    		commentsField.getText());
    		
    		System.out.println("Controller name: " + details.getName());
    		
    		int potentialQuantity = inventoryService.previewAddition(details, quantity);
    		int currentQuantity=0;
    		
    		if (existingItem!=null) {
    			currentQuantity=existingItem.getAvailableQuantity();
    		}
    		
    		
    		resultLabel.setText(String.format("Preview successful. Current quantity: %d. Quantity to add: %d. Final quantity: %d",
    		currentQuantity,quantity, potentialQuantity));
    		
    		previewDone=true;
    		
    		//fields cannot be changed after previewing
    		lockFields();
    		
    		confirmButton.setDisable(false);
    	
    	} catch (NumberFormatException exception) {
    		resultLabel.setText("Error: invalid numerical values.");
    	
    	} catch (RuntimeException exception) {
    		resultLabel.setText("Error: "+exception.getMessage());
    	}

    }

	@FXML
    void handleSearch(ActionEvent event) {
		//search button used as a reset button
		if (previewDone) {
		    resetPreview();
		    resultLabel.setText("Enter an item ID to start a new search.");
		    return;
		}
		
    	previewDone = false;
    	itemSearched=false;
    	confirmButton.setDisable(true);
    	
    	try {
    		String code = itemIdField.getText().trim();
    		
    		if (code.isEmpty()) {
    		    resultLabel.setText("Please enter an item ID or barcode.");
    		    return;
    		}
    		InventoryItem item = inventoryService.findByCode(code);
    		
    		if (item==null) {
    			newItem=true;
    			//all fields enabled so new item details can be entered
    			clearDetails();
    			enableFields(true);
    			resultLabel.setText("New item.Enter the required information.");
    			
    		} 
    		
    		else {
    			newItem=false;
    			itemIdField.setText(item.getItemId());
                barcodeField.setText(item.getBarcode());
                itemNameField.setText(item.getName());
                priceField.setText(item.getPrice().toString());
                manufacturerField.setText(item.getManufacturer());
                placeOfOriginField.setText(item.getPlaceOfOrigin());
                expirationDateField.setValue(item.getExpirationDate());
                commentsField.setText(item.getComments());
                quantityField.clear();
                
                //for exisiting item only allow the field "quantity to be added" to be changed
                enableFields(false);
                
                resultLabel.setText("Item found: "+item.getName()+" Current quantity: "
                +item.getAvailableQuantity()+" Enter quantity to be added.");
    		}
    		itemSearched=true;
    	} catch (RuntimeException exception) {
    		resultLabel.setText("Error occured."+exception.getMessage());
    	}

	}
	
	@FXML
	void handleBackToMain(ActionEvent event) {

	    try {
	        Stage stage = (Stage)
	                ((Node) event.getSource())
	                .getScene().getWindow();

	        Main.showMainMenu(stage);

	    } catch (Exception exception) {
	        resultLabel.setText(
	            "Error opening main menu: " +
	            exception.getMessage()
	        );
	    }
	}
	
}


