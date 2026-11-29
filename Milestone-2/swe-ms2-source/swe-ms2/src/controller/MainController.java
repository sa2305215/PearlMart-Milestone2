
package controller;

import java.io.IOException;

import facade.SalesFacade;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.InventoryService;

public class MainController {

    private InventoryService inventoryService;
    private SalesFacade salesFacade;

    // Receive the shared services from Main.java
    public void setInventoryService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public void setFacade(SalesFacade salesFacade) {
        this.salesFacade = salesFacade;
    }

    // UC04: Open Add Goods screen
    @FXML
    private void handleOpenAddGoods(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/AddGoods.fxml")
            );

            Parent root = loader.load();

            AddGoodsController controller = loader.getController();
            controller.setInventoryService(inventoryService);

            Stage stage = (Stage)
                ((Node) event.getSource()).getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("PearlMart - Add Goods");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // UC13: Open Process Sale screen
    @FXML

    private void handleOpenProcessSale(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/ProcessSaleView.fxml")
            );

            Parent root = loader.load();

            ProcessSaleController controller =
                loader.getController();
            System.out.println("SalesFacade: " + salesFacade);

            controller.setFacade(salesFacade);

            Stage stage = (Stage)
                ((Node) event.getSource())
                .getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("PearlMart - Process Sale");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

