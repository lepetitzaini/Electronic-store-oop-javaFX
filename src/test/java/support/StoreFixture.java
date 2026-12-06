package support;

import model.Cashier;
import model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ResourceLock("store-data")
public abstract class StoreFixture {
    protected static final Path DATA = Path.of("src", "dao");

    @BeforeEach
    protected final void prepareStore() throws IOException {
        // Legacy model constructors open src/dao relative to the test JVM.
        Path workingDirectory = Path.of("").toRealPath();
        String root = System.getProperty("store.test.root");
        if (root == null || !Path.of(root).toRealPath().equals(workingDirectory.getParent())) {
            throw new IllegalStateException("Run the store tests through Maven in its isolated test directory.");
        }
        Files.createDirectories(DATA);
        if (!DATA.toRealPath().startsWith(workingDirectory)) {
            throw new IOException("Test data must stay in the test working directory.");
        }
        try (DirectoryStream<Path> old = Files.newDirectoryStream(DATA, "{*.dat,Bill*.txt}")) {
            for (Path file : old) {
                Files.delete(file);
            }
        }
    }

    protected static Cashier cashier(String id, Item... items) {
        return new Cashier("Test", "Cashier", LocalDate.of(2000, 1, 1), 1,
                "Test address", id, "test", id + "-employee", "Cashier", 100,
                null, new ArrayList<>(List.of(items)));
    }

    protected static <T> List<T> records(String filename, Class<T> type)
            throws IOException, ClassNotFoundException {
        List<T> result = new ArrayList<>();
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(DATA.resolve(filename)))) {
            while (true) {
                try {
                    result.add(type.cast(input.readObject()));
                } catch (EOFException endOfRecords) {
                    return result;
                }
            }
        }
    }

    protected static Cashier savedCashier() throws IOException, ClassNotFoundException {
        List<Cashier> saved = records("cashiers.dat", Cashier.class);
        assertEquals(1, saved.size(), "cashier records on disk");
        return saved.get(0);
    }

    protected static Set<Path> receipts() throws IOException {
        Set<Path> files = new HashSet<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(DATA, "Bill*.txt")) {
            stream.forEach(files::add);
        }
        return files;
    }
}
