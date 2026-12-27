package wdl;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.menu.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.FilledMapItem;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.MapDataS2CPacket;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.map.SavedMapData;
import wdl.api.IBlockEventListener;
import wdl.api.IChatMessageListener;
import wdl.api.IGuiHooksListener;
import wdl.api.ModInfo;
import wdl.api.WDLApi;
import wdl.gui.GuiWDL;
import wdl.gui.GuiWDLAbout;
import wdl.gui.GuiWDLChunkOverrides;
import wdl.gui.GuiWDLPermissions;

public class WDLHooks {
   private static final Profiler profiler;
   private static final int WDL_BUTTON_START_DOWNLOAD = 1464093811;
   private static final int WDL_BUTTON_OPTIONS = 1464093807;

   public static void onWorldRemoveEntityFromWorld(ClientWorld world, int n) {
      try {
         if (!WDL.downloading) {
            return;
         }

         profiler.push("wdl.onRemoveEntityFromWorld");
         Entity entityByID = world.getEntity(n);
         profiler.push("Core");
         WDLEvents.onRemoveEntityFromWorld(entityByID);
         profiler.pop();
         profiler.pop();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onWorldRemoveEntityFromWorld event");
      }
   }

   public static void injectWDLButtons(GameMenuScreen guiIngameMenu, List list) {
      int n = 0;

      for (Object obj : list) {
         ButtonWidget button = (ButtonWidget)obj;
         if (button.id == 5) {
            n = button.y + 24;
            break;
         }
      }

      for (Object obj2 : list) {
         ButtonWidget button2 = (ButtonWidget)obj2;
         if (button2.y >= n) {
            button2.y += 24;
         }
      }

      ButtonWidget button3 = new ButtonWidget(1464093811, guiIngameMenu.width / 2 - 100, n, 168, 20, null);
      ButtonWidget button4 = new ButtonWidget(1464093807, guiIngameMenu.width / 2 + 72, n, 28, 20, I18n.translate("wdl.gui.ingameMenu.settings", new Object[0]));
      if (WDL.mc.isIntegratedServerRunning()) {
         button3.message = I18n.translate("wdl.gui.ingameMenu.downloadStatus.singlePlayer", new Object[0]);
         button3.active = false;
      } else if (!WDLPluginChannels.canDownloadAtAll()) {
         if (WDLPluginChannels.canRequestPermissions()) {
            button3.message = I18n.translate("wdl.gui.ingameMenu.downloadStatus.request", new Object[0]);
         } else {
            button3.message = I18n.translate("wdl.gui.ingameMenu.downloadStatus.disabled", new Object[0]);
            button3.active = false;
         }
      } else if (WDL.saving) {
         button3.message = I18n.translate("wdl.gui.ingameMenu.downloadStatus.saving", new Object[0]);
         button3.active = false;
         button4.active = false;
      } else if (WDL.downloading) {
         button3.message = I18n.translate("wdl.gui.ingameMenu.downloadStatus.stop", new Object[0]);
      } else {
         button3.message = I18n.translate("wdl.gui.ingameMenu.downloadStatus.start", new Object[0]);
      }

      list.add(button3);
      list.add(button4);
   }

   public static void onWorldClientTick(ClientWorld world) {
      try {
         profiler.push("wdl");
         if (world != WDL.worldClient) {
            profiler.push("onWorldLoad");
            if (WDL.worldLoadingDeferred) {
               return;
            }

            WDLEvents.onWorldLoad(world);
            profiler.pop();
         } else {
            profiler.push("inventoryCheck");
            if (WDL.downloading && WDL.thePlayer != null && WDL.thePlayer.menu != WDL.windowContainer) {
               if (WDL.thePlayer.menu != WDL.thePlayer.playerMenu) {
                  profiler.push("onItemGuiOpened");
                  profiler.push("Core");
                  WDLEvents.onItemGuiOpened();
                  profiler.pop();
                  profiler.pop();
               } else {
                  profiler.push("onItemGuiClosed");
                  profiler.push("Core");
                  boolean flag = WDLEvents.onItemGuiClosed();
                  profiler.pop();
                  InventoryMenu openContainer = WDL.thePlayer.menu;
                  if (WDL.lastEntity != null) {
                     Entity lastEntity = WDL.lastEntity;

                     for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(IGuiHooksListener.class)) {
                        if (flag) {
                           break;
                        }

                        profiler.push(modInfo.id);
                        flag = ((IGuiHooksListener)modInfo.mod).onEntityGuiClosed(world, lastEntity, openContainer);
                        profiler.pop();
                     }

                     if (!flag) {
                        WDLMessages.chatMessageTranslated(
                           WDLMessageTypes.ON_GUI_CLOSED_WARNING, "wdl.messages.onGuiClosedWarning.unhandledEntity", new Object[]{lastEntity}
                        );
                     }
                  } else {
                     BlockPos lastClickedBlock = WDL.lastClickedBlock;

                     for (ModInfo modInfo2 : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(IGuiHooksListener.class)) {
                        if (flag) {
                           break;
                        }

                        profiler.push(modInfo2.id);
                        flag = ((IGuiHooksListener)modInfo2.mod).onBlockGuiClosed(world, lastClickedBlock, openContainer);
                        profiler.pop();
                     }

                     if (!flag) {
                        WDLMessages.chatMessageTranslated(
                           WDLMessageTypes.ON_GUI_CLOSED_WARNING,
                           "wdl.messages.onGuiClosedWarning.unhandledTileEntity",
                           new Object[]{lastClickedBlock, world.getBlockEntity(lastClickedBlock)}
                        );
                     }
                  }

                  profiler.pop();
               }

               WDL.windowContainer = WDL.thePlayer.menu;
            }

            profiler.pop();
         }

         profiler.push("capes");
         profiler.pop();
         profiler.pop();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onWorldClientTick event");
      }
   }

   public static void handleWDLButtonClick(GameMenuScreen guiIngameMenu, ButtonWidget button) {
      if (button.active) {
         if (button.id == 1464093811) {
            if (WDL.mc.isIntegratedServerRunning()) {
               return;
            }

            if (WDL.downloading) {
               WDL.stopDownload();
            } else {
               if (!WDLPluginChannels.canDownloadAtAll()) {
                  if (WDLPluginChannels.canRequestPermissions()) {
                     WDL.mc.openScreen(new GuiWDLPermissions(guiIngameMenu));
                  } else {
                     button.active = false;
                  }

                  return;
               }

               if (WDLPluginChannels.hasChunkOverrides() && !WDLPluginChannels.canDownloadInGeneral()) {
                  WDL.mc.openScreen(new GuiWDLChunkOverrides(guiIngameMenu));
               } else {
                  WDL.startDownload();
               }
            }
         } else if (button.id == 1464093807) {
            if (WDL.mc.isIntegratedServerRunning()) {
               WDL.mc.openScreen(new GuiWDLAbout(guiIngameMenu));
            } else {
               WDL.mc.openScreen(new GuiWDL(guiIngameMenu));
            }
         } else if (button.id == 1) {
            WDL.stopDownload();
         }
      }
   }

   public static void onNHPCHandleChat(ClientPlayNetworkHandler netHandlerPlayClient, ChatMessageS2CPacket packet) {
      try {
         if (!Minecraft.getInstance().isOnSameThread()) {
            return;
         }

         if (!WDL.downloading) {
            return;
         }

         profiler.push("wdl.onChatMessage");
         String unformattedText = packet.getMessage().getString();
         profiler.push("Core");
         WDLEvents.onChatMessage(unformattedText);
         profiler.pop();

         for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(IChatMessageListener.class)) {
            profiler.push(modInfo.id);
            ((IChatMessageListener)modInfo.mod).onChat(WDL.worldClient, unformattedText);
            profiler.pop();
         }

         profiler.pop();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onNHPCHandleChat event");
      }
   }

   public static void onNHPCHandleMaps(ClientPlayNetworkHandler netHandlerPlayClient, MapDataS2CPacket packet) {
      try {
         if (!Minecraft.getInstance().isOnSameThread()) {
            return;
         }

         if (!WDL.downloading) {
            return;
         }

         profiler.push("wdl.onMapDataLoaded");
         int mapId = packet.getId();
         SavedMapData mapData = FilledMapItem.getMapData(packet.getId(), WDL.worldClient);
         profiler.push("Core");
         WDLEvents.onMapDataLoaded(mapId, mapData);
         profiler.pop();
         profiler.pop();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onNHPCHandleMaps event");
      }
   }

   public static void onCrashReportPopulateEnvironment(long l, CrashReport crashReport) {
      crashReport.addCategory("World Downloader Mod").add("Info", new WDLCrashInfoCallable());
   }

   public static void onWorldDoPreChunk(ClientWorld world, int n, int n2, boolean flag) {
      try {
         if (!WDL.downloading) {
            return;
         }

         profiler.push("wdl");
         if (!flag) {
            profiler.push("onChunkNoLongerNeeded");
            WorldChunk chunkFromChunkCoords = world.getChunkAt(n, n2);
            profiler.push("Core");
            WDLEvents.onChunkNoLongerNeeded(chunkFromChunkCoords);
            profiler.pop();
            profiler.pop();
         }

         profiler.pop();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onWorldDoPreChunk event");
      }
   }

   public static void onNHPCHandleBlockAction(ClientPlayNetworkHandler netHandlerPlayClient, BlockEventS2CPacket packet) {
      try {
         if (!Minecraft.getInstance().isOnSameThread()) {
            return;
         }

         if (!WDL.downloading) {
            return;
         }

         profiler.push("wdl.onBlockEvent");
         BlockPos blockPosition = packet.getPos();
         Block blockType = packet.getBlock();
         int data1 = packet.getType();
         int data2 = packet.getData();
         profiler.push("Core");
         WDLEvents.onBlockEvent(blockPosition, blockType, data1, data2);
         profiler.pop();

         for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(IBlockEventListener.class)) {
            profiler.push(modInfo.id);
            ((IBlockEventListener)modInfo.mod).onBlockEvent(WDL.worldClient, blockPosition, blockType, data1, data2);
            profiler.pop();
         }

         profiler.pop();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onNHPCHandleBlockAction event");
      }
   }

   static {
      profiler = Minecraft.getInstance().profiler;
   }
}
