package com.aqu.coding.auth.storage;

import com.aqu.coding.auth.config.AuthConfig;
import com.aqu.coding.auth.model.UserAccount;
import com.aqu.coding.auth.model.Role;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Instant;
import java.time.DateTimeException;
import java.util.*;

/** JDK-only, atomic, versioned local data store. Does not require SQL/JDBC dependencies. */
public final class FileAccountRepository implements AccountRepository {
    private static final int MAGIC = 0x41515543;
    private static final int VERSION = 2;
    private static final int MAX_ACCOUNTS = 100_000;
    private final Path path;
    private final Map<String, UserAccount> records = new LinkedHashMap<>();

    public FileAccountRepository(Path path) {
        this.path = Objects.requireNonNull(path).toAbsolutePath();
        read();
    }

    @Override public synchronized Optional<UserAccount> find(String id) {
        return Optional.ofNullable(records.get(id));
    }

    @Override public synchronized void create(UserAccount account) {
        if (records.containsKey(account.universityId())) throw new StorageException("An account with this University ID already exists.");
        if (records.size() >= MAX_ACCOUNTS) throw new StorageException("The account store is full.");
        records.put(account.universityId(), account);
        try { save(); } catch (RuntimeException ex) { records.remove(account.universityId()); throw ex; }
    }

    @Override public synchronized void update(UserAccount account) {
        UserAccount old = records.get(account.universityId());
        if (old == null) throw new StorageException("Account not found.");
        if (old.role() != account.role()) throw new StorageException("Roles cannot be changed by updating account data.");
        records.put(account.universityId(), account);
        try { save(); } catch (RuntimeException ex) { records.put(account.universityId(), old); throw ex; }
    }

    @Override public synchronized void changeRole(UserAccount account) {
        UserAccount old=records.get(account.universityId());
        if(old==null)throw new StorageException("Account not found.");
        if(!old.universityId().equals(account.universityId())
                || !old.fullName().equals(account.fullName())
                || !old.createdAt().equals(account.createdAt())
                || !Arrays.equals(old.salt(),account.salt())
                || !Arrays.equals(old.passwordHash(),account.passwordHash())
                || !Arrays.equals(old.profileImage(),account.profileImage()))
            throw new StorageException("Only the account role may be changed by this operation.");
        records.put(account.universityId(),account);
        try{save();}catch(RuntimeException ex){records.put(account.universityId(),old);throw ex;}
    }
    @Override public synchronized List<UserAccount> all() { return List.copyOf(records.values()); }

    private void read() {
        if (!Files.exists(path)) return;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))) {
            if (in.readInt() != MAGIC || in.readInt() != VERSION) throw new StorageException("Account database format is not supported.");
            int count = in.readInt();
            if (count < 0 || count > MAX_ACCOUNTS) throw new IOException("Invalid account count");
            for (int i = 0; i < count; i++) {
                String id = in.readUTF();
                String fullName = in.readUTF();
                Role role;
                try { role = Role.valueOf(in.readUTF()); }
                catch (IllegalArgumentException ex) { throw new IOException("Invalid saved role", ex); }
                byte[] salt = readBytes(in, 64);
                byte[] hash = readBytes(in, 128);
                byte[] profile = readNullableBytes(in, AuthConfig.MAX_PROFILE_BYTES);
                long timestamp = in.readLong();
                if (salt.length != 16 || hash.length != AuthConfig.HASH_BYTES) throw new IOException("Invalid password hash metadata");
                UserAccount account = new UserAccount(id, fullName, role, salt, hash, profile, Instant.ofEpochMilli(timestamp));
                if (records.putIfAbsent(id, account) != null) throw new IOException("Duplicate account ID in file");
            }
            if (in.read() != -1) throw new IOException("Unexpected trailing data");
        } catch (IOException | DateTimeException | IllegalArgumentException ex) {
            records.clear();
            throw new StorageException("Account database could not be opened safely. No data was overwritten. " + ex.getMessage(), ex);
        }
    }

    private void save() {
        Path directory = path.getParent();
        Path temp = null;
        try {
            Files.createDirectories(directory);
            restrict(directory, true);
            temp = Files.createTempFile(directory, "accounts-", ".tmp");
            restrict(temp, false);
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeInt(MAGIC);
                out.writeInt(VERSION);
                out.writeInt(records.size());
                for (UserAccount a : records.values()) {
                    out.writeUTF(a.universityId());
                    out.writeUTF(a.fullName());
                    out.writeUTF(a.role().name());
                    writeBytes(out, a.salt());
                    writeBytes(out, a.passwordHash());
                    writeNullableBytes(out, a.profileImage());
                    out.writeLong(a.createdAt().toEpochMilli());
                }
            }
            try { Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException ex) { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING); }
            restrict(path, false);
        } catch (IOException ex) {
            throw new StorageException("Unable to save accounts. Check disk permissions or free space.", ex);
        } finally {
            if (temp != null) try { Files.deleteIfExists(temp); } catch (IOException ignored) { }
        }
    }

    private static byte[] readBytes(DataInputStream in, int max) throws IOException {
        int count = in.readInt();
        if (count < 0 || count > max) throw new IOException("Invalid data length");
        byte[] bytes = new byte[count];
        in.readFully(bytes);
        return bytes;
    }

    private static byte[] readNullableBytes(DataInputStream in, int max) throws IOException {
        int count = in.readInt();
        if (count == -1) return null;
        if (count < 0 || count > max) throw new IOException("Invalid image length");
        byte[] bytes = new byte[count];
        in.readFully(bytes);
        return bytes;
    }

    private static void writeBytes(DataOutputStream out, byte[] bytes) throws IOException {
        out.writeInt(bytes.length);
        out.write(bytes);
    }
    private static void writeNullableBytes(DataOutputStream out, byte[] bytes) throws IOException {
        out.writeInt(bytes == null ? -1 : bytes.length);
        if (bytes != null) out.write(bytes);
    }

    private static void restrict(Path p, boolean directory) {
        try {
            Files.setPosixFilePermissions(p, directory ?
                    EnumSet.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE) :
                    EnumSet.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE));
        } catch (UnsupportedOperationException | IOException ignored) {
            // Windows: rely on the user's profile directory ACL.
        }
    }
}
