package client.core;

import java.nio.charset.StandardCharsets;
import net.lax1dude.eaglercraft.v1_8.Filesystem;
import net.lax1dude.eaglercraft.v1_8.internal.IEaglerFilesystem;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime;
import net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer;

/** ConfigStorage backed by Eaglercraft's IndexedDB-persisted virtual filesystem. */
public final class EaglerConfigStorage implements ConfigStorage {
    private static final String DATABASE = "nexus_client";
    private static final String CONFIG_PATH = "config/client.json";
    private final IEaglerFilesystem filesystem;

    public EaglerConfigStorage() {
        filesystem = Filesystem.getHandleFor(DATABASE);
    }

    @Override
    public String readText(String key) {
        String path = safePath(key);
        if (!filesystem.eaglerExists(path)) return null;
        ByteBuffer buffer = filesystem.eaglerRead(path);
        if (buffer == null) return null;
        byte[] nativeBytes = PlatformRuntime.castNativeByteBuffer(buffer);
        if (nativeBytes != null) return new String(nativeBytes, StandardCharsets.UTF_8);
        try {
            byte[] bytes = new byte[buffer.remaining()];
            buffer.get(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        } finally {
            PlatformRuntime.freeByteBuffer(buffer);
        }
    }

    @Override
    public void writeText(String key, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = PlatformRuntime.allocateByteBuffer(bytes.length);
        try {
            buffer.put(bytes);
            buffer.flip();
            filesystem.eaglerWrite(safePath(key), buffer);
        } finally {
            PlatformRuntime.freeByteBuffer(buffer);
        }
    }

    @Override
    public void delete(String key) {
        filesystem.eaglerDelete(safePath(key));
    }

    private static String safePath(String key) {
        if (key == null || key.isEmpty() || key.contains("..") || key.startsWith("/")) {
            throw new IllegalArgumentException("Invalid config path");
        }
        return key;
    }

    public static String defaultConfigPath() { return CONFIG_PATH; }
}
