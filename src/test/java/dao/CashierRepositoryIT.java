package dao;

import model.Cashier;
import org.junit.jupiter.api.Test;
import support.StoreFixture;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static java.nio.file.StandardOpenOption.APPEND;
import static org.junit.jupiter.api.Assertions.*;

class CashierRepositoryIT extends StoreFixture {
    private static final Path FILE = DATA.resolve("cashiers.dat");
    private final CashierRepository repository = CashierRepository.local();

    @Test
    void updatesOneCashierInALegacyAppendedStream() throws Exception {
        Cashier first = cashier("C01");
        Cashier second = cashier("C02");
        try (var output = new ObjectOutputStream(Files.newOutputStream(FILE))) {
            output.writeObject(first);
        }
        try (var output = new HeaderlessObjectOutputStream(Files.newOutputStream(FILE, APPEND))) {
            output.writeObject(second);
        }

        first.setPermission(false);

        List<Cashier> saved = records("cashiers.dat", Cashier.class);
        assertEquals(List.of("C01", "C02"), saved.stream().map(Cashier::getCashierId).toList());
        assertFalse(saved.get(0).hasPermissionToWork());
        assertTrue(saved.get(1).hasPermissionToWork());
    }

    @Test
    void renamingACashierReplacesEarlierCopiesOfThatRecord() throws IOException {
        Cashier first = cashier("C01");
        cashier("C02");
        cashier("C01");

        first.setCashierId("C03");

        List<Cashier> cashiers = repository.findAll();
        assertEquals(List.of("C03", "C02"), cashiers.stream().map(Cashier::getCashierId).toList());
        assertTrue(cashiers.get(0).logIn("C03", "test"));
    }

    @Test
    void savingRefusesToReplaceAStreamWithATruncatedRecord() throws IOException {
        Cashier first = cashier("C01");
        cashier("C02");
        byte[] file = Files.readAllBytes(FILE);
        byte[] truncated = Arrays.copyOf(file, file.length - 2);
        Files.write(FILE, truncated);

        assertThrows(IOException.class, () -> repository.save("C01", first));
        assertArrayEquals(truncated, Files.readAllBytes(FILE));
    }
}
