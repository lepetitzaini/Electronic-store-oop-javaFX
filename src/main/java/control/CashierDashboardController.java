package control;


import model.*;
import view.CashierDashboardView;
import view.ProductListView;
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


public class CashierDashboardController {

    private Cashier cashier;
    private CashierDashboardView view;
    private ArrayList<String> cartItems = new ArrayList<>();
    private ArrayList<Item> allItems = new ArrayList<>();
    private static double totalAmount;
    private Label totalAmountLabel;

    public CashierDashboardController(Cashier cashier, CashierDashboardView view) {
        this.cashier = cashier;
        this.view = view;
        loadItems();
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
        ProductListView products = ProductListView.searchable(allItems, searchBar);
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
            cartItems.add(ProductListView.labelFor(selected));
            totalAmount += selected.getSellingPrice();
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
        totalAmountLabel=createLabel("Total amount: "+CashierDashboardController.totalAmount ,14, "Bold");
        ObservableList<String> observableCartItems = FXCollections.observableArrayList(cartItems);
        ListView<String> cartListView = new ListView<>(observableCartItems);
      
       
        view.getRemoveItemButton().setOnAction(new EventHandler<ActionEvent>()
        
        {
        	@Override
        	public void handle(ActionEvent event) {
        		
            String selectedItem = cartListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
            	cartItems.remove(selectedItem);
                cartListView.getItems().remove(selectedItem);
                totalAmount-=extractPriceFromProduct(selectedItem.split(" - ")[0]);
                totalAmountLabel.setText("Total amount: "+CashierDashboardController.totalAmount); 
                System.out.println("Removed " + selectedItem + " from cart");
                
            }
            else {
            	showAlert("Not selected","Not selected");
            }
        	}
        });
        view.getCreateBillsButton().setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
           
                openGenerateBillsWindow(cartListView);
            }
        });
        HBox buttonLayout = new HBox(10);
        buttonLayout.getChildren().addAll(view.getRemoveItemButton(),view.getCreateBillsButton());
        viewCartLayout.getChildren().addAll(viewCartLabel, cartListView, buttonLayout,totalAmountLabel);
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

    private void openGenerateBillsWindow(ListView<String> cartList) {
        ArrayList<Item> selectedItems = new ArrayList<>();
        ArrayList<Integer> quantities = new ArrayList<>();
        for (String cartEntry : cartList.getItems()) {
            String itemName = cartEntry.split(" - ", 2)[0];
            selectedItems.add(findItemByName(itemName));
            quantities.add(1);
        }

        Bill bill;
        try {
            bill = cashier.createBill(selectedItems, quantities);
        } catch (IllegalArgumentException e) {
            showAlert("Checkout failed", e.getMessage());
            return;
        }

        Stage billStage = new Stage();
        VBox billLayout = new VBox(15);
        billLayout.setStyle("-fx-background-color: white; -fx-padding: 20;");
        Label billLabel = new Label("Bill Details");
        ListView<String> billList = new ListView<>();
        for (Item item : selectedItems) {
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
        totalAmount = 0;
        totalAmountLabel.setText("Total amount: " + totalAmount);
        cartList.getItems().clear();
        cartItems.clear();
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
    
    
    
    
    private void loadItems() {
    	
        for(Item item:cashier.getItem()) {
        	allItems.add(item);
        }
    }
    
    private Item findItemByName(String name) {
        for (int i = 0; i < this.allItems.size(); i++) {
            if (allItems.get(i).getItemName().equals(name)) {
                return allItems.get(i);
            }
        }
        return null;
    }

    private Label createLabel(String text, int fontSize, String fontWeight) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: " + fontSize + "px; -fx-font-weight: " + fontWeight + "; -fx-text-fill: black;");
        return label;
    }
    
    private double extractPriceFromProduct(String product) {
    	for(int i=0;i<allItems.size();i++) {
    		if(allItems.get(i).getItemName().equals(product))
    			return allItems.get(i).getSellingPrice();
    	}
    	
    		return 0.0;
       
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.show();
    }
}
