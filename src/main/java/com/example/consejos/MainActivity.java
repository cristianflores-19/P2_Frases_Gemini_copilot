package com.example.consejos;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView tvQuote;
    private Button btnNewQuote;
    private RequestQueue requestQueue;
    private final String url = "https://zenquotes.io/api/quotes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvQuote = findViewById(R.id.tvQuote);
        btnNewQuote = findViewById(R.id.btnNewQuote);

        // Inicializa la cola de peticiones de Volley
        requestQueue = Volley.newRequestQueue(this);

        btnNewQuote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Llama a la API para obtener una nueva frase
                fetchNewQuote();
            }
        });
    }

    private void fetchNewQuote() {
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            // La API devuelve un array de frases, seleccionamos una al azar
                            int randomIndex = new Random().nextInt(response.length());
                            JSONObject quoteObject = response.getJSONObject(randomIndex);

                            String quoteText = quoteObject.getString("q");
                            String authorText = quoteObject.getString("a");

                            // Formatea la frase y el autor y la muestra en el TextView
                            tvQuote.setText(String.format("\"%s\"\n\n- %s", quoteText, authorText));

                        } catch (JSONException e) {
                            tvQuote.setText("Error al procesar la respuesta.");
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Muestra un mensaje de error si la petición falla
                        tvQuote.setText("Error al obtener la frase. Revisa tu conexión a internet.");
                        Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Añade la petición a la cola
        requestQueue.add(jsonArrayRequest);
    }
}
