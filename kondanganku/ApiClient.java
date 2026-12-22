package com.example.kondanganku;

import android.content.Context;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

/**
 * Satu-satunya tempat aplikasi berbicara dengan server (memakai Volley).
 * Semua data dikirim dan diterima dalam format JSON.
 */
public class ApiClient {

    public interface Callback {
        void onSuccess(JSONObject response);

        void onError(String message);
    }

    private static ApiClient instance;
    private final RequestQueue queue;

    private ApiClient(Context context) {
        queue = Volley.newRequestQueue(context.getApplicationContext());
    }

    public static synchronized ApiClient with(Context context) {
        if (instance == null) {
            instance = new ApiClient(context);
        }
        return instance;
    }

    public void get(String path, Callback cb) {
        kirim(Request.Method.GET, path, null, cb);
    }

    public void post(String path, JSONObject body, Callback cb) {
        kirim(Request.Method.POST, path, body, cb);
    }

    public void put(String path, JSONObject body, Callback cb) {
        kirim(Request.Method.PUT, path, body, cb);
    }

    public void delete(String path, Callback cb) {
        kirim(Request.Method.DELETE, path, null, cb);
    }

    private void kirim(int method, String path, JSONObject body, final Callback cb) {
        JsonObjectRequest req = new JsonObjectRequest(
                method,
                ApiConfig.BASE_URL + path,
                body,
                response -> cb.onSuccess(response),
                error -> cb.onError(pesanError(error)));
        req.setRetryPolicy(new DefaultRetryPolicy(15000, 0, 1f));
        queue.add(req);
    }

    private String pesanError(VolleyError error) {
        if (error instanceof ParseError) {
            return "Balasan server bukan JSON. Periksa BASE_URL di ApiConfig.java.";
        }
        if (error.networkResponse != null) {
            if (error.networkResponse.data != null) {
                try {
                    String isi = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                    String pesan = new JSONObject(isi).optString("message", "");
                    if (!pesan.isEmpty()) {
                        return pesan;
                    }
                } catch (Exception ignored) {
                    // balasan bukan JSON, pakai pesan umum di bawah
                }
            }
            return "Server mengembalikan kesalahan (kode " + error.networkResponse.statusCode + ").";
        }
        if (error instanceof TimeoutError) {
            return "Waktu habis. Periksa koneksi lalu coba lagi.";
        }
        if (error instanceof NoConnectionError) {
            return "Tidak bisa terhubung ke server. Periksa BASE_URL dan koneksi internet.";
        }
        return "Terjadi kesalahan jaringan.";
    }
}
