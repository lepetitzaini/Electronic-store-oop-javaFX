package view;

import control.CashierDashboardController;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Cashier;
import model.Item;

public class CashierDashboardView {

    private final Stage stage;
    private final Cashier cashier;
    private final TextField searchBar = new TextField();
    private final ProductListView productList;
    private Label totalLabel;

    private final Button addToCartButton;
    private final Button viewCartButton;
    private final Button startShiftButton;
    private final Button endShiftButton;
    private final Button generateBillsButton;

    public CashierDashboardView(Stage stage, Cashier cashier) {
        this.stage = stage;
        this.cashier = cashier;
        productList = ProductListView.searchable(cashier.getItem(), searchBar);

        addToCartButton = createButton("Add to Cart", 15);
        viewCartButton = createButton("View Cart", 15);
        startShiftButton = createButton("Start Shift", 15);
        endShiftButton = createButton("End Shift", 15);
        generateBillsButton=createButton("Generate Bills",15);
        new CashierDashboardController(cashier, this);

        showStockWarnings();
        showDashboard(createMenuBar(), createButtonLayout(), createItemsLayout(productList));
    }

    public void showDashboard(MenuBar menuBar, VBox buttonsLayout, VBox itemsLayout) {
        BorderPane layout = new BorderPane();
        layout.setTop(menuBar);
        layout.setLeft(buttonsLayout);
        layout.setCenter(itemsLayout);

        Scene scene = new Scene(layout, 1000, 600);
        stage.setScene(scene);
        stage.setTitle("Cashier Dashboard");
        stage.show();
    }

    public VBox createButtonLayout() {
        VBox buttonsLayout = new VBox(15);
        buttonsLayout.setStyle("-fx-background-color: #f4f4f4; -fx-padding: 10;");
        buttonsLayout.getChildren().addAll(
                createLabel("Cashier Dashboard", 18, "bold"),
                addToCartButton,
                viewCartButton,
                startShiftButton,
                endShiftButton,
                generateBillsButton
        );
        buttonsLayout.setPrefWidth(250);
        return buttonsLayout;
    }

    public Button createButton(String text, int fontSize) {
        Button button = new Button(text);
        button.setStyle("-fx-font-size: " + fontSize + "px; -fx-padding: 10px; -fx-background-color: #8FBC8F; -fx-text-fill: white;");
        button.setMinWidth(200);
        return button;
    }

    public MenuBar createMenuBar() {
        Menu profileMenu = new Menu("Profile");
        MenuItem viewProfileItem = new MenuItem("View Profile");
        MenuItem signOutItem = new MenuItem("Sign Out");

        profileMenu.getItems().addAll(viewProfileItem, signOutItem);

        MenuBar menuBar = new MenuBar();
        menuBar.getMenus().add(profileMenu);

        signOutItem.setOnAction(e -> signOut());
        viewProfileItem.setOnAction(e -> viewProfile());

        return menuBar;
    }

    private void signOut() {
        System.out.println("Signing out...");
        stage.close();
    }

    private void viewProfile() {
    	String profileDetails = "Cashier ID: " + cashier.getCashierId() + "\n";
        profileDetails += "Name: " + cashier.getName() + " " + cashier.getSurname() + "\n";
        profileDetails += "Role: " + cashier.getRole() + "\n";
        profileDetails += "Salary: $" + cashier.getSalary();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Profile");
        alert.setHeaderText("Profile Information");
        alert.setContentText(profileDetails);
        alert.showAndWait();
        System.out.println("Signing out...");
    }

    public VBox createItemsLayout(ListView<Item> productList) {
        Label sector = createLabel(sectorName(), 15, "bold");
        searchBar.setPromptText("Search Items...");
        VBox itemsLayout = new VBox(15);
        itemsLayout.setStyle("-fx-background-color: white; -fx-padding: 10;");
        itemsLayout.getChildren().addAll(
                createLabel("Sector", 16, "bold"),
                sector,
                createLabel("Search Items", 16, "bold"),
                searchBar,
                productList
        );

        productList.setOnMouseClicked(event -> {
            Item selectedProduct = productList.getSelectionModel().getSelectedItem();
            if (selectedProduct != null) {
                showProductDetails(selectedProduct);
            }
        });

        return itemsLayout;
    }

    private void showProductDetails(Item item) {
        Stage productDetailsStage = new Stage();
        VBox productDetailsLayout = new VBox(10);
        Label nameLabel = new Label("Product: " + item.getItemName());
        Label quantityLabel = new Label("Quantity: " + item.getQuantity());
        Label priceLabel = new Label("Price: $" + item.getSellingPrice());
        Label categoryLabel = new Label("Category: " + sectorName());
        String supplier = item.getSupplier() == null ? "Unknown" : item.getSupplier().getName();
        Label descriptionLabel = new Label("Supplier: " + supplier);

        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> productDetailsStage.close());

        productDetailsLayout.getChildren().addAll(nameLabel,quantityLabel, priceLabel, categoryLabel, descriptionLabel, closeButton);
        Scene productDetailsScene = new Scene(productDetailsLayout, 300, 200);
        productDetailsStage.setScene(productDetailsScene);
        productDetailsStage.setTitle(item.getItemName() + " Details");
        productDetailsStage.show();
    }

    private String sectorName() {
        return cashier.getSector() == null ? "Unassigned" : cashier.getSector().getSectorName();
    }

    private void showStockWarnings() {
        for (Item item : cashier.getItem()) {
            if (item.getQuantity() <= 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Item out of stock");
                alert.setHeaderText("Item name:" + item.getItemName());
                alert.setContentText("Item's quantity:" + item.getQuantity());
                alert.showAndWait();
            }
        }
    }

    public ListView<Item> getProductList() {
        return productList;
    }

    public Label getTotalLabel() {
        if (totalLabel == null) {
            totalLabel = new Label();
        }
        return totalLabel;
    }

    private Label createLabel(String text, int fontSize, String fontWeight) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: " + fontSize + "px; -fx-font-weight: " + fontWeight + "; -fx-text-fill: black;");
        return label;
    }

    public Button getAddToCartButton() {
        return addToCartButton;
    }

    public Button getViewCartButton() {
        return viewCartButton;
    }

    public Button getStartShiftButton() {
        return startShiftButton;
    }

    public Button getEndShiftButton() {
        return endShiftButton;
    }

    public Button getGenerateBillsButton() {
    	return this.generateBillsButton;
    }

    public ListView<Item> getItemsListView() {
        return productList;
    }

    public Scene getScene() {
        return stage.getScene();
    }

    public TextField getSearchBar() {
        return searchBar;
    }
}