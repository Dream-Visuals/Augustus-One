package net.augustus.cosmetics.render;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.augustus.Augustus;
import net.augustus.cosmetics.CosmeticCategory;
import net.augustus.cosmetics.CosmeticMathHelper;
import net.augustus.cosmetics.CosmeticRenderState;
import net.augustus.cosmetics.CosmeticsConfig;
import net.augustus.cosmetics.MoreCosmeticsCore;
import net.augustus.cosmetics.model.AbstractCosmeticPart;
import net.augustus.cosmetics.model.AnimatedCosmeticPart;
import net.augustus.cosmetics.model.CosmeticAnimationTrigger;
import net.augustus.cosmetics.model.CosmeticAxis;
import net.augustus.cosmetics.model.CosmeticBodyPart;
import net.augustus.cosmetics.model.CosmeticEffect;
import net.augustus.cosmetics.model.CosmeticEffectType;
import net.augustus.cosmetics.model.CosmeticItemModel;
import net.augustus.cosmetics.model.CosmeticModel;
import net.augustus.cosmetics.model.CosmeticTextureModel;
import net.labymod.ModelData;
import net.labymod.SettingOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_19880201;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_86719536;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94760802;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_83604618.C_68196853;

public class PlayerCosmeticRenderer extends AbstractCosmeticRenderer {
   public static final HashMap MODEL_TEXTURES = new HashMap();
   public static final float MODEL_SCALE = 0.0625F;
   public static final SettingOverlay DEFAULT_OVERLAY = new SettingOverlay();
   private CosmeticTextureManager cosmeticTextureManager = CosmeticTextureManager.getInstance();
   private C_19880201 vanillaCapeLayer;
   public static final HashMap ITEM_STACK_CACHE = new HashMap();
   private boolean cloaksInitialized;
   private GeoModelRenderer geoModelRenderer;
   public static final MatrixTransformBridge MATRIX_BRIDGE = GlMatrixTransformBridge.getInstance();
   private CosmeticTextureManager cloakTextureManager = new CosmeticTextureManager("mcloaks");
   private long lastRenderTime;
   private CloakRenderer cloakRenderer = new CloakRenderer();

   @Override
   public void registerRenderLayers() {
      Map<String, Object> map = null;

      try {
         map = Minecraft.m_20213497().m_64046137().getSkinMap();

         for (String str : map.keySet()) {
            C_34859172 renderPlayer = (C_34859172)map.get(str);
            List layerRenderers = renderPlayer.getLayerRenderers();
            layerRenderers.add(0, new CosmeticLayerRenderer(renderPlayer, this, str.equals("slim")));
            int n = -1;

            for (int i = 0; i < layerRenderers.size(); i++) {
               if ((C_19880201)layerRenderers.get(i) instanceof C_86719536) {
                  n = i;
               }
            }

            if (n != -1) {
               this.vanillaCapeLayer = (C_19880201)layerRenderers.remove(n);
            }

            this.playerRenderLayers.put(str, layerRenderers);
         }
      } catch (Throwable e) {
         MoreCosmeticsCore.logError(e);
      }
   }

   public float renderCosmetics(C_23527099 clientPlayer, float f, float f2, float f3, C_06682593 modelPlayer, boolean flag, float f4) {
      CosmeticRenderState.ageInTicks = f3;
      CosmeticRenderState.partialTicks = f4;
      if (!clientPlayer.m_69151229() && !clientPlayer.m_92789396(Minecraft.m_20213497().f_28396371)) {
         if (this.vanillaCapeLayer != null) {
            this.vanillaCapeLayer.m_90564419(clientPlayer, f, f2, f4, f3, 0.0F, 0.0F, 0.0625F);
         }

         float f5 = 0.0F;
         Augustus.getInstance().getModuleManager().cosmetics.applyPlayerCosmetics(clientPlayer);
         if (clientPlayer.hasCosmetics()) {
            if (clientPlayer != Minecraft.m_20213497().f_28396371 && Augustus.getInstance().getModuleManager().cosmetics.hideCosmeticsOfOtherUsers.getValue()) {
               return 0.0F;
            }

            try {
               double d = clientPlayer.f_99890177
                  + (clientPlayer.f_22466577 - clientPlayer.f_99890177) * f4
                  - (clientPlayer.f_59999765 + (clientPlayer.f_78826675 - clientPlayer.f_59999765) * f4);
               double d2 = clientPlayer.f_62909408
                  + (clientPlayer.f_60272612 - clientPlayer.f_62909408) * f4
                  - (clientPlayer.f_90348373 + (clientPlayer.f_31030949 - clientPlayer.f_90348373) * f4);
               double d3 = clientPlayer.f_49011524
                  + (clientPlayer.f_22361063 - clientPlayer.f_49011524) * f4
                  - (clientPlayer.f_88346412 + (clientPlayer.f_97691941 - clientPlayer.f_88346412) * f4);
               float f6 = clientPlayer.f_14416847 + (clientPlayer.f_21972499 - clientPlayer.f_14416847) * f4;
               double d4 = CosmeticMathHelper.sin(f6 * (float) Math.PI / 180.0F);
               double d5 = -CosmeticMathHelper.cos(f6 * (float) Math.PI / 180.0F);
               float f7 = (float)d2 * 10.0F;
               f7 = CosmeticMathHelper.clampFloat(f7, -6.0F, 32.0F);
               float f8 = (float)(d * d4 + d3 * d5) * 100.0F;
               float f9 = CosmeticMathHelper.clampFloat(f8, 0.0F, 180.0F);
               float f10 = CosmeticMathHelper.clampFloat(f8, -180.0F, 0.0F);
               MATRIX_BRIDGE.push();
               if (clientPlayer.m_40164672()) {
                  float f11 = 0.0F;
                  float f12 = 0.2F;
                  float f13 = 0.0F;
                  MATRIX_BRIDGE.translate(f13, f12, f11);
               }

               for (Integer num : clientPlayer.getCosmetics().keySet()) {
                  ModelData modelData = (ModelData)clientPlayer.getCosmetics().get(num);
                  if (modelData != null && modelData.isActive()) {
                     CosmeticModel cosmeticModel = (CosmeticModel)this.modelLoader.getModelsById().get(num);
                     if (cosmeticModel != null) {
                        if (CosmeticsConfig.getInstance().hideWithArmor) {
                           int armorSlot = cosmeticModel.getBodyPart().getArmorSlot();
                           if (armorSlot != -1 && clientPlayer.m_37372558(armorSlot) != null) {
                              continue;
                           }
                        }

                        float height = cosmeticModel.getHeight();
                        if (cosmeticModel.getBodyPart() == CosmeticBodyPart.HEAD || cosmeticModel.getBodyPart() == CosmeticBodyPart.ABOVE_HEAD) {
                           height += modelData.y;
                        }

                        if (f5 < height) {
                           f5 = height;
                        }

                        this.renderCosmeticModel(clientPlayer, cosmeticModel, modelData, f, f2, f3, f9, f10, f7, modelPlayer, flag);
                     }
                  }
               }

               MATRIX_BRIDGE.pop();
            } catch (Throwable e) {
               MoreCosmeticsCore.logError(e);
            }
         }

         return f5;
      } else {
         return 0.0F;
      }
   }

   public void renderTextureOverlays(List<CosmeticTextureModel> list, ModelData modelData, C_06682593 modelPlayer, float f, float f2, float f3, float f4, String str, boolean flag) {
      C_37925375.m_55656894(770, 771, 1, 0);
      C_37925375.m_94088189();

      for (CosmeticTextureModel cosmeticTextureModel : list) {
         if (flag != cosmeticTextureModel.isBoundToSubModel()) {
            SettingOverlay settingOverlay = modelData.texture != null && modelData.texture.length > cosmeticTextureModel.getIndex()
               ? modelData.texture[cosmeticTextureModel.getIndex()]
               : DEFAULT_OVERLAY;
            if (settingOverlay.visible) {
               String str2 = settingOverlay.url == null ? cosmeticTextureModel.getUrl() : settingOverlay.url;
               if (str2 != null && str2.length() >= 3) {
                  String str3 = str2 + str + cosmeticTextureModel.getIndex();
                  CosmeticBufferedTexture orLoadTexture = this.cosmeticTextureManager.getOrLoadTexture(str3, str2, cosmeticTextureModel.getMaskImage());
                  if (orLoadTexture != null) {
                     MATRIX_BRIDGE.push();
                     MatrixTransformBridge matrixTransformBridge = MATRIX_BRIDGE;
                     float f5 = this.applyBodyPartTransform(cosmeticTextureModel, modelPlayer, true, matrixTransformBridge);
                     MatrixTransformBridge matrixTransformBridge2 = MATRIX_BRIDGE;
                     this.applyPartTransform(cosmeticTextureModel, f5, settingOverlay, matrixTransformBridge2);
                     MatrixTransformBridge matrixTransformBridge3 = MATRIX_BRIDGE;
                     this.applyEffects(cosmeticTextureModel, f, f2, f3, f4, settingOverlay, matrixTransformBridge3);
                     Minecraft.m_20213497().m_65924382().m_69671809(orLoadTexture.getTextureLocation());
                     float f6 = -0.5F;
                     float f7 = -0.5F;
                     float f8 = -0.5F;
                     MATRIX_BRIDGE.scale(f8, f7, f6);
                     int n = settingOverlay.color == 0 ? cosmeticTextureModel.getColor() : settingOverlay.color;
                     CosmeticOverlayDrawer.drawScaledOverlay(
                        -0.5F, -0.5F, 256.0F, 256.0F, orLoadTexture.getAspectRatio(), 1.0F, cosmeticTextureModel.getOpacity(), n
                     );
                     MATRIX_BRIDGE.pop();
                  }
               }
            }
         }
      }

      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_72824863();
   }

   public void renderCosmeticModel(
      C_23527099 clientPlayer,
      CosmeticModel cosmeticModel,
      ModelData modelData,
      float f,
      float f2,
      float f3,
      float f4,
      float f5,
      float f6,
      C_06682593 modelPlayer,
      boolean flag
   ) {
      C_37925375.m_65692258();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      MATRIX_BRIDGE.push();
      MatrixTransformBridge matrixTransformBridge = MATRIX_BRIDGE;
      float f7 = this.applyBodyPartTransform(cosmeticModel, modelPlayer, false, matrixTransformBridge);
      float f8 = 180.0F;
      MATRIX_BRIDGE.rotateZ(f8);
      if (modelPlayer != null) {
         MatrixTransformBridge matrixTransformBridge2 = MATRIX_BRIDGE;
         this.applyPartTransform(cosmeticModel, f7, modelData, matrixTransformBridge2);
      }

      if (modelData.resize) {
         MatrixTransformBridge matrixTransformBridge3 = MATRIX_BRIDGE;
         float f9;
         float f10 = f9 = cosmeticModel.getResizeFactor();
         matrixTransformBridge3.scale(cosmeticModel.getResizeFactor(), f10, f9);
      }

      float[] adjustment = cosmeticModel.getAdjustment();
      if (!flag && adjustment != null && adjustment.length > 5) {
         float f11 = 0.0F;
         if (cosmeticModel.getCategoryId() == CosmeticCategory.SHIELD.getId() && clientPlayer.m_37372558(2) != null) {
            f11 = 0.05F;
         }

         float f12 = adjustment[0];
         float f13 = adjustment[1];
         float f14 = adjustment[2] + f11;
         MATRIX_BRIDGE.scale(f12, f13, f14);
         f13 = adjustment[3];
         float f17 = adjustment[4];
         float f18 = adjustment[5] - f11;
         MATRIX_BRIDGE.translate(f13, f17, f18);
      }

      MatrixTransformBridge matrixTransformBridge4 = MATRIX_BRIDGE;
      this.applyEffects(cosmeticModel, f3, f4, f5, f6, modelData, matrixTransformBridge4);
      if (cosmeticModel.hasTextureModels()) {
         this.renderTextureOverlays(cosmeticModel.getTextureModels(), modelData, modelPlayer, f3, f4, f5, f6, cosmeticModel.getName(), true);
      }

      if (cosmeticModel.hasItemModels() && clientPlayer != null) {
         this.renderItemModels(clientPlayer, cosmeticModel, modelData, modelPlayer, f3, f4, f5, f6);
      }

      Minecraft minecraft = Minecraft.m_20213497();
      String textureName = cosmeticModel.getTextureName();
      if (textureName != null) {
         C_22168528 location = (C_22168528)MODEL_TEXTURES.get(textureName);
         if (location == null) {
            MODEL_TEXTURES.put(textureName, location = new C_22168528("morecosmetics/" + textureName));
         }

         minecraft.m_65924382().m_69671809(location);
      }

      MATRIX_BRIDGE.push();
      if (cosmeticModel.hasAnimation()) {
         if (cosmeticModel.getAnimatable().hasDefaultAnimation()) {
            CosmeticAnimationTrigger idle = CosmeticAnimationTrigger.IDLE;
            if (clientPlayer.f_09368719 - clientPlayer.f_78826675 != 0.0 || clientPlayer.f_84066837 - clientPlayer.f_97691941 != 0.0) {
               idle = CosmeticAnimationTrigger.MOVING;
            }

            if (clientPlayer.m_40164672()) {
               idle = CosmeticAnimationTrigger.SNEAKING;
            }

            cosmeticModel.getAnimatable().setTriggerAnimation(idle);
         }

         this.geoModelRenderer.updateAnimation(cosmeticModel.getId(), cosmeticModel.getAnimatable(), CosmeticRenderState.partialTicks);
      }

      C_37925375.m_94088189();
      C_37925375.m_55656894(770, 771, 1, 0);
      this.geoModelRenderer.renderModel(cosmeticModel, this, cosmeticModel.getSubModels(), modelData, modelPlayer, f3, f4, f5, f6);
      C_37925375.m_72824863();
      MATRIX_BRIDGE.pop();
      MATRIX_BRIDGE.pop();
   }

   public PlayerCosmeticRenderer() {
      this.geoModelRenderer = new GeoModelRenderer();
   }

   private void transformToModelPart(C_94760802 modelRenderer, boolean flag, MatrixTransformBridge matrixTransformBridge) {
      if (flag) {
         matrixTransformBridge.rotateZ(180.0F);
      }

      float f2 = modelRenderer.f_79022849 * 0.0625F;
      matrixTransformBridge.translate(f2, modelRenderer.f_84162593 * 0.0625F, modelRenderer.f_99846060 * 0.0625F);
      float f7 = modelRenderer.f_15806199 * (180.0F / (float)Math.PI);
      f2 = modelRenderer.f_79014262 * (180.0F / (float)Math.PI);
      matrixTransformBridge.rotate(f7, f2, modelRenderer.f_52640217 * (180.0F / (float)Math.PI));
      if (flag) {
         matrixTransformBridge.rotateZ(180.0F);
      }
   }

   public void applyEffects(
      AnimatedCosmeticPart animatedCosmeticPart,
      float f,
      float f2,
      float f3,
      float f4,
      SettingOverlay settingOverlay,
      MatrixTransformBridge matrixTransformBridge
   ) {
      if (animatedCosmeticPart.hasEffects() && settingOverlay.animation) {
         for (CosmeticEffectType cosmeticEffectType : animatedCosmeticPart.getEffects().keySet()) {
            CosmeticEffect cosmeticEffect = (CosmeticEffect)animatedCosmeticPart.getEffects().get(cosmeticEffectType);
            CosmeticAxis axis = cosmeticEffect.getAxis();
            float f5 = cosmeticEffect.getMultiplier() * settingOverlay.mulitply;
            switch (cosmeticEffectType) {
               case BOUNCE:
                  float f6 = f5 * CosmeticMathHelper.cos(f / 10.0F) / 20.0F;
                  matrixTransformBridge.translate(axis.x * f6, axis.y * f6, axis.z * f6);
                  break;
               case ROTATE:
                  float f12 = f5 * f;
                  matrixTransformBridge.rotate(axis.x * f12, axis.y * f12, axis.z * f12);
                  break;
               case FORWARD:
                  float f18 = f5 * (f2 / 3.0F);
                  matrixTransformBridge.rotate(axis.x * f18, axis.y * f18, axis.z * f18);
                  break;
               case BACKWARD:
                  float f24 = f5 * (f3 / 3.0F);
                  matrixTransformBridge.rotate(axis.x * f24, axis.y * f24, axis.z * f24);
                  break;
               case RESIZE:
                  float f30 = 1.0F + f5 * CosmeticMathHelper.cos(f / 10.0F) / 20.0F;
                  matrixTransformBridge.scale(f30, f30, f30);
               case MOTION:
            }
         }
      }
   }

   public float applyBodyPartTransform(AbstractCosmeticPart cosmeticPart, C_06682593 modelPlayer, boolean flag, MatrixTransformBridge matrixTransformBridge) {
      float f = 0.0F;
      if (modelPlayer != null) {
         switch (cosmeticPart.getBodyPart()) {
            case FREE:
            default:
               break;
            case BODY:
               this.transformToModelPart(modelPlayer.f_07735729, flag, matrixTransformBridge);
               f = -0.3F;
               break;
            case HEAD:
               this.transformToModelPart(modelPlayer.f_82157217, flag, matrixTransformBridge);
               f = 0.5F;
               break;
            case ABOVE_HEAD:
               f = 0.75F;
               break;
            case RIGHT_ARM:
               this.transformToModelPart(modelPlayer.f_05228680, flag, matrixTransformBridge);
               f = -0.25F;
               break;
            case LEFT_ARM:
               this.transformToModelPart(modelPlayer.f_24290848, flag, matrixTransformBridge);
               f = -0.25F;
               break;
            case RIGHT_LEG:
               this.transformToModelPart(modelPlayer.f_61082756, flag, matrixTransformBridge);
               f = -0.35F;
               break;
            case LEFT_LEG:
               this.transformToModelPart(modelPlayer.f_06162269, flag, matrixTransformBridge);
               f = -0.35F;
         }
      }

      return f;
   }

   private void renderItemModels(
      C_23527099 clientPlayer, CosmeticModel cosmeticModel, ModelData modelData, C_06682593 modelPlayer, float f, float f2, float f3, float f4
   ) {
      for (int i = 0; i < cosmeticModel.getItemModels().size(); i++) {
         CosmeticItemModel cosmeticItemModel = (CosmeticItemModel)cosmeticModel.getItemModels().get(i);
         SettingOverlay settingOverlay = modelData.item != null && modelData.item.length > i ? modelData.item[i] : DEFAULT_OVERLAY;
         if (settingOverlay.visible) {
            int n = settingOverlay.id == 0 ? cosmeticItemModel.getItemId() : settingOverlay.id;
            C_88708284 stack = (C_88708284)ITEM_STACK_CACHE.get(n);
            if (stack == null && !ITEM_STACK_CACHE.containsKey(cosmeticItemModel.getItemId())) {
               ITEM_STACK_CACHE.put(cosmeticItemModel.getItemId(), stack = new C_88708284(C_98888256.m_06629599(cosmeticItemModel.getItemId())));
            }

            if (stack != null) {
               MATRIX_BRIDGE.push();
               MatrixTransformBridge matrixTransformBridge = MATRIX_BRIDGE;
               float f5 = this.applyBodyPartTransform(cosmeticItemModel, modelPlayer, true, matrixTransformBridge);
               MatrixTransformBridge matrixTransformBridge2 = MATRIX_BRIDGE;
               this.applyPartTransform(cosmeticItemModel, f5, settingOverlay, matrixTransformBridge2);
               MatrixTransformBridge matrixTransformBridge3 = MATRIX_BRIDGE;
               this.applyEffects(cosmeticItemModel, f, f2, f3, f4, settingOverlay, matrixTransformBridge3);
               float f6 = 0.5F;
               float f7 = 0.5F;
               float f8 = 0.5F;
               MATRIX_BRIDGE.scale(f8, f7, f6);
               Minecraft.m_20213497().m_52934152().m_36303312(clientPlayer, stack, C_68196853.f_22946740);
               MATRIX_BRIDGE.pop();
            }
         }
      }
   }

   public void applyPartTransform(AbstractCosmeticPart cosmeticPart, float f, SettingOverlay settingOverlay, MatrixTransformBridge matrixTransformBridge) {
      matrixTransformBridge.translate(
         cosmeticPart.getOffsetX() + settingOverlay.x, cosmeticPart.getOffsetY() + f + settingOverlay.y, cosmeticPart.getOffsetZ() + settingOverlay.z
      );
      matrixTransformBridge.rotateY(cosmeticPart.getYaw() + settingOverlay.yaw);
      matrixTransformBridge.rotateX(cosmeticPart.getPitch() + settingOverlay.pitch);
      matrixTransformBridge.rotateZ(cosmeticPart.getRoll() + settingOverlay.roll);
      float f11 = cosmeticPart.getScale() * settingOverlay.scale;
      float f12;
      matrixTransformBridge.scale(f11, f12 = cosmeticPart.getScale() * settingOverlay.scale, f12);
   }

   private boolean setPlayerCapeTexture(UUID uuid, C_22168528 location) {
      try {
         Minecraft.m_20213497().m_55181026().m_00890679(uuid).setLocationCape(location);
         return true;
      } catch (Exception e) {
         MoreCosmeticsCore.logError(e);
         return false;
      }
   }
}
