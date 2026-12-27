package baritone.cache;

import baritone.api.cache.IWaypoint;
import baritone.api.cache.IWaypointCollection;
import baritone.api.cache.Waypoint;
import baritone.api.cache.WaypointTag;
import baritone.api.utils.BetterBlockPos;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class WaypointCollection implements IWaypointCollection {
   private static final long MAGIC = 121977993584L;
   private final Path directory;
   private final Map<WaypointTag, Set<IWaypoint>> byTag;

   @Override
   public IWaypoint getMostRecentByTag(WaypointTag waypointTag) {
      return this.byTag.get(waypointTag).stream().min(Comparator.comparingLong(obj -> -obj.getCreationTimestamp())).orElse(null);
   }

   private void loadAll() {
      for (WaypointTag waypointTag : WaypointTag.values()) {
         this.load(waypointTag);
      }
   }

   public WaypointCollection(Path path) {
      this.directory = path;
      if (!Files.exists(path)) {
         try {
            Files.createDirectories(path);
         } catch (IOException e) {
         }
      }

      System.out.println("Would save waypoints to " + path);
      this.byTag = new HashMap();
      this.loadAll();
   }

   @Override
   public void addWaypoint(IWaypoint waypoint) {
      if (this.byTag.get(waypoint.getTag()).add(waypoint)) {
         this.save(waypoint.getTag());
      }
   }

   private synchronized void load(WaypointTag waypointTag) {
      this.byTag.put(waypointTag, new HashSet());
      Path path = this.directory.resolve(waypointTag.name().toLowerCase() + ".mp4");
      if (Files.exists(path)) {
         try {
            FileInputStream fileInputStream = new FileInputStream(path.toFile());

            try {
               BufferedInputStream bufferedInputStream = new BufferedInputStream(fileInputStream);

               try {
                  DataInputStream in = new DataInputStream(bufferedInputStream);

                  try {
                     long l = in.readLong();
                     if (l != 121977993584L) {
                        throw new IOException("Bad magic value " + l);
                     }

                     long l2 = in.readLong();

                     while (l2-- > 0L) {
                        String str = in.readUTF();
                        long l3 = in.readLong();
                        int n = in.readInt();
                        int n2 = in.readInt();
                        int n3 = in.readInt();
                        this.byTag.get(waypointTag).add(new Waypoint(str, waypointTag, new BetterBlockPos(n, n2, n3), l3));
                     }
                  } catch (Throwable e) {
                     try {
                        in.close();
                     } catch (Throwable e2) {
                        e2.addSuppressed(e2);
                     }

                     throw e;
                  }

                  in.close();
               } catch (Throwable e) {
                  try {
                     bufferedInputStream.close();
                  } catch (Throwable e3) {
                     e3.addSuppressed(e3);
                  }

                  throw e;
               }

               bufferedInputStream.close();
            } catch (Throwable e) {
               try {
                  fileInputStream.close();
               } catch (Throwable e4) {
                  e4.addSuppressed(e4);
               }

               throw e;
            }

            fileInputStream.close();
         } catch (IOException e) {
         }
      }
   }

   @Override
   public Set<IWaypoint> getByTag(WaypointTag waypointTag) {
      return Collections.unmodifiableSet(this.byTag.get(waypointTag));
   }

   @Override
   public Set<IWaypoint> getAllWaypoints() {
      return this.byTag.values().stream().flatMap(obj -> obj.stream()).collect(Collectors.toSet());
   }

   private synchronized void save(WaypointTag waypointTag) {
      Path path = this.directory.resolve(waypointTag.name().toLowerCase() + ".mp4");

      try {
         FileOutputStream fileOutputStream = new FileOutputStream(path.toFile());

         try {
            BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(fileOutputStream);

            try {
               DataOutputStream out = new DataOutputStream(bufferedOutputStream);

               try {
                  out.writeLong(121977993584L);
                  out.writeLong(this.byTag.get(waypointTag).size());

                  for (IWaypoint waypoint : (Iterable<IWaypoint>)this.byTag.get(waypointTag)) {
                     out.writeUTF(waypoint.getName());
                     out.writeLong(waypoint.getCreationTimestamp());
                     out.writeInt(waypoint.getLocation().m_32364273());
                     out.writeInt(waypoint.getLocation().m_62825721());
                     out.writeInt(waypoint.getLocation().m_23514936());
                  }
               } catch (Throwable e) {
                  try {
                     out.close();
                  } catch (Throwable e2) {
                     e2.addSuppressed(e2);
                  }

                  throw e;
               }

               out.close();
            } catch (Throwable e) {
               try {
                  bufferedOutputStream.close();
               } catch (Throwable e3) {
                  e3.addSuppressed(e3);
               }

               throw e;
            }

            bufferedOutputStream.close();
         } catch (Throwable e) {
            try {
               fileOutputStream.close();
            } catch (Throwable e4) {
               e4.addSuppressed(e4);
            }

            throw e;
         }

         fileOutputStream.close();
      } catch (IOException e) {
         e.printStackTrace();
      }
   }

   @Override
   public void removeWaypoint(IWaypoint waypoint) {
      if (this.byTag.get(waypoint.getTag()).remove(waypoint)) {
         this.save(waypoint.getTag());
      }
   }
}
