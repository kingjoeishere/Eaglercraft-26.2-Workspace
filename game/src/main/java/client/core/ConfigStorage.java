package client.core;

/**
 * Storage port for the Eaglercraft virtual filesystem/browser persistence layer.
 * Implementations must use the platform's supported browser storage API, not java.io
 * desktop paths. The config codec can be kept independent of the backing store.
 */
public interface ConfigStorage {
    String readText(String key);
    void writeText(String key, String value);
    void delete(String key);
}
