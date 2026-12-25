package gymapp.web;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import gymapp.catalogo.CatalogoEjercicios;
import gymapp.catalogo.CatalogoEntrenamiento;

public class ServidorWeb implements HttpHandler {
	private final CatalogoEntrenamiento catalogo;
	private final CatalogoEjercicios ejercicios;
	private final AccionesWeb acciones;
	private HttpServer servidor;
	// Cada consulta recibe una versión completa, incluso durante una edición.
	private volatile String entrenamientosJson = "[]";
	private volatile String datosJson;
	private int version;
	private volatile boolean consolaActiva;
	private volatile boolean webActiva;

	public ServidorWeb(CatalogoEntrenamiento catalogo, CatalogoEjercicios ejercicios) {
		this.catalogo = catalogo;
		this.ejercicios = ejercicios;
		acciones = new AccionesWeb(catalogo, ejercicios);
	}

	public void iniciar() throws IOException {
		actualizar();
		int puerto = Integer.getInteger("gymapp.puerto", 8080);
		servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", puerto), 0);
		servidor.createContext("/", this);
		servidor.start();
		System.out.println("GymApp web: http://127.0.0.1:" + servidor.getAddress().getPort() + "/");
	}

	public void actualizar() {
		entrenamientosJson = JsonEntrenamientos.convertir(catalogo);
		version++;
		datosJson = "{\"version\":" + version + ",\"entrenamientos\":" + entrenamientosJson
				+ ",\"catalogo\":" + JsonEntrenamientos.convertirCatalogo(ejercicios) + "}";
	}

	// El servidor usa un único hilo para las peticiones. Solo una interfaz puede editar a la vez.
	public boolean entrarConsola() {
		consolaActiva = true;
		if (webActiva) {
			consolaActiva = false;
			return false;
		}
		return true;
	}

	public void salirConsola() {
		consolaActiva = false;
	}

	public void detener() {
		if (servidor != null) {
			servidor.stop(0);
		}
	}

	@Override
	public void handle(HttpExchange peticion) throws IOException {
		try {
			if (peticion.getRequestMethod().equals("POST")) {
				guardar(peticion);
				return;
			}
			if (!peticion.getRequestMethod().equals("GET")) {
				peticion.getResponseHeaders().set("Allow", "GET, POST");
				peticion.sendResponseHeaders(405, -1);
				return;
			}
			switch (peticion.getRequestURI().getPath()) {
			case "/":
			case "/index.html":
				enviarArchivo(peticion, "index.html", "text/html; charset=UTF-8");
				break;
			case "/estilos.css":
				enviarArchivo(peticion, "estilos.css", "text/css; charset=UTF-8");
				break;
			case "/app.js":
				enviarArchivo(peticion, "app.js", "text/javascript; charset=UTF-8");
				break;
			case "/gimnasio.png":
				enviarArchivo(peticion, "gimnasio.png", "image/png");
				break;
			case "/api/entrenamientos":
				enviarJson(peticion, 200, entrenamientosJson);
				break;
			case "/api/datos":
				enviarJson(peticion, 200, datosJson);
				break;
			default:
				peticion.sendResponseHeaders(404, -1);
			}
		} finally {
			peticion.close();
		}
	}

	private void guardar(HttpExchange peticion) throws IOException {
		String ruta = peticion.getRequestURI().getPath();
		if (!ruta.equals("/api/entrenamientos") && !ruta.equals("/api/ejercicios")
				&& !ruta.equals("/api/series") && !ruta.equals("/api/supersets")
				&& !ruta.equals("/api/deshacer-superset")) {
			peticion.getResponseHeaders().set("Allow", "GET");
			peticion.sendResponseHeaders(405, -1);
			return;
		}
		if (!"web".equals(peticion.getRequestHeaders().getFirst("X-GymApp"))) {
			peticion.sendResponseHeaders(403, -1);
			return;
		}
		String respuesta;
		webActiva = true;
		try {
			if (consolaActiva) {
				enviarError(peticion, 409, "Vuelve al menú principal de la consola para guardar desde la web.");
				return;
			}
			HashMap<String, String> datos = leerFormulario(peticion);
			if (!String.valueOf(version).equals(datos.get("version"))) {
				enviarError(peticion, 409, "Los datos han cambiado. Cierra el formulario y pulsa Actualizar.");
				return;
			}
			int id = acciones.ejecutar(ruta, datos);
			actualizar();
			respuesta = "{\"id\":" + id + ",\"datos\":" + datosJson + "}";
		} catch (NumberFormatException error) {
			enviarError(peticion, 400, "Comprueba los valores numéricos.");
			return;
		} catch (IllegalArgumentException error) {
			enviarError(peticion, 400, error.getMessage());
			return;
		} finally {
			webActiva = false;
		}
		enviarJson(peticion, 200, respuesta);
	}

	private HashMap<String, String> leerFormulario(HttpExchange peticion) throws IOException {
		byte[] cuerpo = peticion.getRequestBody().readNBytes(8193);
		if (cuerpo.length > 8192) {
			throw new IllegalArgumentException("El formulario es demasiado largo.");
		}
		HashMap<String, String> datos = new HashMap<>();
		String formulario = new String(cuerpo, StandardCharsets.UTF_8);
		for (String campo : formulario.split("&")) {
			String[] partes = campo.split("=", 2);
			if (partes.length == 2) {
				datos.put(partes[0], URLDecoder.decode(partes[1], StandardCharsets.UTF_8));
			}
		}
		return datos;
	}

	private void enviarError(HttpExchange peticion, int estado, String mensaje) throws IOException {
		enviarJson(peticion, estado, "{\"error\":" + JsonEntrenamientos.texto(mensaje) + "}");
	}

	private void enviarJson(HttpExchange peticion, int estado, String json) throws IOException {
		peticion.getResponseHeaders().set("Cache-Control", "no-store");
		enviar(peticion, estado, "application/json", json.getBytes(StandardCharsets.UTF_8));
	}

	private void enviarArchivo(HttpExchange peticion, String nombre, String tipo) throws IOException {
		Path archivo = Path.of("web", nombre);
		if (!Files.isRegularFile(archivo)) {
			peticion.sendResponseHeaders(404, -1);
			return;
		}
		enviar(peticion, 200, tipo, Files.readAllBytes(archivo));
	}

	private void enviar(HttpExchange peticion, int estado, String tipo, byte[] contenido) throws IOException {
		peticion.getResponseHeaders().set("Content-Type", tipo);
		peticion.sendResponseHeaders(estado, contenido.length);
		peticion.getResponseBody().write(contenido);
	}
}
