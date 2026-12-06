package control;


import model.Bill;
import model.Cashier;
import model.Item;
import view.CashierDashboardView;
import view.ProductListView;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TextField;
import java.io.*;
import java.util.ArrayList;
import java.util.List;


public class CashierDashboardController {

    private final Cashier cashier;
    private final CashierDashboardView view;
    private final ObservableList<Item> cartItems = FXCollections.observableArrayList();
    private final StringBinding cartTotal = Bindings.createStringBinding(
            () -> "Total amount: " + cartTotalAmount(), cartItems);

    public CashierDashboardController(Cashier cashier, CashierDashboardView view) {
        this.cashier = cashier;
        this.view = view;
        setUpButtonActions();
    }

    private void setUpButtonActions() {
        view.getAddToCartButton().setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                openAddToCartWindow();
            }
        });

        view.getViewCartButton().setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                openViewCartWindow();
            }
        });

        view.getStartShiftButton().setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                openStartShiftWindow();
            }
        });
        

        view.getEndShiftButton().setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                openEndShiftWindow();
            }
        });

       view.getGenerateBillsButton().setOnAction(new EventHandler<ActionEvent>() {
       @Override
       public void handle(ActionEvent event)
       {
    	   
    	   openGenerateBillsWindow();
       }
       
       });
    }

    private void openAddToCartWindow() {
        Stage addToCartStage = new Stage();
        VBox addToCartLayout = new VBox(10);
        TextField searchBar = new TextField();
        searchBar.setPromptText("Search Items...");
        ProductListView products = ProductListView.searchable(cashier.getItem(), searchBar);
        Button addToCartButton = new Button("Add to Cart");
        addToCartButton.setOnAction(e -> {
            Item selected = products.getSelectionModel().getSelectedItem();
            if (selected == null) {
                return;
            }
            if (selected.getQuantity() <= 0) {
                showAlert("Not possible", "Item is empty");
                return;
            }
            cartItems.add(selected);
        });
        addToCartLayout.getChildren().addAll(searchBar, products, addToCartButton);
        Scene addToCartScene = new Scene(addToCartLayout, 400, 300);
        addToCartStage.setTitle("Add to Cart");
        addToCartStage.setScene(addToCartScene);
        addToCartStage.show();
    }

    private void openViewCartWindow() {
        Stage viewCartStage = new Stage();
        VBox viewCartLayout = new VBox(10);
        Label viewCartLabel = new Label("Cart Items:");
        Label totalAmountLabel = createLabel("", 14, "Bold");
        totalAmountLabel.textProperty().bind(cartTotal);
        ProductListView cartListView = new ProductListView(cartItems);

        Button removeItem = view.createButton("Remove Item", 15);
        removeItem.setOnAction(event -> {
            int index = cartListView.getSelectionModel().getSelectedIndex();
            if (index < 0) {
                showAlert("Not selected", "Not selected");
                return;
            }
            cartItems.remove(index);
        });
        Button createBill = view.createButton("Create Bill", 15);
        createBill.setOnAction(event -> checkoutCart());
        HBox buttonLayout = new HBox(10, removeItem, createBill);
        viewCartLayout.getChildren().addAll(viewCartLabel, cartListView, buttonLayout, totalAmountLabel);
        Scene viewCartScene = new Scene(viewCartLayout, 400, 300);
        viewCartStage.setTitle("View Cart");
        viewCartStage.setScene(viewCartScene);
        viewCartStage.show();
    }

    private void openStartShiftWindow() {
        Stage startShiftStage = new Stage();
        StackPane startShiftLayout = new StackPane();
        Label startShiftLabel = new Label("Start Shift");
        startShiftLayout.getChildren().add(startShiftLabel);
        Scene startShiftScene = new Scene(startShiftLayout, 300, 200);
        startShiftStage.setTitle("Start Shift");
        startShiftStage.setScene(startShiftScene);
        startShiftStage.show();
        cashier.startShift();
        System.out.println("Shift Started");
    }

    private void openEndShiftWindow() {
        Stage endShiftStage = new Stage();
        StackPane endShiftLayout = new StackPane();
        Label endShiftLabel = new Label("End Shift");
        endShiftLayout.getChildren().add(endShiftLabel);
        Scene endShiftScene = new Scene(endShiftLayout, 300, 200);
        endShiftStage.setTitle("End Shift");
        endShiftStage.setScene(endShiftScene);
        endShiftStage.show();
        cashier.endShift();
        System.out.println("Shift Ended");
    }

    private double cartTotalAmount() {
        double total = 0;
        for (Item item : cartItems) {
            total += item.getSellingPrice();
        }
        return total;
    }

    private void checkoutCart() {
        List<Item> soldItems = new ArrayList<>(cartItems);
        Bill bill;
        try {
            bill = cashier.checkout(soldItems);
        } catch (IllegalArgumentException e) {
            showAlert("Checkout failed", e.getMessage());
            return;
        }

        cartItems.clear();
        showBill(bill, soldItems);
    }

    private void showBill(Bill bill, List<Item> soldItems) {
        Stage billStage = new Stage();
        VBox billLayout = new VBox(15);
        billLayout.setStyle("-fx-background-color: white; -fx-padding: 20;");
        Label billLabel = new Label("Bill Details");
        ListView<String> billList = new ListView<>();
        for (Item item : soldItems) {
            billList.getItems().add(item.getItemName() + "-" + item.getSellingPrice());
        }
        Label totalLabel = createLabel("Total: $" + bill.getTotalAmountOfBill(), 16, "normal");

        Button closeBillButton = view.createButton("Close", 14);
        closeBillButton.setOnAction(closeEvent -> billStage.close());
        billLayout.getChildren().addAll(billLabel, billList, totalLabel, closeBillButton);

        Scene billScene = new Scene(billLayout, 400, 300);
        billStage.setScene(billScene);
        billStage.setTitle("Create Bill");
        billStage.show();
    }

    private void openGenerateBillsWindow() {
    
    	 Stage generateBillStage = new Stage();
         VBox billLayout = new VBox(15);
         billLayout.setStyle("-fx-background-color: white; -fx-padding: 20;");
         Label billLabel = createLabel("Generated Bills:", 15, "bold");

         ListView<String> billList = new ListView<>();
         ArrayList<Bill> history = cashier.getbills();
         for (int i = history.size() - 1; i >= 0; i--) {
             Bill bill = history.get(i);
             billList.getItems().add("Bill " + bill.getBillNumber() + " - " + bill.getCreated());
             File file = bill.getFile();
             if (file.exists() && file.canRead()) {
                 try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                     String line;
                     while ((line = reader.readLine()) != null) {
                         if (line.startsWith(" Item name:") || line.startsWith("Total price:")) {
                             billList.getItems().add(line);
                         }
                     }
                 } catch (IOException x) {
                     System.out.println("Error reading file: " + x.getMessage());
                     x.printStackTrace();
                 }
             } else {
                 System.out.println("File does not exist or cannot be read: " + file.getAbsolutePath());
             }
             
             
         };
         Label totalBills = new Label("Total Bills created: " + cashier.getBillsCount());
         billLayout.getChildren().addAll(billLabel, billList, totalBills);

         Scene billScene = new Scene(billLayout, 600, 700);
         generateBillStage.setScene(billScene);
         generateBillStage.setTitle("All Generated Bills");
         generateBillStage.show();
         
         
    }
    
    
    
    
    private Label createLabel(String text, int fontSize, String fontWeight) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: " + fontSize + "px; -fx-font-weight: " + fontWeight + "; -fx-text-fill: black;");
        return label;
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.show();
    }
}
