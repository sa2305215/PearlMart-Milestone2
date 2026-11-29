

package application;

import controller.MainController;
import facade.SalesFacade;
import factory.StandardItemCreator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.InventoryItemContainer;
import repository.InventoryMovementContainer;
import repository.RuleContainer;
import repository.SalesContainer;
import repository.SalesReceiptContainer;
import service.InventoryService;

public class Main extends Application {

    private static InventoryService inventoryService;
    private static SalesFacade salesFacade;

    @Override
    public void start(Stage primaryStage) throws Exception {

        // Shared inventory containers for UC04 and UC13
        InventoryItemContainer itemContainer =
                new InventoryItemContainer();

        InventoryMovementContainer movementContainer =
                new InventoryMovementContainer();

        // UC04 - Add Goods
        inventoryService = new InventoryService(
                itemContainer,
                movementContainer,
                new StandardItemCreator()
        );

        // UC13 - Process Sale
        SalesContainer salesContainer =
                new SalesContainer();

        SalesReceiptContainer receiptContainer =
                new SalesReceiptContainer();

        RuleContainer ruleContainer =
                new RuleContainer();

        salesFacade = new SalesFacade(
                itemContainer,
                movementContainer,
                salesContainer,
                receiptContainer,
                ruleContainer
        );

        // Display the main menu
        showMainMenu(primaryStage);
    }

    public static void showMainMenu(Stage stage)
            throws Exception {

        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource("/view/Main.fxml")
        );

        Parent root = loader.load();

        MainController controller = loader.getController();

        controller.setInventoryService(inventoryService);
        controller.setFacade(salesFacade);

        stage.setScene(new Scene(root));
        stage.setTitle("PearlMart - Main Menu");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
