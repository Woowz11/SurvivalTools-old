package net.minecraft.resources;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.lang.reflect.Type;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.ResourceLocationException;
import net.minecraft.network.chat.Component;
import net.minecraft.util.GsonHelper;
import org.apache.commons.lang3.StringUtils;

public class ResourceLocation implements Comparable<ResourceLocation> {
   public static final String DEFAULT_NAMESPACE = "minecraft";
   public static final char NAMESPACE_SEPARATOR = ':';

   public static final Codec<ResourceLocation> CODEC = Codec.STRING.comapFlatMap(ResourceLocation::read, ResourceLocation::toString).stable();
   private static final SimpleCommandExceptionType ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("argument.id.invalid"));

   private final String namespace;
   private final String path;

   protected ResourceLocation(String Namespace, String Path, @Nullable ResourceLocation.Dummy ResDummy) {
      this.namespace = Namespace;
      this.path = Path;
   }

   public ResourceLocation(String Namespace, String Path) { this(assertValidNamespace(Namespace, Path), assertValidPath(Namespace, Path), (ResourceLocation.Dummy)null); }

   private ResourceLocation(String[] NamespaceAndPath) { this(NamespaceAndPath[0], NamespaceAndPath[1]); }

   public ResourceLocation(String NamespaceAndPath) { this(decompose(NamespaceAndPath, NAMESPACE_SEPARATOR)); }

   public static ResourceLocation of(String NamespaceAndPath, char Separator) { return new ResourceLocation(decompose(NamespaceAndPath, Separator)); }

   @Nullable
   public static ResourceLocation tryParse(String Res) {
      try {
         return new ResourceLocation(Res);
      } catch (ResourceLocationException resourcelocationexception) {
         return null;
      }
   }

   @Nullable
   public static ResourceLocation tryBuild(String Namespace, String Path) {
      try {
         return new ResourceLocation(Namespace, Path);
      } catch (ResourceLocationException resourcelocationexception) {
         return null;
      }
   }

   protected static String[] decompose(String NamespaceAndPath, char Separator) {
      String[] astring = new String[]{DEFAULT_NAMESPACE, NamespaceAndPath};
      int i = NamespaceAndPath.indexOf(Separator);
      if (i >= 0) {
         astring[1] = NamespaceAndPath.substring(i + 1);
         if (i >= 1) {
            astring[0] = NamespaceAndPath.substring(0, i);
         }
      }

      return astring;
   }

   public static DataResult<ResourceLocation> read(String NamespaceAndPath) {
      try {
         return DataResult.success(new ResourceLocation(NamespaceAndPath));
      } catch (ResourceLocationException resourcelocationexception) {
         return DataResult.error(() -> {
            return "Неверный путь до ресурса: " + NamespaceAndPath + " " + resourcelocationexception.getMessage();
         });
      }
   }

   public String getPath() { return this.path; }

   public String getNamespace() { return this.namespace; }

   public ResourceLocation withPath(String p_251088_) {
      return new ResourceLocation(this.namespace, assertValidPath(this.namespace, p_251088_), (ResourceLocation.Dummy)null);
   }

   public ResourceLocation withPath(UnaryOperator<String> p_250342_) {
      return this.withPath(p_250342_.apply(this.path));
   }

   public ResourceLocation withPrefix(String Prefix) { return this.withPath(Prefix + this.path); }

   public ResourceLocation withSuffix(String Suffix) { return this.withPath(this.path + Suffix); }

   public String toString() { return this.namespace + NAMESPACE_SEPARATOR + this.path; }

   public boolean equals(Object Res) {
      if (this == Res) {
         return true;
      } else if (!(Res instanceof ResourceLocation)) {
         return false;
      } else {
         ResourceLocation resourcelocation = (ResourceLocation)Res;
         return this.namespace.equals(resourcelocation.namespace) && this.path.equals(resourcelocation.path);
      }
   }

   public int hashCode() { return 31 * this.namespace.hashCode() + this.path.hashCode(); }

   public int compareTo(ResourceLocation Res) {
      int i = this.path.compareTo(Res.path);
      if (i == 0) { i = this.namespace.compareTo(Res.namespace); }
      return i;
   }

   public String toDebugFileName() { return this.toString().replace('/', '_').replace(':', '_'); }

   public String toLanguageKey() { return this.namespace + "." + this.path; }

   public String toShortLanguageKey() { return this.namespace.equals(DEFAULT_NAMESPACE) ? this.path : this.toLanguageKey(); }

   public String toLanguageKey(String p_214297_) { return p_214297_ + "." + this.toLanguageKey(); }

   public String toLanguageKey(String p_270871_, String p_270199_) { return p_270871_ + "." + this.toLanguageKey() + "." + p_270199_; }

   public static ResourceLocation read(StringReader p_135819_) throws CommandSyntaxException {
      int i = p_135819_.getCursor();

      while(p_135819_.canRead() && isAllowedInResourceLocation(p_135819_.peek())) {
         p_135819_.skip();
      }

      String s = p_135819_.getString().substring(i, p_135819_.getCursor());

      try {
         return new ResourceLocation(s);
      } catch (ResourceLocationException resourcelocationexception) {
         p_135819_.setCursor(i);
         throw ERROR_INVALID.createWithContext(p_135819_);
      }
   }

   public static boolean isAllowedInResourceLocation(char c) {
      return  c >= '0' && c <= '9' ||
              c >= 'a' && c <= 'z' ||
              c == '_' || c == ':' ||
              c == '/' || c == '.' ||
              c == '-';
   }

   public static boolean isValidPath(String path) {
      for(int i = 0; i < path.length(); ++i) {
         if (!validPathChar(path.charAt(i))) {
            return false;
         }
      }

      return true;
   }

   public static boolean isValidNamespace(String Namespace) {
      for(int i = 0; i < Namespace.length(); ++i) {
         if (!validNamespaceChar(Namespace.charAt(i))) {
            return false;
         }
      }

      return true;
   }

   private static String assertValidNamespace(String p_250769_, String p_249616_) {
      if (!isValidNamespace(p_250769_)) {
         throw new ResourceLocationException("Non [a-z0-9_.-] character in namespace of location: " + p_250769_ + ":" + p_249616_);
      } else {
         return p_250769_;
      }
   }

   public static boolean validPathChar(char c) {
      return  c == '_' ||
              c == '-' ||
              c >= 'a' && c <= 'z' ||
              c >= '0' && c <= '9' ||
              c == '/' || c == '.';
   }

   private static boolean validNamespaceChar(char c) {
      return  c == '_' ||
              c == '-' ||
              c >= 'a' && c <= 'z' ||
              c >= '0' && c <= '9' ||
              c == '.';
   }

   public static boolean isValidResourceLocation(String ResLoc) {
      String[] astring = decompose(ResLoc, ':');
      return isValidNamespace(StringUtils.isEmpty(astring[0]) ? DEFAULT_NAMESPACE : astring[0]) && isValidPath(astring[1]);
   }

   private static String assertValidPath(String p_251418_, String p_248828_) {
      if (!isValidPath(p_248828_)) {
         throw new ResourceLocationException("Non [a-z0-9/._-] character in path of location: " + p_251418_ + ":" + p_248828_);
      } else {
         return p_248828_;
      }
   }

   protected interface Dummy {}

   public static class Serializer implements JsonDeserializer<ResourceLocation>, JsonSerializer<ResourceLocation> {
      public ResourceLocation deserialize(JsonElement p_135851_, Type p_135852_, JsonDeserializationContext p_135853_) throws JsonParseException {
         return new ResourceLocation(GsonHelper.convertToString(p_135851_, "location"));
      }

      public JsonElement serialize(ResourceLocation p_135855_, Type p_135856_, JsonSerializationContext p_135857_) {
         return new JsonPrimitive(p_135855_.toString());
      }
   }
}