package dao;

import model.Cashier;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PushbackInputStream;
import java.io.StreamCorruptedException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.function.Consumer;

import static java.io.ObjectStreamConstants.TC_CLASSDESC;
import static java.io.ObjectStreamConstants.TC_OBJECT;
import static java.io.ObjectStreamConstants.TC_RESET;
import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.WRITE;

public final class CashierRepository {
    private static final CashierRepository LOCAL =
            new CashierRepository(Path.of("src", "dao", "cashiers.dat"));

    private final Path file;
    private final Path lockFile;

    private CashierRepository(Path file) {
        this.file = file.toAbsolutePath();
        this.lockFile = this.file.resolveSibling("cashiers.dat.lock");
    }

    public static CashierRepository local() {
        return LOCAL;
    }

    public List<Cashier> findAll() throws IOException {
        List<Cashier> cashiers = new ArrayList<>();
        try (var bytes = new PushbackInputStream(new BufferedInputStream(Files.newInputStream(file)), 3)) {
            int first = bytes.read();
            if (first == -1) {
                return cashiers;
            }
            bytes.unread(first);
            try (var input = new ObjectInputStream(bytes)) {
                while (prepareRecord(bytes)) {
                    if (!(input.readObject() instanceof Cashier cashier)) {
                        throw new StreamCorruptedException("Expected a cashier record in " + file);
                    }
                    cashiers.add(cashier);
                }
            }
        } catch (NoSuchFileException e) {
            return cashiers;
        } catch (ClassNotFoundException e) {
            throw new IOException("Could not load cashier records from " + file, e);
        }
        return cashiers;
    }

    private static boolean prepareRecord(PushbackInputStream bytes) throws IOException {
        // Check between objects so a truncated record is reported as an error.
        int tag = bytes.read();
        if (tag == -1) {
            return false;
        }
        if (tag == TC_OBJECT) {
            int descriptorTag = bytes.read();
            if (descriptorTag == -1) {
                throw new EOFException("Incomplete cashier record.");
            }
            bytes.unread(descriptorTag);
            bytes.unread(tag);
            if (descriptorTag == TC_CLASSDESC) {
                // Legacy appends started a fresh handle table without writing a reset marker.
                bytes.unread(TC_RESET);
            }
        } else {
            bytes.unread(tag);
        }
        return true;
    }

    public void add(Cashier cashier) throws IOException {
        changeRecords(cashiers -> cashiers.add(cashier));
    }

    public void save(String previousId, Cashier cashier) throws IOException {
        changeRecords(cashiers -> {
            boolean replaced = false;
            for (ListIterator<Cashier> records = cashiers.listIterator(); records.hasNext();) {
                Cashier stored = records.next();
                if (!Objects.equals(previousId, stored.getCashierId())
                        || !Objects.equals(cashier.getEmployeeId(), stored.getEmployeeId())) {
                    continue;
                }
                if (replaced) {
                    // Older launches could append another copy of the same cashier.
                    records.remove();
                } else {
                    records.set(cashier);
                    replaced = true;
                }
            }
            if (!replaced) {
                cashiers.add(cashier);
            }
        });
    }

    private synchronized void changeRecords(Consumer<List<Cashier>> change) throws IOException {
        Files.createDirectories(file.getParent());
        // Lock a separate file so replacing the data file keeps the lock effective.
        try (FileChannel channel = FileChannel.open(lockFile, CREATE, WRITE);
             FileLock lock = channel.lock()) {
            List<Cashier> cashiers = findAll();
            change.accept(cashiers);
            writeRecords(cashiers);
        }
    }

    private void writeRecords(List<Cashier> cashiers) throws IOException {
        Path replacement = Files.createTempFile(file.getParent(), "cashiers-", ".tmp");
        try {
            try (var output = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(replacement)))) {
                for (Cashier cashier : cashiers) {
                    // Preserve each record's object graph independently.
                    output.reset();
                    output.writeObject(cashier);
                }
            }
            Files.move(replacement, file, ATOMIC_MOVE, REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(replacement);
        }
    }
}
