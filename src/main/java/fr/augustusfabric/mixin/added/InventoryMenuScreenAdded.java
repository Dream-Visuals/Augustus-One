package fr.augustusfabric.mixin.added;

import java.io.IOException;
import net.augustus.ClientManagers;
import net.augustus.utils.player.InventoryUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87542771;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88708284;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_87711245.class)
public abstract class InventoryMenuScreenAdded extends C_87711245 {
   protected InventoryMenuScreenAdded() {
      super((net.minecraft.unmapped.C_46053237)null);
   }

   @Shadow private int f_01002396;
   @Shadow private boolean f_04987612;
   @Shadow private int f_07671930;
   @Shadow private long f_24358209;
   @Shadow private boolean f_27432273;
   @Shadow private net.minecraft.unmapped.C_88708284 f_27946952;
   @Shadow private net.minecraft.unmapped.C_88708284 f_30100487;
   @Shadow private long f_33698465;
   @Shadow private net.minecraft.unmapped.C_12356698 f_37902548;
   @Shadow private int f_49007750;
   @Shadow private int f_52253396;
   @Shadow private int f_57901744;
   @Shadow private net.minecraft.unmapped.C_88708284 f_64241824;
   @Shadow private net.minecraft.unmapped.C_12356698 f_71971935;
   @Shadow private net.minecraft.unmapped.C_12356698 f_75131796;
   @Shadow private int f_76901276;
   @Shadow private net.minecraft.unmapped.C_12356698 f_79955659;
   @Shadow private boolean f_83929846;
   @Shadow protected abstract net.minecraft.unmapped.C_12356698 m_06972709(int n, int n2);
   @Shadow protected abstract void m_49263567(net.minecraft.unmapped.C_88708284 value, int n, int n2, java.lang.String str);
   @Shadow protected abstract void m_79711246(net.minecraft.unmapped.C_12356698 value);

   public boolean forceShiftClick;

   public void augustus$patch$InventoryMenuScreen$mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      if (mouseButton - 100 == super.f_78495264.f_58088711.f_09184409.m_31350030()) {
         super.f_78495264.f_28396371.m_13107648();
      }

      InventoryUtil.setLastCursorPos(mouseX, mouseY);
      if (ClientManagers.moduleManager.invManager.isToggled()) {
         ClientManagers.moduleManager.invManager.resetActionTickCounters();
      }

      if (ClientManagers.moduleManager.chestStealer.isToggled()) {
         ClientManagers.moduleManager.chestStealer.resetClickTickCounter();
      }

      super.m_23755539(mouseX, mouseY, mouseButton);
      boolean flag = mouseButton == super.f_78495264.f_58088711.f_77334082.m_31350030() + 100;
      C_12356698 slotAtPosition = this.m_06972709(mouseX, mouseY);
      long systemTime = Minecraft.m_55160953();
      this.f_04987612 = this.f_75131796 == slotAtPosition && systemTime - this.f_24358209 < 250L && this.f_49007750 == mouseButton;
      this.f_27432273 = false;
      if (mouseButton == 0 || mouseButton == 1 || flag) {
         int guiLeft2 = this.f_86721753;
         int guiTop2 = this.f_86953664;
         boolean flag2 = mouseX < guiLeft2 || mouseY < guiTop2 || mouseX >= guiLeft2 + this.f_99871233 || mouseY >= guiTop2 + this.f_73003637;
         int n = -1;
         if (slotAtPosition != null) {
            n = slotAtPosition.f_00184299;
         }

         if (flag2) {
            n = -999;
         }

         if (super.f_78495264.f_58088711.f_62081473 && flag2 && super.f_78495264.f_28396371.f_29439708.m_54140007() == null) {
            C_85740840 screen = (C_85740840)null;
            super.f_78495264.m_52715402(screen);
            return;
         }

         if (n != -1) {
            if (super.f_78495264.f_58088711.f_62081473) {
               if (slotAtPosition != null && slotAtPosition.m_66326040()) {
                  this.f_37902548 = slotAtPosition;
                  this.f_64241824 = null;
                  this.f_83929846 = mouseButton == 1;
               } else {
                  this.f_37902548 = null;
               }
            } else if (!this.f_68881372) {
               if (super.f_78495264.f_28396371.f_29439708.m_54140007() == null) {
                  if (mouseButton == super.f_78495264.f_58088711.f_77334082.m_31350030() + 100) {
                     this.m_70125770(slotAtPosition, n, mouseButton, 3);
                  } else {
                     boolean flag3 = n != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54) || this.forceShiftClick);
                     byte b = 0;
                     if (flag3) {
                        this.f_27946952 = slotAtPosition != null && slotAtPosition.m_66326040() ? slotAtPosition.m_96527510() : null;
                        b = 1;
                     } else if (n == -999) {
                        b = 4;
                     }

                     this.m_70125770(slotAtPosition, n, mouseButton, b);
                  }

                  this.f_27432273 = true;
               } else {
                  this.f_68881372 = true;
                  this.f_01002396 = mouseButton;
                  this.f_47258017.clear();
                  if (mouseButton == 0) {
                     this.f_76901276 = 0;
                  } else if (mouseButton == 1) {
                     this.f_76901276 = 1;
                  } else if (mouseButton == super.f_78495264.f_58088711.f_77334082.m_31350030() + 100) {
                     this.f_76901276 = 2;
                  }
               }
            }
         }
      }

      this.f_75131796 = slotAtPosition;
      this.f_24358209 = systemTime;
      this.f_49007750 = mouseButton;
      this.forceShiftClick = false;
      this.m_52675179(mouseButton - 100);
   }

   @Inject(method = "m_23755539(III)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mouseClicked$0(int n, int n2, int n3, CallbackInfo ci) {
      try {
         this.augustus$patch$InventoryMenuScreen$mouseClicked(n, n2, n3);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }

   public void augustus$patch$InventoryMenuScreen$keyPressed(char typedChar, int keyCode) throws IOException {
      if (keyCode == 1 || keyCode == super.f_78495264.f_58088711.f_09184409.m_31350030()) {
         super.f_78495264.f_28396371.m_13107648();
      }

      if (!ClientManagers.moduleManager.invManager.isToggled() || !ClientManagers.moduleManager.invManager.isBlockingGuiInput()) {
         this.m_52675179(keyCode);
         if (this.f_71971935 != null && this.f_71971935.m_66326040()) {
            if (keyCode == super.f_78495264.f_58088711.f_77334082.m_31350030()) {
               this.m_70125770(this.f_71971935, this.f_71971935.f_00184299, 0, 3);
            } else if (keyCode == super.f_78495264.f_58088711.f_53542110.m_31350030()) {
               this.m_70125770(this.f_71971935, this.f_71971935.f_00184299, C_87711245.m_74343108() ? 1 : 0, 4);
            }
         }
      }
   }

   @Inject(method = "m_29116903(CI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$keyPressed$1(char c, int n, CallbackInfo ci) {
      try {
         this.augustus$patch$InventoryMenuScreen$keyPressed(c, n);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }

   public void augustus$patch$InventoryMenuScreen$render(int mouseX, int mouseY, float partialTicks) {
      this.m_34695786();
      int guiLeft2 = this.f_86721753;
      int guiTop2 = this.f_86953664;
      this.m_98661498(partialTicks, mouseX, mouseY);
      C_37925375.m_73776498();
      C_14999373.m_94129982();
      C_37925375.m_04437956();
      C_37925375.m_21251773();
      super.m_93956703(mouseX, mouseY, partialTicks);
      C_14999373.m_28358909();
      C_37925375.m_55305366();
      C_37925375.m_36201038(guiLeft2, guiTop2, 0.0F);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_64123799();
      this.f_71971935 = null;
      C_16155876.m_37892106(C_16155876.f_37399854, 240.0F, 240.0F);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);

      for (int i = 0; i < this.f_76651046.f_84566804.size(); i++) {
         C_12356698 slot = (C_12356698)this.f_76651046.f_84566804.get(i);
         this.m_79711246(slot);
         if (this.m_42710124(slot, mouseX, mouseY) && slot.m_15897130()
            || ClientManagers.moduleManager.chestStealer.isToggled()
               && ClientManagers.moduleManager.chestStealer.visualize.getValue()
               && ClientManagers.moduleManager.chestStealer.getNextTargetSlot() == i
            || ClientManagers.moduleManager.stealer.isToggled()
               && ClientManagers.moduleManager.stealer.visualize.getValue()
               && ClientManagers.moduleManager.stealer.getNextTargetSlot() == slot
            || ClientManagers.moduleManager.invManager.isToggled()
               && ClientManagers.moduleManager.invManager.visualize.getValue()
               && ClientManagers.moduleManager.invManager.getNextTargetSlot() == i) {
            this.f_71971935 = slot;
            C_37925375.m_04437956();
            C_37925375.m_21251773();
            int xDisplayPosition = slot.f_95205544;
            int yDisplayPosition = slot.f_40293340;
            C_37925375.m_61633217(true, true, true, false);
            this.m_58083806(xDisplayPosition, yDisplayPosition, xDisplayPosition + 16, yDisplayPosition + 16, -2130706433, -2130706433);
            C_37925375.m_61633217(true, true, true, true);
            C_37925375.m_58735801();
            C_37925375.m_62426402();
         }
      }

      C_14999373.m_94129982();
      this.m_22745008(mouseX, mouseY);
      C_14999373.m_28358909();
      C_87542771 inventory = super.f_78495264.f_28396371.f_29439708;
      C_88708284 stack = this.f_64241824 == null ? inventory.m_54140007() : this.f_64241824;
      if (stack != null) {
         int n = this.f_64241824 == null ? 8 : 16;
         String str = null;
         if (this.f_64241824 != null && this.f_83929846) {
            stack = stack.m_73216943();
            stack.f_60602012 = C_45510667.m_16134950(stack.f_60602012 / 2.0F);
         } else if (this.f_68881372 && this.f_47258017.size() > 1) {
            stack = stack.m_73216943();
            stack.f_60602012 = this.f_52253396;
            if (stack.f_60602012 == 0) {
               str = "" + C_49122968.f_33915063 + "0";
            }
         }

         this.m_49263567(stack, mouseX - guiLeft2 - 8, mouseY - guiTop2 - n, str);
      }

      if (this.f_30100487 != null) {
         float f = (float)(Minecraft.m_55160953() - this.f_33698465) / 100.0F;
         if (f >= 1.0F) {
            f = 1.0F;
            this.f_30100487 = null;
         }

         int n2 = this.f_79955659.f_95205544 - this.f_57901744;
         int n3 = this.f_79955659.f_40293340 - this.f_07671930;
         int n4 = this.f_57901744 + (int)(n2 * f);
         int n5 = this.f_07671930 + (int)(n3 * f);
         this.m_49263567(this.f_30100487, n4, n5, (String)null);
      }

      C_37925375.m_23590488();
      if (inventory.m_54140007() == null && this.f_71971935 != null && this.f_71971935.m_66326040()) {
         this.m_71793591(this.f_71971935.m_96527510(), mouseX, mouseY);
      }

      C_37925375.m_58735801();
      C_37925375.m_62426402();
      C_14999373.m_00064778();
   }

   @Inject(method = "m_93956703(IIF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$2(int n, int n2, float f, CallbackInfo ci) {
      this.augustus$patch$InventoryMenuScreen$render(n, n2, f);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_46053237;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_46053237 value, CallbackInfo ci) {
      this.forceShiftClick = false;
   }
}
