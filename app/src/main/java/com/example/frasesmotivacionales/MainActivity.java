package com.example.frasesmotivacionales;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private TextView tvQuote;
    private TextView tvAuthor;
    private TextView tvError;
    private MaterialButton btnGetQuote;
    private ProgressBar progressBar;
    private QuoteApiService quoteApiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar vistas
        initializeViews();

        // Inicializar el servicio de API
        quoteApiService = new QuoteApiService();

        // Configurar el botón
        setupButton();
    }

    private void initializeViews() {
        tvQuote = findViewById(R.id.tvQuote);
        tvAuthor = findViewById(R.id.tvAuthor);
        tvError = findViewById(R.id.tvError);
        btnGetQuote = findViewById(R.id.btnGetQuote);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupButton() {
        btnGetQuote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getNewQuote();
            }
        });
    }

    private void getNewQuote() {
        // Mostrar indicador de carga
        showLoading(true);
        hideError();

        // Llamar a la API
        quoteApiService.getRandomQuote(new QuoteApiService.QuoteCallback() {
            @Override
            public void onSuccess(Quote quote) {
                showLoading(false);
                displayQuote(quote);
            }

            @Override
            public void onError(String error) {
                showLoading(false);
                showError(error);
            }
        });
    }

    private void displayQuote(Quote quote) {
        tvQuote.setText(quote.getText());
        tvAuthor.setText("- " + quote.getAuthor());
        tvAuthor.setVisibility(View.VISIBLE);
    }

    private void showLoading(boolean show) {
        if (show) {
            progressBar.setVisibility(View.VISIBLE);
            btnGetQuote.setEnabled(false);
            btnGetQuote.setText("Cargando...");
        } else {
            progressBar.setVisibility(View.GONE);
            btnGetQuote.setEnabled(true);
            btnGetQuote.setText("Obtener Frase Motivacional");
        }
    }

    private void showError(String error) {
        tvError.setText(error);
        tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        tvError.setVisibility(View.GONE);
    }
}