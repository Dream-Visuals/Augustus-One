package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.ScreenStatics;
import java.io.IOException;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventInventoryClick;
import net.augustus.events.EventManager;
import net.augustus.events.listeners.InventoryClickListener;
import net.augustus.events.listeners.RenderGuiBackgroundListener;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.ui.TabbedMenuScreen;
import net.augustus.ui.menu.ClientMenuTab;
import net.augustus.utils.input.MouseInputUtil;
import net.augustus.utils.input.ToggleUtil;
import net.augustus.utils.render.GlStateSaver;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_10350466;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43588014;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_85740840.class)
public abstract class ScreenAdded extends C_85740840 {
   @Shadow private int f_29165101;
   @Shadow private int f_83817556;
   @Shadow private long f_92375018;

   public boolean allowNativeMouseClick;
   public GlStateSaver glStateSaver;
   public boolean leftMouseHeld;
   public boolean leftMouseSyntheticDown;
   public C_85740840 parentScreen;
   public boolean rightMouseHeld;
   public boolean rightMouseSyntheticDown;

   public boolean isAllowNativeMouseClick() {
      return this.allowNativeMouseClick;
   }

   public void simulateMouseClick(int n) {
      if (!ClientManagers.moduleManager.invManager.isToggled() || !ClientManagers.moduleManager.invManager.isBlockingGuiInput() || this.allowNativeMouseClick) {
         int n2 = Mouse.getEventX() * this.f_05230747 / this.f_78495264.f_31800787;
         int n3 = this.f_07021018 - Mouse.getEventY() * this.f_07021018 / this.f_78495264.f_74192110 - 1;
         if (!this.f_78495264.f_58088711.f_62081473 || this.f_29165101++ <= 0) {
            this.f_83817556 = n;
            this.f_92375018 = Minecraft.m_55160953();
            this.m_23755539(n2, n3, this.f_83817556);
         }
      }
   }

   public void simulateMouseRelease(int n) {
      if (!ClientManagers.moduleManager.invManager.isToggled() || !ClientManagers.moduleManager.invManager.isBlockingGuiInput() || this.allowNativeMouseClick) {
         int n2 = Mouse.getEventX() * this.f_05230747 / this.f_78495264.f_31800787;
         int n3 = this.f_07021018 - Mouse.getEventY() * this.f_07021018 / this.f_78495264.f_74192110 - 1;
         if (!this.f_78495264.f_58088711.f_62081473 || --this.f_29165101 <= 0) {
            this.f_83817556 = -1;
            this.m_47537840(n2, n3, n);
         }
      }
   }

   public void augustus$patch$Screen$renderTooltip(C_88708284 stack, int n, int n2) {
      if (!ClientManagers.moduleManager.antiStrike.shouldHideItemNames()) {
         List tooltip = stack.m_01428935(this.f_78495264.f_28396371, this.f_78495264.f_58088711.f_48790454);

         for (int i = 0; i < tooltip.size(); i++) {
            if (i == 0) {
               tooltip.set(i, stack.m_99166913().f_76827958 + (String)tooltip.get(i));
            } else {
               tooltip.set(i, C_49122968.f_63112394 + (String)tooltip.get(i));
            }
         }

         this.m_27390762(tooltip, n, n2);
      }
   }

   @Inject(method = "m_71793591(Lnet/minecraft/unmapped/C_88708284;II)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderTooltip$0(C_88708284 value, int n, int n2, CallbackInfo ci) {
      this.augustus$patch$Screen$renderTooltip(value, n, n2);
      ci.cancel();
   }

   public void augustus$patch$Screen$renderBackground(int n) {
      if (this.f_78495264.f_26407825 != null) {
         if (!RenderGuiBackgroundListener.postRenderGuiBackground(this).isCancelled()) {
            this.m_58083806(0, 0, this.f_05230747, this.f_07021018, -1072689136, -804253680);
         }
      } else {
         this.m_28963996(n);
      }
   }

   @Inject(method = "m_35226578(I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderBackground$1(int n, CallbackInfo ci) {
      this.augustus$patch$Screen$renderBackground(n);
      ci.cancel();
   }

   public void augustus$patch$Screen$sendChatMessage(String str, boolean flag) {
      if (flag) {
         this.f_78495264.ingameGUI.m_20387035().m_23422763(str);
      }

      this.f_78495264.f_28396371.m_83442988(str);
   }

   @Inject(method = "m_74071746(Ljava/lang/String;Z)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$sendChatMessage$2(String str, boolean flag, CallbackInfo ci) {
      this.augustus$patch$Screen$sendChatMessage(str, flag);
      ci.cancel();
   }

   public void augustus$patch$Screen$drawBackgroundTexture(int n) {
      this.glStateSaver.setCull(false);
      this.glStateSaver.setTexture2D(true);
      this.glStateSaver.setBlend(false);
      ClientSettings augustusServer = Augustus.getInstance().getModuleManager().clientSettings;
      if (augustusServer.isToggled() && augustusServer.customBackground.getValue()) {
         Augustus.getInstance().getBackgroundShaderManager().getCurrentShader().render(1800.0F);
      } else {
         C_37925375.m_04437956();
         C_37925375.m_31619385();
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         this.f_78495264.m_65924382().m_69671809(C_85740840.f_57894672);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         worldRenderer.m_90389466(7, C_90362304.f_70949019);
         worldRenderer.m_07150154(0.0, this.f_07021018, 0.0).m_37170459(0.0, this.f_07021018 / 32.0F + n).m_78017585(64, 64, 64, 255).m_27858740();
         worldRenderer.m_07150154(this.f_05230747, this.f_07021018, 0.0)
            .m_37170459(this.f_05230747 / 32.0F, this.f_07021018 / 32.0F + n)
            .m_78017585(64, 64, 64, 255)
            .m_27858740();
         worldRenderer.m_07150154(this.f_05230747, 0.0, 0.0).m_37170459(this.f_05230747 / 32.0F, n).m_78017585(64, 64, 64, 255).m_27858740();
         worldRenderer.m_07150154(0.0, 0.0, 0.0).m_37170459(0.0, n).m_78017585(64, 64, 64, 255).m_27858740();
         instance.m_70070273();
      }

      this.glStateSaver.restoreCull();
      this.glStateSaver.restoreTexture2D();
      this.glStateSaver.restoreBlend();
   }

   @Inject(method = "m_28963996(I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$drawBackgroundTexture$3(int n, CallbackInfo ci) {
      this.augustus$patch$Screen$drawBackgroundTexture(n);
      ci.cancel();
   }

   public void augustus$patch$Screen$handleKeyboard() throws IOException {
      char eventCharacter = Keyboard.getEventCharacter();
      int eventKey = Keyboard.getEventKey();
      boolean flag = !ScreenStatics.NO_TOGGLE_SCREENS.contains(this)
         && !(((Object)this) instanceof C_95462098)
         && !(((Object)this) instanceof C_84978437)
         && !(((Object)this) instanceof C_10350466)
         && !(((Object)this) instanceof C_43588014)
         && !(((Object)this) instanceof TabbedMenuScreen)
         && !(((Object)this) instanceof ClientMenuTab);
      ToggleUtil.onKeyboardInput(!flag);
      if (Keyboard.getEventKeyState() || eventKey == 0 && Character.isDefined(eventCharacter)) {
         this.m_29116903(eventCharacter, eventKey);
      }

      this.f_78495264.m_86051941();
   }

   @Inject(method = "m_81260096()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleKeyboard$4(CallbackInfo ci) {
      try {
         this.augustus$patch$Screen$handleKeyboard();
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }

   public void augustus$patch$Screen$handleInputs() throws IOException {
      if (Mouse.isCreated()
         && (
            !ClientManagers.moduleManager.guiMove.isToggled()
               || !ClientManagers.moduleManager.guiMove.canRotateInGui()
               || !MouseInputUtil.isButtonDown(0)
               || !MouseInputUtil.isButtonDown(1)
               || !ClientManagers.moduleManager.guiMove.isRotateOnlyWhileClicking()
         )) {
         EventInventoryClick event = InventoryClickListener.onInventoryClick();
         EventManager.getEventBus().post(51, event);
         if (event.isOverrideMouseInput()) {
            if (this.leftMouseSyntheticDown) {
               this.simulateMouseRelease(0);
               this.leftMouseSyntheticDown = false;
            }

            if (this.rightMouseSyntheticDown) {
               this.simulateMouseRelease(1);
               this.rightMouseSyntheticDown = false;
            }
         }

         for (int i = 0; i < event.getLeftClicks(); i++) {
            this.simulateMouseClick(0);
            this.simulateMouseRelease(0);
         }

         for (int j = 0; j < event.getRightClicks(); j++) {
            this.simulateMouseClick(1);
            this.simulateMouseRelease(1);
         }

         while (Mouse.next()) {
            int eventButton2 = Mouse.getEventButton();
            boolean eventButtonState = Mouse.getEventButtonState();
            if (eventButton2 != 0 && eventButton2 != 1) {
               boolean flag = !ScreenStatics.NO_TOGGLE_SCREENS.contains(this)
                  && !(((Object)this) instanceof C_95462098)
                  && !(((Object)this) instanceof C_84978437)
                  && !(((Object)this) instanceof C_10350466)
                  && !(((Object)this) instanceof C_43588014)
                  && !(((Object)this) instanceof TabbedMenuScreen)
                  && !(((Object)this) instanceof ClientMenuTab);
               ToggleUtil.onMouseInput(!flag);
            }

            if (event.isOverrideMouseInput()) {
               if (eventButton2 == 0) {
                  this.leftMouseHeld = eventButtonState;
               } else if (eventButton2 == 1) {
                  this.rightMouseHeld = eventButtonState;
               }
            } else {
               boolean flag2 = false;
               if (eventButton2 == 0 && this.leftMouseSyntheticDown != this.leftMouseHeld) {
                  this.leftMouseHeld = this.leftMouseSyntheticDown;
                  flag2 = true;
               }

               if (eventButton2 == 1 && this.rightMouseSyntheticDown != this.rightMouseHeld) {
                  this.rightMouseHeld = this.rightMouseSyntheticDown;
                  flag2 = true;
               }

               if (!flag2) {
                  this.m_29921564();
               }
            }
         }
      }

      if (Keyboard.isCreated()) {
         while (Keyboard.next()) {
            this.m_81260096();
         }
      }
   }

   @Inject(method = "m_28042391()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleInputs$5(CallbackInfo ci) {
      try {
         this.augustus$patch$Screen$handleInputs();
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }

   public void augustus$patch$Screen$handleMouse() throws IOException {
      if ((!ClientManagers.moduleManager.invManager.isToggled() || !ClientManagers.moduleManager.invManager.isBlockingGuiInput())
            && (!ClientManagers.moduleManager.refill.isToggled() || !ClientManagers.moduleManager.refill.shouldBlockInventoryActions())
         || this.allowNativeMouseClick) {
         int n = Mouse.getEventX() * this.f_05230747 / this.f_78495264.f_31800787;
         int n2 = this.f_07021018 - Mouse.getEventY() * this.f_07021018 / this.f_78495264.f_74192110 - 1;
         int eventButton2 = Mouse.getEventButton();
         if (Mouse.getEventButtonState()) {
            if (eventButton2 == 0) {
               this.leftMouseHeld = true;
               this.leftMouseSyntheticDown = true;
            }

            if (eventButton2 == 1) {
               this.rightMouseHeld = true;
               this.rightMouseSyntheticDown = true;
            }

            this.allowNativeMouseClick = true;
            ClientManagers.moduleManager.inventoryClicker.onPreClick();
            if (this.f_78495264.f_58088711.f_62081473 && this.f_29165101++ > 0) {
               return;
            }

            this.f_83817556 = eventButton2;
            this.f_92375018 = Minecraft.m_55160953();
            this.m_23755539(n, n2, this.f_83817556);
         } else if (eventButton2 != -1) {
            if (eventButton2 == 0) {
               this.leftMouseHeld = false;
               this.leftMouseSyntheticDown = false;
            }

            if (eventButton2 == 1) {
               this.rightMouseHeld = false;
               this.rightMouseSyntheticDown = false;
            }

            ClientManagers.moduleManager.inventoryClicker.onPostClick();
            if (this.f_78495264.f_58088711.f_62081473 && --this.f_29165101 > 0) {
               return;
            }

            this.f_83817556 = -1;
            this.m_47537840(n, n2, eventButton2);
            this.allowNativeMouseClick = false;
         } else if (this.f_83817556 != -1 && this.f_92375018 > 0L) {
            long l = Minecraft.m_55160953() - this.f_92375018;
            this.m_52921597(n, n2, this.f_83817556, l);
         }
      }
   }

   @Inject(method = "m_29921564()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleMouse$6(CallbackInfo ci) {
      try {
         this.augustus$patch$Screen$handleMouse();
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }

   @Inject(method = "<init>()V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(CallbackInfo ci) {
      this.glStateSaver = GlStateSaver.create();
      this.allowNativeMouseClick = false;
      this.leftMouseHeld = false;
      this.leftMouseSyntheticDown = false;
      this.rightMouseHeld = false;
      this.rightMouseSyntheticDown = false;
      this.parentScreen = null;
   }
}
