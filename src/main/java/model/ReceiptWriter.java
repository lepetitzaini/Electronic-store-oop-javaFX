package model;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.List;

final class ReceiptWriter {
    private ReceiptWriter() {
    }

    static void write(File file, int billNumber, Cashier cashier,
                      List<Item> items, List<Integer> quantities, double total) {
        try (PrintWriter writer = new PrintWriter(file)) {
            writer.println(billNumber);
            writer.println("Cashier: " + cashier.getName() + cashier.getSurname());
            writer.println();

            for (int i = 0; i < items.size(); i++) {
                Item item = items.get(i);
                writer.println(" Item name: " + item.getItemName()
                        + " Price:  " + item.getSellingPrice()
                        + " Quantity:  " + quantities.get(i));
            }
            writer.println("Total price: " + total);
        } catch (FileNotFoundException e) {
            System.out.println("Cannot write to file");
        }
    }
}
