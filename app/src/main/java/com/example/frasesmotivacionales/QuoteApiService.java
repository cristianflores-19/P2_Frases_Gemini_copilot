package com.example.frasesmotivacionales;

import android.os.Handler;
import android.os.Looper;

import java.io.IOException;
import java.util.Random;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class QuoteApiService {
    private static final String API_URL = "https://zenquotes.io/api/quotes";
    private OkHttpClient client;
    private Handler mainHandler;

    public interface QuoteCallback {
        void onSuccess(Quote quote);
        void onError(String error);
    }

    public QuoteApiService() {
        client = new OkHttpClient();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void getRandomQuote(QuoteCallback callback) {
        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("User-Agent", "FrasesMotivacionales/1.0")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                mainHandler.post(() -> callback.onError("Error de conexión. Verifica tu conexión a internet."));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    mainHandler.post(() -> callback.onError("Error del servidor: " + response.code()));
                    return;
                }

                try {
                    String responseBody = response.body().string();
                    Quote quote = parseQuoteFromResponse(responseBody);

                    if (quote != null && !quote.getText().isEmpty()) {
                        mainHandler.post(() -> callback.onSuccess(quote));
                    } else {
                        mainHandler.post(() -> callback.onError("No se encontraron frases disponibles"));
                    }

                } catch (Exception e) {
                    mainHandler.post(() -> callback.onError("Error procesando la respuesta. Intenta nuevamente."));
                }
            }
        });
    }

    private Quote parseQuoteFromResponse(String responseBody) {
        try {
            // Limpiar la respuesta
            responseBody = responseBody.trim();

            // Si la respuesta es un array JSON
            if (responseBody.startsWith("[")) {
                // Extraer manualmente el primer objeto del array
                int firstBrace = responseBody.indexOf("{");
                int lastBrace = responseBody.lastIndexOf("}");

                if (firstBrace != -1 && lastBrace != -1) {
                    String objectStr = responseBody.substring(firstBrace, lastBrace + 1);
                    return parseQuoteFromString(objectStr);
                }
            }
            // Si la respuesta es un objeto JSON
            else if (responseBody.startsWith("{")) {
                return parseQuoteFromString(responseBody);
            }

            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private Quote parseQuoteFromString(String jsonStr) {
        try {
            String text = "";
            String author = "Autor desconocido";

            // Buscar el campo 'q' para el texto
            int qIndex = jsonStr.indexOf("\"q\":");
            if (qIndex != -1) {
                int startQuote = jsonStr.indexOf("\"", qIndex + 4);
                int endQuote = jsonStr.indexOf("\"", startQuote + 1);
                if (startQuote != -1 && endQuote != -1) {
                    text = jsonStr.substring(startQuote + 1, endQuote);
                }
            }

            // Buscar el campo 'a' para el autor
            int aIndex = jsonStr.indexOf("\"a\":");
            if (aIndex != -1) {
                int startQuote = jsonStr.indexOf("\"", aIndex + 4);
                int endQuote = jsonStr.indexOf("\"", startQuote + 1);
                if (startQuote != -1 && endQuote != -1) {
                    author = jsonStr.substring(startQuote + 1, endQuote);
                }
            }

            // Limpiar caracteres de escape
            text = text.replace("\\\"", "\"").replace("\\n", "\n");
            author = author.replace("\\\"", "\"");

            return new Quote(text, author);
        } catch (Exception e) {
            return null;
        }
    }
}
