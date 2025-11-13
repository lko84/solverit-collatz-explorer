package com.lko84.solverit.collatz.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.util.concurrent.ConcurrentHashMap;

public class CollatzCache {
    private static final Logger log = LogManager.getLogger(CollatzCache.class);
    private static final String CACHE_FILE = "collatz_cache.dat";

    private final ConcurrentHashMap<String, CachedResult> cache;

    public CollatzCache() {
        this.cache = new ConcurrentHashMap<>();
        loadCache();
    }

    public void clear() {
        cache.clear();
        log.info("Cache cleared");
        saveCache();
    }

    public CachedResult get(BigUInt number) {
        return cache.get(number.toString());
    }

    public void put(BigUInt number, long oddSteps, long evenSteps) {
        cache.put(number.toString(), new CachedResult(oddSteps, evenSteps));
    }

    public int size() {
        return cache.size();
    }

    public void saveCache() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(CACHE_FILE)))) {
            oos.writeObject(cache);
            log.info("Cache saved with {} entries", cache.size());
        } catch (IOException e) {
            log.error("Failed to save cache", e);
        }
    }

    @SuppressWarnings("unchecked")
    private void loadCache() {
        File file = new File(CACHE_FILE);
        if (!file.exists()) {
            log.info("No cache file found, starting fresh");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            ConcurrentHashMap<String, CachedResult> loaded =
                    (ConcurrentHashMap<String, CachedResult>) ois.readObject();
            cache.putAll(loaded);
            log.info("Cache loaded with {} entries", cache.size());
        } catch (IOException | ClassNotFoundException e) {
            log.error("Failed to load cache", e);
        }
    }

    public record CachedResult(@Serial long oddSteps, long evenSteps) implements Serializable {
    }
}