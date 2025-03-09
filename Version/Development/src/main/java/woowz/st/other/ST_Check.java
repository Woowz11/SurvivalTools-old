package woowz.st.other;

public class ST_Check {
    /* Если объект равен null, тогда вернуть второе значение */
    public static <OBJ> OBJ N(OBJ Obj, OBJ DefObj){
        if(Obj==null){return DefObj;} return Obj;
    }
}
