package wdl;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_17555991;
import net.minecraft.unmapped.C_27154081;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_49472060;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_75615713;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_95807626;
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
   private static final C_27154081 profiler = Minecraft.m_20213497().f_40149437;
   private static final int WDL_BUTTON_START_DOWNLOAD = 1464093811;
   private static final int WDL_BUTTON_OPTIONS = 1464093807;

   public static void onWorldRemoveEntityFromWorld(C_34399650 world, int n) {
      try {
         if (!WDL.downloading) {
            return;
         }

         profiler.m_31706472("wdl.onRemoveEntityFromWorld");
         C_42232651 entityByID = world.m_99124674(n);
         profiler.m_31706472("Core");
         WDLEvents.onRemoveEntityFromWorld(entityByID);
         profiler.m_05582507();
         profiler.m_05582507();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onWorldRemoveEntityFromWorld event");
      }
   }

   public static void injectWDLButtons(C_55401126 guiIngameMenu, List list) {
      int n = 0;

      for (Object obj : list) {
         C_85125467 button = (C_85125467)obj;
         if (button.f_92999450 == 5) {
            n = button.f_24716782 + 24;
            break;
         }
      }

      for (Object obj2 : list) {
         C_85125467 button2 = (C_85125467)obj2;
         if (button2.f_24716782 >= n) {
            button2.f_24716782 += 24;
         }
      }

      C_85125467 button3 = new C_85125467(1464093811, guiIngameMenu.f_05230747 / 2 - 100, n, 168, 20, null);
      C_85125467 button4 = new C_85125467(
         1464093807, guiIngameMenu.f_05230747 / 2 + 72, n, 28, 20, C_38554624.m_54126296("wdl.gui.ingameMenu.settings", new Object[0])
      );
      if (WDL.mc.m_16222516()) {
         button3.f_35112386 = C_38554624.m_54126296("wdl.gui.ingameMenu.downloadStatus.singlePlayer", new Object[0]);
         button3.f_89460239 = false;
      } else if (!WDLPluginChannels.canDownloadAtAll()) {
         if (WDLPluginChannels.canRequestPermissions()) {
            button3.f_35112386 = C_38554624.m_54126296("wdl.gui.ingameMenu.downloadStatus.request", new Object[0]);
         } else {
            button3.f_35112386 = C_38554624.m_54126296("wdl.gui.ingameMenu.downloadStatus.disabled", new Object[0]);
            button3.f_89460239 = false;
         }
      } else if (WDL.saving) {
         button3.f_35112386 = C_38554624.m_54126296("wdl.gui.ingameMenu.downloadStatus.saving", new Object[0]);
         button3.f_89460239 = false;
         button4.f_89460239 = false;
      } else if (WDL.downloading) {
         button3.f_35112386 = C_38554624.m_54126296("wdl.gui.ingameMenu.downloadStatus.stop", new Object[0]);
      } else {
         button3.f_35112386 = C_38554624.m_54126296("wdl.gui.ingameMenu.downloadStatus.start", new Object[0]);
      }

      list.add(button3);
      list.add(button4);
   }

   public static void onWorldClientTick(C_34399650 world) {
      try {
         profiler.m_31706472("wdl");
         if (world != WDL.worldClient) {
            profiler.m_31706472("onWorldLoad");
            if (WDL.worldLoadingDeferred) {
               return;
            }

            WDLEvents.onWorldLoad(world);
            profiler.m_05582507();
         } else {
            profiler.m_31706472("inventoryCheck");
            if (WDL.downloading && WDL.thePlayer != null && WDL.thePlayer.f_25936683 != WDL.windowContainer) {
               if (WDL.thePlayer.f_25936683 != WDL.thePlayer.f_67740326) {
                  profiler.m_31706472("onItemGuiOpened");
                  profiler.m_31706472("Core");
                  WDLEvents.onItemGuiOpened();
                  profiler.m_05582507();
                  profiler.m_05582507();
               } else {
                  profiler.m_31706472("onItemGuiClosed");
                  profiler.m_31706472("Core");
                  boolean flag = WDLEvents.onItemGuiClosed();
                  profiler.m_05582507();
                  C_46053237 openContainer = WDL.thePlayer.f_25936683;
                  if (WDL.lastEntity != null) {
                     C_42232651 lastEntity = WDL.lastEntity;

                     for (ModInfo modInfo : WDLApi.getImplementingExtensions(IGuiHooksListener.class)) {
                        if (flag) {
                           break;
                        }

                        profiler.m_31706472(modInfo.id);
                        flag = ((IGuiHooksListener)modInfo.mod).onEntityGuiClosed(world, lastEntity, openContainer);
                        profiler.m_05582507();
                     }

                     if (!flag) {
                        WDLMessages.chatMessageTranslated(
                           WDLMessageTypes.ON_GUI_CLOSED_WARNING, "wdl.messages.onGuiClosedWarning.unhandledEntity", new Object[]{lastEntity}
                        );
                     }
                  } else {
                     C_32594356 lastClickedBlock = WDL.lastClickedBlock;

                     for (ModInfo modInfo2 : WDLApi.getImplementingExtensions(IGuiHooksListener.class)) {
                        if (flag) {
                           break;
                        }

                        profiler.m_31706472(modInfo2.id);
                        flag = ((IGuiHooksListener)modInfo2.mod).onBlockGuiClosed(world, lastClickedBlock, openContainer);
                        profiler.m_05582507();
                     }

                     if (!flag) {
                        WDLMessages.chatMessageTranslated(
                           WDLMessageTypes.ON_GUI_CLOSED_WARNING,
                           "wdl.messages.onGuiClosedWarning.unhandledTileEntity",
                           new Object[]{lastClickedBlock, world.m_40611090(lastClickedBlock)}
                        );
                     }
                  }

                  profiler.m_05582507();
               }

               WDL.windowContainer = WDL.thePlayer.f_25936683;
            }

            profiler.m_05582507();
         }

         profiler.m_31706472("capes");
         profiler.m_05582507();
         profiler.m_05582507();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onWorldClientTick event");
      }
   }

   public static void handleWDLButtonClick(C_55401126 guiIngameMenu, C_85125467 button) {
      if (button.f_89460239) {
         if (button.f_92999450 == 1464093811) {
            if (WDL.mc.m_16222516()) {
               return;
            }

            if (WDL.downloading) {
               WDL.stopDownload();
            } else {
               if (!WDLPluginChannels.canDownloadAtAll()) {
                  if (WDLPluginChannels.canRequestPermissions()) {
                     WDL.mc.m_52715402(new GuiWDLPermissions(guiIngameMenu));
                  } else {
                     button.f_89460239 = false;
                  }

                  return;
               }

               if (WDLPluginChannels.hasChunkOverrides() && !WDLPluginChannels.canDownloadInGeneral()) {
                  WDL.mc.m_52715402(new GuiWDLChunkOverrides(guiIngameMenu));
               } else {
                  WDL.startDownload();
               }
            }
         } else if (button.f_92999450 == 1464093807) {
            if (WDL.mc.m_16222516()) {
               WDL.mc.m_52715402(new GuiWDLAbout(guiIngameMenu));
            } else {
               WDL.mc.m_52715402(new GuiWDL(guiIngameMenu));
            }
         } else if (button.f_92999450 == 1) {
            WDL.stopDownload();
         }
      }
   }

   public static void onNHPCHandleChat(C_88014908 netHandlerPlayClient, C_47185453 packet) {
      try {
         if (!Minecraft.m_20213497().m_33616981()) {
            return;
         }

         if (!WDL.downloading) {
            return;
         }

         profiler.m_31706472("wdl.onChatMessage");
         String unformattedText = packet.m_02570234().m_30058393();
         profiler.m_31706472("Core");
         WDLEvents.onChatMessage(unformattedText);
         profiler.m_05582507();

         for (ModInfo modInfo : WDLApi.getImplementingExtensions(IChatMessageListener.class)) {
            profiler.m_31706472(modInfo.id);
            ((IChatMessageListener)modInfo.mod).onChat(WDL.worldClient, unformattedText);
            profiler.m_05582507();
         }

         profiler.m_05582507();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onNHPCHandleChat event");
      }
   }

   public static void onNHPCHandleMaps(C_88014908 netHandlerPlayClient, C_17555991 packet) {
      try {
         if (!Minecraft.m_20213497().m_33616981()) {
            return;
         }

         if (!WDL.downloading) {
            return;
         }

         profiler.m_31706472("wdl.onMapDataLoaded");
         int mapId = packet.m_91989284();
         C_88220120 mapData = C_75615713.m_74778541(packet.m_91989284(), WDL.worldClient);
         profiler.m_31706472("Core");
         WDLEvents.onMapDataLoaded(mapId, mapData);
         profiler.m_05582507();
         profiler.m_05582507();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onNHPCHandleMaps event");
      }
   }

   public static void onCrashReportPopulateEnvironment(long l, C_95807626 crashReport) {
      crashReport.m_56707617("World Downloader Mod").m_16534273("Info", new WDLCrashInfoCallable());
   }

   public static void onWorldDoPreChunk(C_34399650 world, int n, int n2, boolean flag) {
      try {
         if (!WDL.downloading) {
            return;
         }

         profiler.m_31706472("wdl");
         if (!flag) {
            profiler.m_31706472("onChunkNoLongerNeeded");
            C_14917579 chunkFromChunkCoords = world.m_27928573(n, n2);
            profiler.m_31706472("Core");
            WDLEvents.onChunkNoLongerNeeded(chunkFromChunkCoords);
            profiler.m_05582507();
            profiler.m_05582507();
         }

         profiler.m_05582507();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onWorldDoPreChunk event");
      }
   }

   public static void onNHPCHandleBlockAction(C_88014908 netHandlerPlayClient, C_49472060 packet) {
      try {
         if (!Minecraft.m_20213497().m_33616981()) {
            return;
         }

         if (!WDL.downloading) {
            return;
         }

         profiler.m_31706472("wdl.onBlockEvent");
         C_32594356 blockPosition = packet.m_98680670();
         C_81592558 blockType = packet.m_38512705();
         int data1 = packet.m_59634877();
         int data2 = packet.m_24532361();
         profiler.m_31706472("Core");
         WDLEvents.onBlockEvent(blockPosition, blockType, data1, data2);
         profiler.m_05582507();

         for (ModInfo modInfo : WDLApi.getImplementingExtensions(IBlockEventListener.class)) {
            profiler.m_31706472(modInfo.id);
            ((IBlockEventListener)modInfo.mod).onBlockEvent(WDL.worldClient, blockPosition, blockType, data1, data2);
            profiler.m_05582507();
         }

         profiler.m_05582507();
      } catch (Throwable e) {
         WDL.crashed(e, "WDL mod: exception in onNHPCHandleBlockAction event");
      }
   }
}
