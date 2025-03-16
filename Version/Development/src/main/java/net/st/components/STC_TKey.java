package net.st.components;

import net.st.other.ST_Check;

public class STC_TKey {
    public String ru; /* Русский */
    public String en; /* Английский */

    public STC_TKey(String base){ ru = ST_Check.N(base,"Не назначено название на кодовом уровне!"); }
    public STC_TKey(){ this(null); }

    private String Check(String str, String Language){
        return ST_Check.N(str,ru + " [No " + Language + " version]");
    }

    public String toString(){ return toString(""); }
    public String toString(String t){
        return "STC_TKey{\n"
                + t +"\tRU(" + ru + ")\n"
                + t + "\tEN(" + en + ")\n"
                + t + "}";
    }

    /* Заменить в строке Sample, "%1" на текущий перевод, и "%2" новый перевод */
    public STC_TKey Sample(String Sample, STC_TKey AddThat){
        STC_TKey Result = new STC_TKey();
        Result.ru = Sample.replace("%1", this.ru).replace("%2",AddThat.ru);
        Result.en = Sample.replace("%1", this.en).replace("%2",AddThat.en);
        return Result;
    }

    public static STC_TKey RU(String str){ return new STC_TKey(str); }
    public STC_TKey EN(String str){ en = Check(str,"English"); return this; }
}
