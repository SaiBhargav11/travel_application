package com.devcula.resources;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.Calendar;

/**
 * File-based JSON storage manager.
 * Seed data files are bundled as classpath resources in resources/data/.
 * On first access they are copied to DATA_DIR (writable at runtime).
 * All writes go to DATA_DIR so the container can persist mutations.
 */
public class JsonStore {

    // Writable runtime data directory; override via env var DATA_DIR
    private static final String DATA_DIR;
    private static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .registerTypeHierarchyAdapter(Calendar.class, new JsonSerializer<Calendar>() {
                public JsonElement serialize(Calendar src, Type t, JsonSerializationContext ctx) {
                    return new JsonPrimitive(src.getTimeInMillis());
                }
            })
            .registerTypeHierarchyAdapter(Calendar.class, new JsonDeserializer<Calendar>() {
                public Calendar deserialize(JsonElement json, Type t, JsonDeserializationContext ctx) {
                    Calendar c = Calendar.getInstance();
                    c.setTimeInMillis(json.getAsLong());
                    return c;
                }
            })
            .create();

    // Seed file names
    public static final String FLIGHTS    = "flights.json";
    public static final String TRAINS     = "trains.json";
    public static final String BUSES      = "buses.json";
    public static final String CABS       = "cabs.json";
    public static final String HOTELS     = "hotels.json";
    public static final String CITIES     = "cities.json";
    public static final String PLACES     = "places.json";
    public static final String PAYMENTS   = "payments.json";
    public static final String USERS      = "users.json";
    public static final String BOOKINGS   = "bookings.json";
    public static final String PASSENGERS = "passengers.json";

    static {
        String dir = System.getenv("DATA_DIR");
        DATA_DIR = (dir != null && !dir.isEmpty()) ? dir : "/tmp/letsgo-data";
        initDataDir();
    }

    /** On startup: create DATA_DIR and copy any missing seed files from classpath. */
    private static void initDataDir() {
        File dir = new File(DATA_DIR);
        dir.mkdirs();
        String[] seeds = {FLIGHTS, TRAINS, BUSES, CABS, HOTELS, CITIES, PLACES, PAYMENTS, USERS, BOOKINGS, PASSENGERS};
        for (String name : seeds) {
            File dest = new File(dir, name);
            if (!dest.exists()) {
                try (InputStream in = JsonStore.class.getResourceAsStream("data/" + name)) {
                    if (in != null) {
                        copyStream(in, dest);
                    } else {
                        // Create empty array file for writable stores
                        try (Writer w = new OutputStreamWriter(new FileOutputStream(dest), StandardCharsets.UTF_8)) {
                            w.write("[]");
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /** Read a JSON array file and return as a typed List. Strips UTF-8 BOM if present. Synchronized to prevent race with writeAll. */
    public static synchronized <T> List<T> readAll(String filename, Type listType) {
        File f = new File(DATA_DIR, filename);
        if (!f.exists()) return new ArrayList<>();
        try {
            byte[] bytes = readFileBytes(f);
            int start = 0;
            // Strip UTF-8 BOM (EF BB BF) if present
            if (bytes.length >= 3 && bytes[0] == (byte)0xEF && bytes[1] == (byte)0xBB && bytes[2] == (byte)0xBF) {
                start = 3;
            }
            String json = new String(bytes, start, bytes.length - start, StandardCharsets.UTF_8);
            List<T> result = GSON.fromJson(json, listType);
            return result != null ? result : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private static byte[] readFileBytes(File f) throws IOException {
        try (FileInputStream fis = new FileInputStream(f)) {
            byte[] buf = new byte[(int) f.length()];
            int read = 0;
            while (read < buf.length) {
                int n = fis.read(buf, read, buf.length - read);
                if (n < 0) break;
                read += n;
            }
            return buf;
        }
    }

    /** Write a list as a JSON array file (overwrites). Thread-safe via synchronized. */
    public static synchronized <T> void writeAll(String filename, List<T> list) throws IOException {
        File f = new File(DATA_DIR, filename);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8)) {
            GSON.toJson(list, w);
        }
    }

    /** Helper to get the Gson instance (for inline type tokens in DAOs). */
    public static Gson gson() { return GSON; }

    // -----------------------------------------------------------------------
    private static void copyStream(InputStream in, File dest) throws IOException {
        try (OutputStream out = new FileOutputStream(dest)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        }
    }
}
