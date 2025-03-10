package woowz.st.lists;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import woowz.st.SurvivalTools;
import woowz.st.objects.STO_Block;
import woowz.st.objects.STO_Item;
import woowz.st.objects.STO_Object;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class CacheLists {
    static final Logger LOGGER = LogUtils.getLogger();

    private static final String ListsPath = "W:\\Other\\SurvivalTools\\Version\\Compile\\Lists\\";
    private static final String CacheFormat = ".txt";

    private static final LocalDateTime now = LocalDateTime.now();
    private static final DateTimeFormatter now_f = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss");

    public static <OBJ> void CacheList(String ListName, Map<String, OBJ> List, Class<OBJ> Class){
        if(SurvivalTools.GenerateCache) {
            LOGGER.info("Кеширование списка [" + ListName + "]!");

            StringBuilder Content = new StringBuilder();
            String ListInfo = "List Type [" + ListName + "] | " + SurvivalTools.Version + " | " + now.format(now_f);
            Content.append(ListInfo + "\n" + "=".repeat(ListInfo.length()) + "\n");
            for (Map.Entry<String, OBJ> pair : List.entrySet()){
                Content.append("\"" + pair.getKey() + "\": [\n");

                if(Class.isInstance(pair.getValue())){
                    String Type = Class.getName();
                    if(Type.equals("woowz.st.objects.STO_Object")){
                        Content.append(((STO_Object)pair.getValue()).toString());
                    } else if(Type.equals("woowz.st.objects.STO_Item")){
                        Content.append(((STO_Item)pair.getValue()).toString());
                    } else if(Type.equals("woowz.st.objects.STO_Block")){
                        Content.append(((STO_Block)pair.getValue()).toString());
                    }
                }else{
                    Content.append("UNKNOWN_LIST_TYPE_CLASS");
                }

                Content.append("\n],\n");
            }

            try (FileWriter w = new FileWriter(ListsPath + ListName + CacheFormat)) {
                w.write(Content.toString());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
