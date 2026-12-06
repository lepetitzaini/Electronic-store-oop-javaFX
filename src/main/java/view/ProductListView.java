package view;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import model.Item;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class ProductListView extends ListView<Item> {
    public ProductListView(ObservableList<Item> items) {
        super(items);
        setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : labelFor(item));
            }
        });
    }

    public static ProductListView searchable(List<Item> items, TextField search) {
        FilteredList<Item> matches = new FilteredList<>(FXCollections.observableArrayList(items));
        matches.predicateProperty().bind(Bindings.createObjectBinding(() -> {
            String term = Objects.toString(search.getText(), "").toLowerCase(Locale.ROOT);
            return item -> Objects.toString(item.getItemName(), "")
                    .toLowerCase(Locale.ROOT).contains(term);
        }, search.textProperty()));
        return new ProductListView(matches);
    }

    public static String labelFor(Item item) {
        return item.getItemName() + " - " + item.getSellingPrice();
    }
}
