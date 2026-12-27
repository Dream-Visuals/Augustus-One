package fr.augustusfabric.mixin.added;

import baritone.api.BaritoneAPI;
import baritone.api.event.events.BlockInteractEvent;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import de.florianmichael.dietrichevents2.StateTypes;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.BlockPlaceStage;
import net.augustus.events.ClickButtonType;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.BlockPlaceListener;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.DropItemListener;
import net.augustus.events.listeners.LeftClickListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.world.NoPlaceDelay;
import net.augustus.ui.GuiIngameHook;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.RawMouseHelper;
import net.augustus.utils.combat.ProtectedPlayerCheck;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_10553137;
import net.minecraft.unmapped.C_11429682;
import net.minecraft.unmapped.C_13860305;
import net.minecraft.unmapped.C_21479319;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26894433;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_57523413;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_63441051;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_72103717;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_74891195;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82837181;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87542771;
import net.minecraft.unmapped.C_87604186;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_11429682.C_09602128;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_40996800.C_42934102;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.Validate;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftAdded extends Minecraft {
   @Shadow @Final private static org.apache.logging.log4j.Logger f_36657224;
   protected MinecraftAdded() {
      super((net.minecraft.unmapped.C_10553137)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_60600521 f_24859613;
   @Shadow protected abstract java.nio.ByteBuffer m_01025029(java.io.InputStream inputStream);
   @Shadow protected abstract void m_20685309();
   @Shadow protected abstract void m_77225877(boolean flag);

   public C_06196994 blurFramebuffer;
   public long gameElapsedTicks;
   public float gameTotalTicks;
   public boolean hittingBlockCustom;
   public GuiIngameHook ingameGUI;
   public C_85740840 lastDisplayedScreen;
   public C_24654288 lastObjectMouseOver;
   public RawMouseHelper mouseHelper;
   public boolean prevHittingBlockCustom;
   public C_24654288 previousObjectMouseOver;
   public C_85740840 previousScreen;
   public Queue priorityScheduledTasks;
   public long projectedGameTicks;
   public long projectedRealTicks;
   public boolean ranMultipleTicks;
   public long realElapsedTicks;
   public C_82837181 realTimer;
   public float realTotalTicks;
   public int remainingTicksInFrame;
   public boolean skipGameTick;
   public int ticksLookingAtEntity;
   public int ticksNotLookingAtEntity;
   public int ticksWithoutScreen;
   public boolean wasLeftClicking;

   public ListenableFuture addPriorityScheduledTask(Callable callable) {
      Validate.notNull(callable);
      if (!this.m_33616981()) {
         ListenableFutureTask listenableFutureTask = ListenableFutureTask.create(callable);
         synchronized (this.priorityScheduledTasks) {
            this.priorityScheduledTasks.add(listenableFutureTask);
            return listenableFutureTask;
         }
      } else {
         try {
            return Futures.immediateFuture(callable.call());
         } catch (Exception e) {
            return Futures.immediateFailedFuture(e);
         }
      }
   }

   public ListenableFuture addScheduledTaskDirect(Runnable runnable) {
      Validate.notNull(runnable);
      return this.addPriorityScheduledTask(Executors.callable(runnable));
   }

   public int getTicksWithoutScreen() {
      return this.ticksWithoutScreen;
   }

   public C_82837181 getTimer() {
      return this.f_45385386;
   }

   public boolean isNotInGui() {
      C_85740840 currentScreen2 = this.f_70816363;
      if (this.f_70816363 != null) {
         return false;
      } else {
         currentScreen2 = this.previousScreen;
         if (currentScreen2 != null) {
            return false;
         } else {
            C_57778754 thePlayer2 = this.f_28396371;
            if (this.f_28396371 == null) {
               return false;
            } else {
               thePlayer2 = this.f_28396371;
               return thePlayer2.getSpoofedScreen() == null;
            }
         }
      }
   }

   public void sendClickBlockToControllerWithSlot(boolean flag, C_24654288 hit, C_32594356 pos, int n) {
      C_57778754 player = null;
      this.hittingBlockCustom = false;
      int currentItem = this.f_28396371.f_29439708.f_13682807;
      this.f_28396371.f_29439708.f_13682807 = n;
      int n2 = flag ? 1 : 0;
      if (!flag) {
         this.f_12143847 = 0;
      }

      n2 = this.f_12143847;
      if (n2 <= 0) {
         player = this.f_28396371;
         if (!this.f_28396371.m_14571956()) {
            if (flag && hit != null && hit.f_92820457 == C_25850426.f_13890456) {
               if (this.f_26407825.m_77852500(pos).m_41958956().m_80029306() != C_89604096.f_74758574
                  && this.f_17639899.onPlayerDamageBlockWithSlot(pos, hit.f_72698539, n)) {
                  this.f_49464910.m_96196664(pos, hit.f_72698539);
                  this.f_28396371.m_68509015();
                  this.hittingBlockCustom = true;
               }
            } else {
               boolean flag5 = !this.hittingBlockCustom && this.prevHittingBlockCustom;
               this.f_17639899.abortBlockBreaking(flag5);
               this.f_28396371.resetTicksSinceLastSwing();
            }
         }
      }

      player = this.f_28396371;
      player.f_29439708.f_13682807 = currentItem;
      this.hittingBlockCustom = this.prevHittingBlockCustom;
   }

   public synchronized void setSession(C_87604186 session2) {
      this.f_69329575 = session2;
   }

   public void setWindowIcon(boolean flag) {
      if (C_11429682.m_28752873() != C_09602128.f_35327376) {
         InputStream in = null;
         InputStream in2 = null;

         try {
            if (flag) {
               in = this.f_24859613.m_30271520(new C_22168528("icons/icon_16x16.png"));
               in2 = this.f_24859613.m_30271520(new C_22168528("icons/icon_32x32.png"));
            } else {
               in = Minecraft.class.getClassLoader().getResourceAsStream("assets/augustus/pictures/logo_16x16.png");
               in2 = Minecraft.class.getClassLoader().getResourceAsStream("assets/augustus/pictures/logo_32x32.png");
            }

            if (in != null && in2 != null) {
               Display.setIcon(new ByteBuffer[]{this.m_01025029(in), this.m_01025029(in2)});
            }
         } catch (IOException e) {
            f_36657224.error("Couldn't set icon", e);
         } finally {
            IOUtils.closeQuietly(in);
            IOUtils.closeQuietly(in2);
         }
      }
   }

   public C_88708284 storeTEInStack(C_98888256 item, int n, C_40735137 tileEntity) {
      C_88708284 stack = new C_88708284(item, 1, n);
      C_74087615 tag2 = new C_74087615();
      tileEntity.m_55164141(tag2);
      if (item == C_97448347.f_53685217 && tag2.m_97612750("Owner")) {
         C_74087615 compoundTag = tag2.m_81819352("Owner");
         C_74087615 tag3 = new C_74087615();
         tag3.m_21770494("SkullOwner", compoundTag);
         stack.m_71422766(tag3);
         return stack;
      } else {
         stack.m_66478138("BlockEntityTag", tag2);
         C_74087615 tag = new C_74087615();
         C_79370641 tagList = new C_79370641();
         tagList.m_43125067(new C_74891195("(+NBT)"));
         tag.m_21770494("Lore", tagList);
         stack.m_66478138("display", tag);
         return stack;
      }
   }

   public void augustus$tickInput() {
      C_57778754 value = this.f_28396371;
      if (value != null) {
         Augustus.getInstance().getModuleManager().saveMoveKeys.incrementInGameTicks();

         for (int n = 0; n < 9; n++) {
            boolean flag = this.f_58088711.f_81621289[n].m_37810647();
            if (flag) {
               flag = this.f_28396371.m_13836848();
               if (flag) {
                  this.ingameGUI.m_35391357().onHotbarSelected(n);
               } else {
                  SilentSlotManager.realHotbarSlot = n;
                  this.f_28396371.f_29439708.f_13682807 = n;
               }
            }
         }

         SilentSlotListener.onSilentSlot(StateTypes.PRE);
         SilentSlotManager.resetSlot(this.f_28396371.f_29439708.f_13682807);
         SilentSlotListener.onSilentSlot(StateTypes.POST);
         boolean flag2 = this.isNotInGui();
         if (flag2) {
            this.f_28396371.f_29439708.f_13682807 = SilentSlotManager.tickAndResolveSlot();
         }

         boolean flag3 = this.f_58088711.f_29432737 != C_42934102.f_03841634;

         while (this.f_58088711.f_09184409.m_37810647()) {
            boolean flag4 = this.f_17639899.m_44004774();
            if (flag4) {
               this.f_28396371.m_02937847();
            } else {
               ViaAugustus.sendOpenInventoryPacketIfLegacy();
               this.m_52715402(new C_85589673(this.f_28396371));
            }
         }

         boolean flag5 = this.f_28396371.m_13836848();
         if (!flag5) {
            DropItemListener.postDropItem();
         }

         boolean flag6;
         if (!this.f_58088711.f_53542110.m_37810647()) {
            flag6 = this.f_58088711.f_02302636.m_37810647();
         } else {
            do {
               flag6 = this.f_28396371.m_13836848();
               if (!flag6) {
                  this.f_28396371.m_15592321(C_85740840.m_74343108());
               }
            } while (this.f_58088711.f_53542110.m_37810647());

            flag6 = this.f_58088711.f_02302636.m_37810647();
         }

         while (flag6 && flag3) {
            this.m_52715402(new C_63704535());
            flag6 = this.f_58088711.f_02302636.m_37810647();
         }

         if (this.f_70816363 == null) {
            flag2 = this.f_58088711.f_38000340.m_37810647();
            if (flag2 && flag3) {
               this.m_52715402(new C_63704535("/"));
            }
         }

         EventClick.tickCounter.increment();
         int var75Clicks = 0;
         EventClick.clicksThisTick = var75Clicks;
         ClickButtonType clickButtonType = ClickButtonType.LEFT;
         boolean flag7 = this.f_58088711.f_49149367.m_70603120();
         boolean flag8 = this.f_58088711.f_16700522.m_70603120();
         Runnable runnable = this::m_61857590;
         EventClick eventClick = ClickListener.onClick(clickButtonType, flag7, flag8, this::m_16966855, runnable);
         var75Clicks = eventClick.getLeftClicks();
         int n2 = eventClick.isIgnoreVanillaClicks() ? 0 : this.f_58088711.f_16700522.getPressTime();
         int n3 = var75Clicks + n2;
         var75Clicks = eventClick.getRightClicks();
         int n4 = eventClick.isIgnoreVanillaClicks() ? 0 : this.f_58088711.f_49149367.getPressTime();
         int n5 = var75Clicks + n4;
         int n6 = eventClick.isIgnoreVanillaClicks() ? 0 : this.f_58088711.f_77334082.getPressTime();
         int n7 = n6;
         byte b = (byte)(eventClick.isRightMouseDown() ? 1 : 0);
         byte b2 = (byte)(eventClick.isLeftMouseDown() ? 1 : 0);
         boolean flag9 = eventClick.isBlockAllClicks();
         if (flag9) {
            n3 = 0;
            n5 = 0;
            n7 = 0;
            b = 0;
            b2 = 0;
         }

         this.f_58088711.f_16700522.setPressTime(0);
         this.f_58088711.f_49149367.setPressTime(0);
         this.f_58088711.f_77334082.setPressTime(0);
         flag9 = false;
         boolean flag10 = flag9;
         boolean flag11 = false;
         flag9 = eventClick.isForceBreakBlock();
         if (flag9) {
            flag10 = true;
            flag11 = true;
         }

         flag9 = eventClick.isCancelled();
         if (!flag9) {
            C_57778754 value2 = this.f_28396371;
            if (this.f_28396371 != null) {
               value2 = this.f_28396371;
               if (value2.m_14571956()) {
                  if (b == 0 || ClientManagers.moduleManager.fixes.shouldApplyIntaveBlockingFix()) {
                     this.f_17639899.m_19215196(this.f_28396371);
                  }
               } else {
                  int n8 = 0;
                  boolean flag12 = false;

                  for (int n9 = 0; n9 < n3; n9++) {
                     boolean var54Breaking = eventClick.isBreakingBlock();
                     if (!var54Breaking) {
                        n8 = eventClick.getLeftClicks();
                        if (n8 > 0) {
                           C_24654288 value3 = this.f_81460813;
                           if (this.f_81460813 != null) {
                              value3 = this.f_81460813;
                              if (value3.f_92820457 == C_25850426.f_13890456) {
                                 int n10 = 0;
                                 if (this.wasLeftClicking) {
                                    n10 = DefaultRandomGenerator.instance.nextInt(0, 100);
                                    if (n10 >= 20) {
                                       break;
                                    }
                                 }
                              }
                           }
                        }
                     }

                     eventClick.getLeftClickAction().run();
                     EventClick.pendingBlockBreakDelay = true;
                     EventClick.clicksThisTick++;
                     boolean flag13 = true;
                     flag12 = flag13;
                  }

                  boolean flag14 = eventClick.isOverrideBlockBreak();
                  int var107Ticks = 0;
                  if (!flag14) {
                     flag14 = eventClick.isDelayBlockBreak();
                     if (flag14) {
                        var107Ticks = this.f_12143847;
                        boolean flag15;
                        if (this.f_12143847 <= 100) {
                           flag15 = EventClick.shouldBreakBlockAfterDelay(eventClick.isDelayBlockBreak());
                           if (flag15) {
                              flag15 = true;
                           } else {
                              flag15 = false;
                           }
                        } else {
                           flag15 = false;
                        }

                        flag10 = flag15;
                     } else {
                        var107Ticks = this.f_12143847;
                        boolean flag16;
                        if (var107Ticks <= 100) {
                           if (this.f_70816363 == null) {
                              if (b2 != 0) {
                                 flag16 = this.f_92501186;
                                 if (flag16) {
                                    flag16 = true;
                                 } else {
                                    flag16 = false;
                                 }
                              } else {
                                 flag16 = false;
                              }
                           } else {
                              flag16 = false;
                           }
                        } else {
                           flag16 = false;
                        }

                        flag10 = flag16;
                     }
                  } else {
                     var107Ticks = this.f_12143847;
                     boolean flag17;
                     if (this.f_12143847 <= 100) {
                        boolean flag18 = eventClick.isBreakingBlock();
                        if (flag18 && this.f_70816363 == null) {
                           flag17 = true;
                        } else {
                           flag17 = false;
                        }
                     } else {
                        flag17 = false;
                     }

                     flag10 = flag17;
                  }

                  flag11 = true;
                  if (flag10 && !flag12) {
                     boolean flag19 = EventClick.wasBreakingBlock;
                     if (!EventClick.wasBreakingBlock && this.f_81460813 != null) {
                        eventClick.getLeftClickAction().run();
                        EventClick.pendingBlockBreakDelay = true;
                        EventClick.clicksThisTick++;
                     }
                  }

                  boolean flag20 = false;
                  byte b3 = 0;
                  int n11 = b3;

                  while (true) {
                     boolean flag21 = n11 < n5 && eventClick.isAllowRightClick() && !ClientManagers.moduleManager.fixes.shouldApplyIntaveBlockingFix();
                     if (!flag21 && (!flag20 || !eventClick.isAllowMultiRightClick() || n11 >= 10)) {
                        b3 = 0;

                        for (int n12 = b3; n12 < n7; n12++) {
                           this.m_20685309();
                        }
                        break;
                     }

                     boolean flag22 = ClientManagers.moduleManager.noMiningTrace.isToggled();
                     if (flag22) {
                        flag22 = ClientManagers.moduleManager.noMiningTrace.alwaysAtRightClicking.getValue();
                        if (flag22) {
                           this.f_19113424.getMouseOver(1.0F, true);
                        }
                     }

                     eventClick.getRightClickAction().run();
                     flag22 = ClientManagers.moduleManager.noPlaceDelay.isToggled();
                     if (flag22) {
                        C_24654288 value4 = this.f_81460813;
                        if (this.f_81460813 != null) {
                           value4 = this.f_81460813;
                           if (value4.f_92820457 == C_25850426.f_13890456) {
                              value4 = this.f_81460813;
                              if (value4.m_76126067() != null) {
                                 this.f_19113424.getMouseOver(1.0F, false);
                                 byte b4 = (byte)(Augustus.getInstance().getModuleManager().smartRaytrace.isToggled() ? 1 : 0);
                                 if (b4 != 0) {
                                    Augustus.getInstance().getModuleManager().smartRaytrace.updateSmartRaytrace();
                                 }

                                 C_88708284 value5 = this.f_28396371.m_01577449();
                                 C_32594356 value6 = this.f_81460813.m_76126067();
                                 C_94584382 value7 = this.f_81460813.f_94083482;
                                 b4 = (byte)(PlayerUtil.canPlaceBlockAt(value5, value6, this.f_81460813.f_72698539, value7) ? 1 : 0);
                                 boolean flag23;
                                 if (b4 != 0) {
                                    flag23 = NoPlaceDelay.isFacingEnabled(this.f_81460813.f_72698539);
                                    if (flag23) {
                                       flag23 = true;
                                    } else {
                                       flag23 = false;
                                    }
                                 } else {
                                    flag23 = false;
                                 }

                                 flag20 = flag23;
                              } else {
                                 flag22 = false;
                                 flag20 = flag22;
                              }
                           } else {
                              flag22 = false;
                              flag20 = flag22;
                           }
                        } else {
                           flag22 = false;
                           flag20 = flag22;
                        }
                     } else {
                        flag22 = false;
                        flag20 = flag22;
                     }

                     n11++;
                  }
               }

               if (b != 0) {
                  int var50Ticks = this.f_98934656;
                  if (this.f_98934656 == 0) {
                     boolean flag24 = this.f_28396371.m_14571956();
                     if (!flag24) {
                        flag24 = eventClick.isAllowRightClick();
                        if (flag24) {
                           flag24 = ClientManagers.moduleManager.fixes.shouldApplyIntaveBlockingFix();
                           if (!flag24) {
                              eventClick.getRightClickAction().run();
                           }
                        }
                     }
                  }
               }
            }
         }

         double d = EventClick.clicksThisTick;
         EventClick.recentClicksBuffer.add(d);
         if (!flag11) {
            boolean flag25 = eventClick.isOverrideBlockBreak();
            int var92Ticks = 0;
            if (!flag25) {
               flag25 = eventClick.isDelayBlockBreak();
               if (flag25) {
                  var92Ticks = this.f_12143847;
                  boolean flag26;
                  if (this.f_12143847 <= 100) {
                     flag26 = EventClick.shouldBreakBlockAfterDelay(eventClick.isDelayBlockBreak());
                     if (flag26) {
                        flag26 = true;
                     } else {
                        flag26 = false;
                     }
                  } else {
                     flag26 = false;
                  }

                  flag10 = flag26;
               } else {
                  var92Ticks = this.f_12143847;
                  boolean flag27;
                  if (var92Ticks <= 100) {
                     if (this.f_70816363 == null) {
                        if (b2 != 0) {
                           flag27 = this.f_92501186;
                           if (flag27) {
                              flag27 = true;
                           } else {
                              flag27 = false;
                           }
                        } else {
                           flag27 = false;
                        }
                     } else {
                        flag27 = false;
                     }
                  } else {
                     flag27 = false;
                  }

                  flag10 = flag27;
               }
            } else {
               var92Ticks = this.f_12143847;
               boolean flag28;
               if (this.f_12143847 <= 100) {
                  boolean flag29 = eventClick.isBreakingBlock();
                  if (flag29 && this.f_70816363 == null) {
                     flag28 = true;
                  } else {
                     flag28 = false;
                  }
               } else {
                  flag28 = false;
               }

               flag10 = flag28;
            }
         }

         Runnable runnable2 = eventClick.getBlockBreakAction();
         if (runnable2 == null) {
            this.m_77225877(flag10);
            EventClick.wasBreakingBlock = flag10;
         } else {
            runnable2 = eventClick.getBlockBreakAction();
            runnable2.run();
         }

         this.wasLeftClicking = flag10;
      }
   }

   public void augustus$patch$Minecraft$doPick() {
      C_24654288 hit = null;
      C_81592558 block = null;
      if (this.f_81460813 != null) {
         ClickListener.onClick(ClickButtonType.MID);
         byte b = (byte)(this.f_28396371.f_77844715.f_63336874 ? 1 : 0);
         int n = 0;
         boolean flag = false;
         C_40735137 tileEntity = null;
         C_25850426 typeOfHit = this.f_81460813.f_92820457;
         C_25850426 block2 = C_25850426.f_13890456;
         Object obj;
         if (this.f_81460813.f_92820457 == C_25850426.f_13890456) {
            C_32594356 blockPos = this.f_81460813.m_76126067();
            C_81592558 block3 = this.f_26407825.m_77852500(blockPos).m_41958956();
            if (block3.m_80029306() == C_89604096.f_74758574) {
               return;
            }

            obj = block3.m_43056668(this.f_26407825, blockPos);
            if (obj == null) {
               return;
            }

            if (b != 0) {
               byte b2 = (byte)(C_85740840.m_74343108() ? 1 : 0);
               if (b2 != 0) {
                  tileEntity = this.f_26407825.m_40611090(blockPos);
               }
            }

            boolean flag2 = obj instanceof C_71827890;
            if (flag2) {
               flag2 = block3.m_24340467();
               if (!flag2) {
                  block = C_81592558.m_39854697((C_98888256)obj);
               } else {
                  block = block3;
               }
            } else {
               block = block3;
            }

            n = block.m_89320689(this.f_26407825, blockPos);
            flag = ((C_98888256)obj).m_52352354();
         } else {
            hit = this.f_81460813;
            typeOfHit = this.f_81460813.f_92820457;
            block2 = C_25850426.f_19478796;
            if (typeOfHit != block2) {
               return;
            }

            hit = this.f_81460813;
            if (hit.f_38514196 == null) {
               return;
            }

            if (b == 0) {
               return;
            }

            byte b3 = (byte)(this.f_81460813.f_38514196 instanceof C_57523413 ? 1 : 0);
            if (b3 != 0) {
               obj = C_97448347.f_25370925;
            } else {
               b3 = (byte)(this.f_81460813.f_38514196 instanceof C_63441051 ? 1 : 0);
               if (b3 != 0) {
                  obj = C_97448347.f_26383921;
               } else {
                  b3 = (byte)(this.f_81460813.f_38514196 instanceof C_26894433 ? 1 : 0);
                  if (b3 != 0) {
                     C_88708284 displayedItem = ((C_26894433)this.f_81460813.f_38514196).m_69644049();
                     if (displayedItem == null) {
                        obj = C_97448347.f_08010282;
                     } else {
                        obj = displayedItem.m_23235460();
                        n = displayedItem.m_21098843();
                        flag = true;
                     }
                  } else {
                     b3 = (byte)(this.f_81460813.f_38514196 instanceof C_21479319 ? 1 : 0);
                     if (b3 != 0) {
                        C_21479319 entityHit2 = (C_21479319)this.f_81460813.f_38514196;
                        switch (entityHit2.m_08373240()) {
                           case f_75661305:
                              obj = C_97448347.f_85277161;
                              break;
                           case f_80095202:
                              obj = C_97448347.f_17443694;
                              break;
                           case f_06314394:
                              obj = C_97448347.f_95607528;
                              break;
                           case f_92332044:
                              obj = C_97448347.f_92665342;
                              break;
                           case f_93613953:
                              obj = C_97448347.f_16927569;
                              break;
                           default:
                              obj = C_97448347.f_05468686;
                        }
                     } else {
                        b3 = (byte)(this.f_81460813.f_38514196 instanceof C_13860305 ? 1 : 0);
                        if (b3 != 0) {
                           obj = C_97448347.f_31311622;
                        } else {
                           b3 = (byte)(this.f_81460813.f_38514196 instanceof C_32974152 ? 1 : 0);
                           if (b3 != 0) {
                              obj = C_97448347.f_47327757;
                           } else {
                              obj = C_97448347.f_94356010;
                              n = C_72103717.m_73828329(this.f_81460813.f_38514196);
                              flag = true;
                              if (!C_72103717.f_06564953.containsKey(n)) {
                                 return;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         C_87542771 inventoryPlayer = this.f_28396371.f_29439708;
         if (tileEntity == null) {
            inventoryPlayer.m_45137285((C_98888256)obj, n, flag, b != 0);
         } else {
            C_88708284 stack2 = this.storeTEInStack((C_98888256)obj, n, tileEntity);
            inventoryPlayer.m_33431716(inventoryPlayer.f_13682807, stack2);
         }

         if (b != 0) {
            int n2 = this.f_28396371.f_67740326.f_84566804.size() - 9 + inventoryPlayer.f_13682807;
            this.f_17639899.m_40375207(inventoryPlayer.m_87969967(inventoryPlayer.f_13682807), n2);
         }
      }
   }

   @Inject(method = "m_20685309()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$doPick$0(CallbackInfo ci) {
      this.augustus$patch$Minecraft$doPick();
      ci.cancel();
   }

   public void augustus$patch$Minecraft$doUse() {
      int n = this.f_17639899.isHittingBlock() ? 1 : 0;
      if (n != 0) {
         boolean flag = ClientManagers.moduleManager.fixes.isPlaceWhileBreakEnabled();
         if (!flag) {
            return;
         }
      }

      n = this.f_98934656;
      this.f_98934656 = 4;
      byte b = 1;
      C_88708284 stack = this.f_28396371.f_29439708.m_27760697();
      if (this.f_81460813 == null) {
         f_36657224.warn("Null returned as 'hitResult', this shouldn't happen!");
      } else {
         switch (this.f_81460813.f_92820457) {
            case f_19478796:
               boolean flag2 = this.f_17639899.m_71565527(this.f_28396371, this.f_81460813.f_38514196, this.f_81460813);
               if (flag2) {
                  b = 0;
               } else {
                  flag2 = this.f_17639899.m_00790586(this.f_28396371, this.f_81460813.f_38514196);
                  if (flag2) {
                     b = 0;
                  }
               }
               break;
            case f_13890456:
               C_32594356 blockPos = this.f_81460813.m_76126067();
               if (this.f_26407825.m_77852500(blockPos).m_41958956().m_80029306() != C_89604096.f_74758574) {
                  if (stack == null) {
                     n = 0;
                  } else {
                     n = stack.f_60602012;
                  }

                  boolean isCancelled = BlockPlaceListener.postBlockPlace(BlockPlaceStage.PRE).isCancelled();
                  if (isCancelled) {
                     this.f_98934656 = n;
                     return;
                  }

                  isCancelled = this.f_17639899
                     .m_10759796(this.f_28396371, this.f_26407825, stack, blockPos, this.f_81460813.f_72698539, this.f_81460813.f_94083482);
                  if (isCancelled) {
                     b = 0;
                     this.f_28396371.m_68509015();
                     isCancelled = Augustus.getInstance().getModuleManager().baritone.isToggled();
                     if (isCancelled) {
                        BaritoneAPI.getProvider()
                           .getPrimaryBaritone()
                           .getGameEventHandler()
                           .onBlockInteract(new BlockInteractEvent(blockPos, BlockInteractEvent.Type.USE));
                     }
                  }

                  if (stack == null) {
                     return;
                  }

                  n = stack.f_60602012;
                  if (stack.f_60602012 == 0) {
                     this.f_28396371.f_29439708.f_35249023[this.f_28396371.f_29439708.f_13682807] = null;
                  } else {
                     n = stack.f_60602012;
                     if (n == n) {
                        boolean flag3 = this.f_17639899.m_87073809();
                        if (flag3) {
                           this.f_19113424.f_75697535.m_73414843();
                        }
                     } else {
                        this.f_19113424.f_75697535.m_73414843();
                     }
                  }
               }
         }
      }

      if (b != 0) {
         C_88708284 currentItem = this.f_28396371.f_29439708.m_27760697();
         if (currentItem != null) {
            if (!this.f_17639899.m_85917970(this.f_28396371, this.f_26407825, currentItem)) {
               return;
            }

            this.f_19113424.f_75697535.m_65790524();
         }
      }
   }

   @Inject(method = "m_61857590()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$doUse$1(CallbackInfo ci) {
      this.augustus$patch$Minecraft$doUse();
      ci.cancel();
   }

   public void augustus$patch$Minecraft$doAttack() {
      Minecraft mc = null;
      Minecraft mc2 = null;
      Minecraft mc3 = null;
      boolean flag = false;
      C_24654288 objectMouseOver2 = this.f_81460813;
      if (this.f_81460813 != null) {
         objectMouseOver2 = this.f_81460813;
         if (objectMouseOver2.f_92820457 == C_25850426.f_19478796) {
            objectMouseOver2 = this.f_81460813;
            int n = ProtectedPlayerCheck.isProtectedPlayer(objectMouseOver2.f_38514196) ? 1 : 0;
            if (n != 0) {
               return;
            }
         }
      }

      int n = ClientManagers.moduleManager.fixes.isToggled() ? 1 : 0;
      if (n != 0) {
         String fixMode = ClientManagers.moduleManager.fixes.hitDelayFixMode.getSelectedValue();
         boolean applyFix = fixMode.equals("OnlyAtTargetLite") && this.f_12143847 < 9
            || fixMode.equals("OnlyAtTarget") && ClientManagers.moduleManager.fixes.shouldApplyHitDelayFix(this.f_12143847 < 9);
         if (applyFix && this.f_81460813 != null && this.f_81460813.f_92820457 == C_25850426.f_19478796) {
            this.f_12143847 = 0;
         }
      }

      n = this.f_12143847;
      if (n > 0) {
         boolean flag2 = ClientManagers.moduleManager.debug.lostHitDebug.getValue();
         if (flag2) {
            flag2 = ClientManagers.moduleManager.debug.isToggled();
            if (flag2 && this.f_81460813 != null && this.f_81460813.f_92820457 == C_25850426.f_19478796) {
               ChatUtil.sendChat("Lost Hit");
            }
         }
      }

      n = this.f_12143847;
      if (n <= 0) {
         if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8)) {
            this.f_28396371.m_68509015();
         }

         if (this.f_81460813 == null) {
            f_36657224.error("Null returned as 'hitResult', this shouldn't happen!");
            if (this.f_17639899.m_55852432()) {
               this.f_12143847 = 10;
            }
         } else {
            boolean attackedOrClicked = false;
            switch (this.f_81460813.f_92820457) {
               case f_19478796:
                  this.f_17639899.m_41462154(this.f_28396371, this.f_81460813.f_38514196);
                  attackedOrClicked = true;
                  break;
               case f_13890456:
                  C_32594356 blockPos = this.f_81460813.m_76126067();
                  if (this.f_26407825.m_77852500(blockPos).m_41958956().m_80029306() != C_89604096.f_74758574) {
                     this.f_17639899.m_60676490(blockPos, this.f_81460813.f_72698539);
                     if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
                        BaritoneAPI.getProvider()
                           .getPrimaryBaritone()
                           .getGameEventHandler()
                           .onBlockInteract(new BlockInteractEvent(blockPos, BlockInteractEvent.Type.START_BREAK));
                     }

                     attackedOrClicked = true;
                  }
               case f_05942551:
            }

            if (!attackedOrClicked) {
               if (this.f_17639899.m_55852432()) {
                  this.f_12143847 = 10;
                  if (ClientManagers.moduleManager.fixes.isToggled() && ClientManagers.moduleManager.fixes.hitDelayFixMode.getSelectedValue().equals("Default")
                     )
                   {
                     this.f_12143847 = 0;
                  }
               }

               this.f_28396371.resetTicksSinceLastSwing();
            }

            if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
               this.f_28396371.m_68509015();
            }
         }
      }

      LeftClickListener.onLeftClick();
   }

   @Inject(method = "m_16966855()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$doAttack$2(CallbackInfo ci) {
      this.augustus$patch$Minecraft$doAttack();
      ci.cancel();
   }

   public void augustus$patch$Minecraft$handleMouseDown(boolean flag) {
      Minecraft mc = null;
      int n = flag ? 1 : 0;
      if (!flag) {
         this.f_12143847 = 0;
      }

      n = this.f_12143847;
      if (n <= 0) {
         boolean flag3 = this.f_28396371.m_14571956();
         if (!flag3) {
            if (flag) {
               if (this.f_81460813 != null) {
                  if (this.f_81460813.f_92820457 == C_25850426.f_13890456) {
                     C_32594356 blockPos = this.f_81460813.m_76126067();
                     if (this.f_26407825.m_77852500(blockPos).m_41958956().m_80029306() != C_89604096.f_74758574) {
                        boolean flag2 = this.f_17639899.m_16761237(blockPos, this.f_81460813.f_72698539);
                        if (flag2) {
                           flag2 = ClientManagers.moduleManager.noBlockParticles.isToggled();
                           if (!flag2) {
                              this.f_49464910.m_96196664(blockPos, this.f_81460813.f_72698539);
                           }

                           this.f_28396371.m_68509015();
                        }
                     }
                  } else {
                     this.f_17639899.m_43278352();
                  }
               } else {
                  this.f_17639899.m_43278352();
               }
            } else {
               this.f_17639899.m_43278352();
            }
         }
      }

      boolean flag4 = ClientManagers.moduleManager.fixes.isToggled();
      if (flag4) {
         flag4 = ClientManagers.moduleManager.fixes.hitDelayFixMode.getSelectedValue().equals("WithoutDoubleClick");
         if (flag4) {
            this.f_12143847 = 0;
         }
      }
   }

   @Inject(method = "m_77225877(Z)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleMouseDown$3(boolean flag, CallbackInfo ci) {
      this.augustus$patch$Minecraft$handleMouseDown(flag);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_10553137;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_10553137 value, CallbackInfo ci) {
      this.realElapsedTicks = 0L;
      this.gameElapsedTicks = 0L;
      this.projectedRealTicks = 0L;
      this.projectedGameTicks = 0L;
      this.realTotalTicks = 0.0F;
      this.gameTotalTicks = 0.0F;
      this.realTimer = new C_82837181(20.0F);
      this.ticksLookingAtEntity = 0;
      this.ticksNotLookingAtEntity = 0;
      this.priorityScheduledTasks = Queues.newArrayDeque();
      this.wasLeftClicking = false;
      this.ticksWithoutScreen = 0;
      this.skipGameTick = false;
      this.ranMultipleTicks = false;
      this.remainingTicksInFrame = 0;
   }
}
