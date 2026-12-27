package net.augustus.cosmetics.model;

import net.labymod.ModelProperties;

public interface GeoModelBuilder {
   GeoBone constructBone(RawBoneGroup var1, ModelProperties var2, GeoBone var3);

   GeoModel constructGeoModel(RawGeometryTree var1);
}
