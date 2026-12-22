package com.example.kondanganku;

import org.json.JSONObject;

/** Pembantu membaca JSON. Android mengubah JSON null menjadi teks "null", ini mencegahnya. */
public final class JsonUtil {

    private JsonUtil() {
    }

    public static String str(JSONObject o, String key) {
        return o.isNull(key) ? "" : o.optString(key, "");
    }

    public static int num(JSONObject o, String key) {
        return o.optInt(key, 0);
    }
}
