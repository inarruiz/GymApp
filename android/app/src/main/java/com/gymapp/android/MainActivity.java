package com.gymapp.android;

import android.app.Activity;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class MainActivity extends Activity {
    private static final String ORIGEN = "https://appassets.androidplatform.net";
    // Los entrenamientos sobreviven a la rotación de pantalla mientras dure el proceso.
    private static final PuenteEntrenamientos PUENTE = new PuenteEntrenamientos();
    private WebView pantalla;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        pantalla = new WebView(this);
        pantalla.getSettings().setJavaScriptEnabled(true);
        pantalla.getSettings().setAllowFileAccess(false);
        pantalla.getSettings().setAllowContentAccess(false);
        pantalla.getSettings().setBlockNetworkLoads(true);
        pantalla.setWebViewClient(new ContenidoLocal());
        pantalla.addJavascriptInterface(PUENTE, "GymAppAndroid");

        FrameLayout contenedor = new FrameLayout(this);
        contenedor.addView(pantalla);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            contenedor.setOnApplyWindowInsetsListener((vista, margenes) -> {
                Insets espacio = margenes.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                vista.setPadding(espacio.left, espacio.top, espacio.right, espacio.bottom);
                return margenes;
            });
        }
        setContentView(contenedor);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            int barrasClaras = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            getWindow().getInsetsController().setSystemBarsAppearance(barrasClaras, barrasClaras);
        }
        pantalla.loadUrl(ORIGEN + "/index.html");
    }

    @Override
    protected void onDestroy() {
        pantalla.removeJavascriptInterface("GymAppAndroid");
        pantalla.destroy();
        super.onDestroy();
    }

    private class ContenidoLocal extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView vista, WebResourceRequest peticion) {
            return !peticion.getUrl().toString().equals(ORIGEN + "/index.html");
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView vista, WebResourceRequest peticion) {
            Uri url = peticion.getUrl();
            if (!peticion.getMethod().equals("GET") || !ORIGEN.equals(url.getScheme() + "://" + url.getAuthority())) {
                return noEncontrado();
            }
            switch (url.getPath()) {
                case "/index.html":
                    return abrir("index.html", "text/html");
                case "/estilos.css":
                    return abrir("estilos.css", "text/css");
                case "/app.js":
                    return abrir("app.js", "text/javascript");
                case "/gimnasio.png":
                    return abrir("gimnasio.png", "image/png");
                default:
                    return noEncontrado();
            }
        }

        private WebResourceResponse abrir(String archivo, String tipo) {
            try {
                InputStream contenido = getAssets().open(archivo);
                return new WebResourceResponse(tipo, "UTF-8", contenido);
            } catch (IOException error) {
                return noEncontrado();
            }
        }

        private WebResourceResponse noEncontrado() {
            return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found",
                    null, new ByteArrayInputStream(new byte[0]));
        }
    }
}
