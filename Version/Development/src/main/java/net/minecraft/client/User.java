package net.minecraft.client;

import com.mojang.util.UndashedUuid;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class User {
   private final String name;
   private final UUID uuid;
   private final String accessToken;
   private final Optional<String> xuid;
   private final Optional<String> clientId;
   private final User.Type type;

   public User(String Username, UUID UUID_, String AcessToken, Optional<String> XUID, Optional<String> ClientID, User.Type UserType) {
      this.name = Username;
      this.uuid = UUID_;
      this.accessToken = AcessToken;
      this.xuid = XUID;
      this.clientId = ClientID;
      this.type = UserType;
   }

   public String getSessionId()          { return "token:" + this.accessToken + ":" + UndashedUuid.toString(this.uuid); }
   public UUID getProfileId()            { return this.uuid; }
   public String getName()               { return this.name; }
   public String getAccessToken()        { return this.accessToken; }
   public Optional<String> getClientId() { return this.clientId; }
   public Optional<String> getXuid()     { return this.xuid; }
   public User.Type getType()            { return this.type; }

   @OnlyIn(Dist.CLIENT)
   public static enum Type {
      UNREGISTERED("unregistered"), /* Пользователь не зарегесрированый */
      NOINTERNET  ("nointernet"  ), /* Отсутвует интернет */
      REGISTERED  ("registered"  ), /* Пользователь зарегестированный */
      DEVELOPER   ("developer"   ), /* Разработчик проекта */
      BADHOST     ("badhost"     ), /* Проблемы с подключением */
      BANNED      ("banned"      ), /* Пользователь забанен */
      ADMIN       ("admin"       ), /* Администатор */
      INDEV       ("indev"       ); /* Тестовый аккаунт, для разработки */

      private static final Map<String, User.Type> BY_NAME = Arrays.stream(values()).collect(Collectors.toMap((p_92560_) -> {
         return p_92560_.name;
      }, Function.identity()));
      private final String name;

      private Type(String TypeOfUser) {
         this.name = TypeOfUser;
      }

      @Nullable
      public static User.Type byName(String p_92562_) {
         return BY_NAME.get(p_92562_.toLowerCase(Locale.ROOT));
      }

      public String getName() {
         return this.name;
      }
   }
}