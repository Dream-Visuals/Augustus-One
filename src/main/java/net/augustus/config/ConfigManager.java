package net.augustus.config;

import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConfigManager {
   public static final ArrayList CONFIG_FILES = new ArrayList();
   private final Object ioLock = new Object();
   private volatile boolean shuttingDown = false;
   private final ExecutorService saveExecutor = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "OpenAugustus-ConfigSaver");
      t.setDaemon(true);
      return t;
   });
   public final ModuleSettingsConfigSection moduleSettingsConfig = new ModuleSettingsConfigSection();
   public final AccountConfigStorage accountConfig;
   public final ProxyConfigStorage proxyConfig;
   public final ClientSettingsConfigFile clientSettingsConfig;
   public final ModuleConfigStorage moduleConfigStorage = new ModuleConfigStorage();

   public ConfigManager() {
      this.proxyConfig = new ProxyConfigStorage();
      this.accountConfig = new AccountConfigStorage();
      this.clientSettingsConfig = new ClientSettingsConfigFile();
   }

   public void loadAll() {
      ((java.util.List<JsonConfigFile>)(java.util.List)CONFIG_FILES).forEach(jsonConfigFile -> {
         if (jsonConfigFile.isAutoManaged()) {
            jsonConfigFile.load();
         }
      });
   }

   public void saveAll() {
      synchronized (this.ioLock) {
         CONFIG_FILES.forEach(jsonConfigFile -> saveConfigFile((JsonConfigFile)jsonConfigFile));
      }
   }

   public void saveAllForShutdown() {
      this.shuttingDown = true;
      this.saveAll();
   }

   public void saveAllAsync() {
      if (!this.shuttingDown) {
         Map<JsonConfigFile, JsonElement> snapshots = new LinkedHashMap<>();

         for (JsonConfigFile jsonConfigFile : (Iterable<JsonConfigFile>)(Iterable)CONFIG_FILES) {
            if (jsonConfigFile.isAutoManaged()) {
               jsonConfigFile.captureSnapshot();
               JsonElement snapshot = jsonConfigFile.getCachedJson();
               if (snapshot != null) {
                  snapshots.put(jsonConfigFile, snapshot);
               }
            }
         }

         if (!snapshots.isEmpty()) {
            this.saveExecutor.execute(() -> {
               synchronized (this.ioLock) {
                  if (!this.shuttingDown) {
                     for (Entry<JsonConfigFile, JsonElement> entry : snapshots.entrySet()) {
                        try {
                           entry.getKey().writeSnapshot(entry.getValue());
                        } catch (Throwable t) {
                           t.printStackTrace();
                        }
                     }
                  }
               }
            });
         }
      }
   }

   private static void saveConfigFile(JsonConfigFile jsonConfigFile) {
      if (jsonConfigFile.isAutoManaged()) {
         jsonConfigFile.save(true);
      }
   }

   public void snapshotAll() {
      CONFIG_FILES.forEach(jsonConfigFile -> snapshotConfigFile((JsonConfigFile)jsonConfigFile));
   }

   private static void snapshotConfigFile(JsonConfigFile jsonConfigFile) {
      if (jsonConfigFile.isAutoManaged()) {
         jsonConfigFile.captureSnapshot();
      }
   }
}
