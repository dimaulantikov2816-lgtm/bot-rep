package dev.aquavisuals.catalog;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record TextureVariant(
   String id,
   String category,
   String nameRu,
   String nameEn,
   String badge,
   String style,
   String preview,
   Map<String, String> overrides,
   String skyTexture,
   String mainTexture,
   int[] mainSize,
   List<TextureVariant.FaceTexture> faces
) {
   public TextureVariant(
      String id,
      String category,
      String nameRu,
      String nameEn,
      String badge,
      String style,
      String preview,
      Map<String, String> overrides,
      String skyTexture,
      String mainTexture,
      int[] mainSize,
      List<TextureVariant.FaceTexture> faces
   ) {
      overrides = overrides == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap(overrides));
      faces = faces == null ? null : List.copyOf(faces);
      this.id = id;
      this.category = category;
      this.nameRu = nameRu;
      this.nameEn = nameEn;
      this.badge = badge;
      this.style = style;
      this.preview = preview;
      this.overrides = overrides;
      this.skyTexture = skyTexture;
      this.mainTexture = mainTexture;
      this.mainSize = mainSize;
      this.faces = faces;
   }

   public boolean hasFaces() {
      return this.faces != null && this.faces.size() == 6;
   }

   public String displayName(boolean var1) {
      return var1 ? this.nameRu : this.nameEn;
   }

   public boolean hasOverrides() {
      return !this.overrides.isEmpty();
   }

   public record FaceTexture(String path, float u, float v, float w, float h, int texW, int texH) {
   }
}
