let entrenamientos = [];
let catalogo = [];
let version;
const android = window.GymAppAndroid;
const sesiones = document.getElementById("sesiones");
const selector = document.getElementById("selector");
const actualizar = document.getElementById("actualizar");
const estado = document.getElementById("estado");
const navegacion = document.querySelector("nav");
const detalleSesion = document.querySelector("article");
const lista = document.getElementById("ejercicios");
const alternar = document.getElementById("alternar");
const plantilla = document.getElementById("plantilla-ejercicio");
const dialogo = document.querySelector("dialog");
const formulario = document.getElementById("formulario");
const campos = document.getElementById("campos");
const errorFormulario = document.getElementById("error");
const guardar = document.getElementById("guardar");
const agrupar = document.getElementById("agrupar");
const vistaCatalogo = document.getElementById("catalogo");
const abrirCatalogo = document.getElementById("abrir-catalogo");
const nuevoCatalogo = document.getElementById("nuevo-catalogo");

function mostrarFecha(fecha) {
    const dia = new Date(fecha + "T00:00:00");
    return dia.toLocaleDateString("es-ES", {
        weekday: "long", day: "numeric", month: "long", year: "numeric"
    });
}

function contarSeries(ejercicios) {
    let total = 0;
    for (const ejercicio of ejercicios) {
        total += ejercicio.series.length;
    }
    return total;
}

function etiquetaCantidad(cantidad, singular) {
    return cantidad === 1 ? singular : singular + "s";
}

function crearSelector() {
    sesiones.replaceChildren();
    selector.replaceChildren();
    const plantillaSesion = document.getElementById("plantilla-sesion");
    for (const sesion of entrenamientos) {
        const boton = plantillaSesion.content.firstElementChild.cloneNode(true);
        boton.value = sesion.id;
        const fecha = new Date(sesion.fecha + "T00:00:00");
        boton.querySelector(".dia strong").textContent = fecha.getDate();
        boton.querySelector(".dia span").textContent = fecha.toLocaleDateString("es-ES", { month: "short" });
        boton.querySelector(".info strong").textContent = sesion.nombre;
        const ejercicios = sesion.ejercicios.length;
        const series = contarSeries(sesion.ejercicios);
        boton.querySelector("small").textContent =
            ejercicios + " " + etiquetaCantidad(ejercicios, "ejercicio") + " · " +
            series + " " + etiquetaCantidad(series, "serie");
        boton.addEventListener("click", () => mostrarEntrenamiento(sesion.id));
        sesiones.append(boton);

        const opcion = document.createElement("option");
        opcion.value = sesion.id;
        opcion.textContent = sesion.nombre + " · " + fecha.toLocaleDateString("es-ES");
        selector.append(opcion);
    }
}

function crearEjercicio(ejercicio) {
    const detalle = plantilla.content.firstElementChild.cloneNode(true);
    detalle.querySelector(".orden").textContent = ejercicio.orden;
    detalle.querySelector(".nombre").textContent = ejercicio.nombre;
    const grupo = detalle.querySelector(".grupo");
    grupo.textContent = ejercicio.grupoMuscular || "";
    grupo.hidden = !ejercicio.grupoMuscular;
    const cantidad = ejercicio.series.length;
    detalle.querySelector(".cantidad").textContent = cantidad + " " + etiquetaCantidad(cantidad, "serie");
    detalle.querySelector("table").hidden = cantidad === 0;
    detalle.querySelector(".vacio").hidden = cantidad !== 0;

    const tabla = detalle.querySelector("tbody");
    detalle.querySelector(".acciones-serie").hidden = !android;
    for (const serie of ejercicio.series) {
        const fila = tabla.insertRow();
        fila.insertCell().textContent = serie.numero;
        fila.insertCell().textContent = serie.peso.toLocaleString("es-ES") + " kg";
        fila.insertCell().textContent = serie.repeticiones;
        fila.insertCell().textContent = serie.descanso + " s";
        if (android) {
            const editar = document.createElement("button");
            editar.type = "button";
            editar.className = "editar-serie";
            editar.textContent = "Editar";
            editar.setAttribute("aria-label", "Editar serie " + serie.numero + " de " + ejercicio.nombre);
            editar.addEventListener("click", () => abrirSerie(ejercicio, serie));
            fila.insertCell().append(editar);
        }
    }
    detalle.addEventListener("toggle", actualizarBoton);
    if (android) {
        const editar = detalle.querySelector(".editar-ejercicio");
        editar.hidden = false;
        editar.addEventListener("click", () => editarEjercicio(ejercicio));
    }
    detalle.querySelector(".anadir-serie").addEventListener("click", () => abrirSerie(ejercicio));
    return detalle;
}

function mostrarEjercicios(ejercicios) {
    lista.replaceChildren();
    const grupos = new Map();
    for (const ejercicio of ejercicios) {
        const detalle = crearEjercicio(ejercicio);
        const numero = ejercicio.numeroSuperset;
        if (numero === 0) {
            lista.append(detalle);
        } else {
            if (!grupos.has(numero)) {
                const grupo = document.createElement("section");
                grupo.className = "superset";
                const titulo = document.createElement("h3");
                titulo.textContent = "Superset " + numero;
                const deshacer = document.createElement("button");
                deshacer.type = "button";
                deshacer.className = "deshacer";
                deshacer.textContent = "Deshacer";
                deshacer.addEventListener("click", () => {
                    abrirFormulario("Deshacer superset " + numero, "deshacer-superset", "Deshacer");
                    campos.textContent = "Los ejercicios conservarán sus series y su posición.";
                    agregarCampo("superset", numero);
                    dialogo.showModal();
                });
                titulo.append(deshacer);
                grupo.append(titulo);
                lista.append(grupo);
                grupos.set(numero, grupo);
            }
            grupos.get(numero).append(detalle);
        }
    }
    return grupos.size;
}

function mostrarEntrenamiento(id) {
    const sesion = entrenamientos.find(entrenamiento => entrenamiento.id === id);
    selector.value = id;
    for (const boton of sesiones.children) {
        boton.setAttribute("aria-current", Number(boton.value) === id);
    }
    const fecha = document.getElementById("fecha");
    fecha.dateTime = sesion.fecha;
    fecha.textContent = mostrarFecha(sesion.fecha);
    document.getElementById("nombre").textContent = sesion.nombre;
    const supersets = mostrarEjercicios(sesion.ejercicios);
    const sinEjercicios = sesion.ejercicios.length === 0;
    document.getElementById("sin-ejercicios").hidden = !sinEjercicios;
    alternar.hidden = sinEjercicios;
    agrupar.hidden = sesion.ejercicios.filter(ejercicio => ejercicio.numeroSuperset === 0).length < 2;
    const totales = document.getElementById("totales");
    totales.replaceChildren();
    const datos = [
        [sesion.ejercicios.length, "Ejercicio"],
        [contarSeries(sesion.ejercicios), "Serie"],
        [supersets, "Superset"]
    ];
    for (const [valor, etiqueta] of datos) {
        const bloque = document.createElement("div");
        const cifra = document.createElement("strong");
        cifra.textContent = valor;
        bloque.append(cifra, etiquetaCantidad(valor, etiqueta));
        totales.append(bloque);
    }
    actualizarBoton();
}

function mostrarDatos(datos, idSeleccionado) {
    entrenamientos = datos.entrenamientos;
    catalogo = datos.catalogo;
    version = datos.version;
    if (!vistaCatalogo.hidden) {
        mostrarCatalogo();
        return;
    }
    crearSelector();
    const vacio = entrenamientos.length === 0;
    navegacion.hidden = vacio;
    detalleSesion.hidden = vacio;
    estado.hidden = !vacio;
    if (vacio) {
        estado.textContent = android
            ? "Pulsa + Entrenamiento para crear tu primera sesión. Se guardará en este móvil."
            : "Crea tu primer entrenamiento para añadir ejercicios y registrar series.";
        return;
    }
    const seleccion = entrenamientos.find(sesion => sesion.id === idSeleccionado);
    mostrarEntrenamiento(seleccion ? seleccion.id : entrenamientos[0].id);
}

async function cargarEntrenamientos() {
    actualizar.disabled = true;
    document.getElementById("nuevo").disabled = true;
    try {
        if (android) {
            const datos = JSON.parse(android.consultarEntrenamientos());
            if (datos.error) {
                throw new Error(datos.error);
            }
            mostrarDatos(datos, Number(selector.value));
            document.body.classList.remove("error-carga");
            abrirCatalogo.hidden = false;
        } else {
            const respuesta = await fetch("/api/datos");
            if (!respuesta.ok) {
                throw new Error("Error HTTP " + respuesta.status);
            }
            mostrarDatos(await respuesta.json(), Number(selector.value));
        }
        document.getElementById("nuevo").disabled = false;
    } catch (error) {
        estado.hidden = false;
        estado.textContent = android
            ? "No se pudieron leer los entrenamientos. Pulsa Actualizar para volver a intentarlo."
            : "No se pudieron consultar los entrenamientos. Comprueba que GymApp esté en ejecución y pulsa Actualizar.";
        if (android) {
            document.body.classList.add("error-carga");
            abrirCatalogo.hidden = true;
        }
        navegacion.hidden = true;
        detalleSesion.hidden = true;
    } finally {
        actualizar.disabled = false;
    }
}

function abrirFormulario(titulo, ruta, accion, plantillaId) {
    document.getElementById("titulo-formulario").textContent = titulo;
    formulario.dataset.ruta = ruta;
    guardar.textContent = accion;
    errorFormulario.textContent = "";
    campos.replaceChildren();
    if (plantillaId) {
        campos.append(document.getElementById(plantillaId).content.cloneNode(true));
    }
}

function agregarCampo(nombre, valor) {
    const campo = document.createElement("input");
    campo.type = "hidden";
    campo.name = nombre;
    campo.value = valor;
    campos.append(campo);
}

function cambiarVista() {
    const verCatalogo = vistaCatalogo.hidden;
    vistaCatalogo.hidden = !verCatalogo;
    abrirCatalogo.textContent = verCatalogo ? "Volver" : "Catálogo";
    document.getElementById("nuevo").hidden = verCatalogo;
    nuevoCatalogo.hidden = !verCatalogo;
    const vacio = entrenamientos.length === 0;
    navegacion.hidden = verCatalogo || vacio;
    detalleSesion.hidden = verCatalogo || vacio;
    estado.hidden = verCatalogo || !vacio;
    if (verCatalogo) {
        mostrarCatalogo();
    }
    window.scrollTo(0, 0);
}

function mostrarCatalogo() {
    const listaCatalogo = document.getElementById("lista-catalogo");
    const plantillaCatalogo = document.getElementById("plantilla-catalogo");
    document.getElementById("catalogo-vacio").hidden = catalogo.length !== 0;
    listaCatalogo.replaceChildren();
    for (const ejercicio of catalogo) {
        const fila = plantillaCatalogo.content.firstElementChild.cloneNode(true);
        fila.querySelector(".nombre").textContent = ejercicio.nombre;
        fila.querySelector(".grupo").textContent = ejercicio.grupoMuscular;
        const editar = fila.querySelector(".editar-catalogo");
        const eliminar = fila.querySelector(".eliminar");
        editar.setAttribute("aria-label", "Editar " + ejercicio.nombre);
        eliminar.setAttribute("aria-label", "Eliminar " + ejercicio.nombre);
        editar.addEventListener("click", () => abrirFormularioCatalogo(ejercicio));
        eliminar.addEventListener("click", () => confirmarEliminarCatalogo(ejercicio));
        listaCatalogo.append(fila);
    }
}

function abrirFormularioCatalogo(ejercicio) {
    if (ejercicio) {
        abrirFormulario("Editar ejercicio", "editar-catalogo", "Guardar cambios", "campos-ejercicio");
        agregarCampo("ejercicio", ejercicio.id);
        formulario.elements.nombre.value = ejercicio.nombre;
        formulario.elements.grupoMuscular.value = ejercicio.grupoMuscular;
    } else {
        abrirFormulario("Nuevo ejercicio", "crear-catalogo", "Añadir", "campos-ejercicio");
    }
    dialogo.showModal();
}

function confirmarEliminarCatalogo(ejercicio) {
    abrirFormulario("¿Eliminar del catálogo?", "eliminar-catalogo", "Confirmar eliminación");
    const resumen = document.createElement("p");
    resumen.textContent = ejercicio.nombre + " · " + ejercicio.grupoMuscular;
    const aviso = document.createElement("p");
    aviso.textContent = "Los entrenamientos guardados conservarán este ejercicio y sus series.";
    campos.append(resumen, aviso);
    agregarCampo("ejercicio", ejercicio.id);
    agregarCancelar();
    dialogo.showModal();
}

function editarEntrenamiento() {
    const sesion = entrenamientos.find(sesion => sesion.id === Number(selector.value));
    abrirFormulario("Editar entrenamiento", "editar-entrenamiento", "Guardar cambios", "form-entrenamiento");
    formulario.elements.nombre.value = sesion.nombre;
    const fecha = formulario.elements.fecha;
    fecha.closest("label").hidden = false;
    fecha.disabled = false;
    fecha.value = sesion.fecha;
    const eliminar = campos.querySelector(".eliminar");
    eliminar.hidden = false;
    eliminar.addEventListener("click", () => confirmarEliminarEntrenamiento(sesion));
    dialogo.showModal();
}

function confirmarEliminarEntrenamiento(sesion) {
    abrirFormulario("¿Eliminar entrenamiento?", "eliminar-entrenamiento", "Confirmar eliminación");
    const resumen = document.createElement("p");
    resumen.textContent = sesion.nombre + " · " + mostrarFecha(sesion.fecha);
    const aviso = document.createElement("p");
    const ejercicios = sesion.ejercicios.length;
    const series = contarSeries(sesion.ejercicios);
    aviso.textContent = "Se eliminará esta sesión con " + ejercicios + " " + etiquetaCantidad(ejercicios, "ejercicio")
        + " y " + series + " " + etiquetaCantidad(series, "serie") + ". Esta acción es irreversible.";
    campos.append(resumen, aviso);
    agregarCancelar();
}

function agregarCancelar() {
    const cancelar = document.createElement("button");
    cancelar.type = "button";
    cancelar.className = "cancelar";
    cancelar.textContent = "Cancelar";
    cancelar.addEventListener("click", () => dialogo.close());
    campos.append(cancelar);
}

function añadirOpcionesCatalogo(opciones) {
    for (const ejercicio of catalogo) {
        opciones.add(new Option(ejercicio.nombre + " · " + ejercicio.grupoMuscular, ejercicio.id));
    }
}

function abrirEjercicio() {
    abrirFormulario("Añadir ejercicio", "ejercicios", "Añadir", "form-ejercicio");
    const opciones = formulario.elements.ejercicio;
    const nuevo = document.getElementById("nuevo-ejercicio");
    nuevo.append(document.getElementById("campos-ejercicio").content.cloneNode(true));
    añadirOpcionesCatalogo(opciones);
    function mostrarCampos() {
        nuevo.hidden = opciones.value !== "0";
        nuevo.disabled = nuevo.hidden;
    }
    opciones.addEventListener("change", mostrarCampos);
    if (catalogo.length > 0) {
        opciones.selectedIndex = 1;
    }
    mostrarCampos();
    dialogo.showModal();
}

function editarEjercicio(ejercicio) {
    abrirFormulario(ejercicio.orden + ". " + ejercicio.nombre, "editar-ejercicio",
        "Guardar cambios", "form-editar-ejercicio");
    agregarCampo("posicion", ejercicio.orden);
    añadirOpcionesCatalogo(formulario.elements.ejercicio);
    const sesion = entrenamientos.find(sesion => sesion.id === Number(selector.value));
    const posiciones = formulario.elements.nuevaPosicion;
    for (const destino of sesion.ejercicios) {
        const opcion = new Option(destino.orden, destino.orden);
        // Al bajar se inserta después del destino y al subir se inserta antes.
        if (destino.numeroSuperset !== 0) {
            const vecino = destino.orden > ejercicio.orden ? destino.orden + 1 : destino.orden - 1;
            opcion.disabled = sesion.ejercicios[vecino - 1]?.numeroSuperset === destino.numeroSuperset;
        }
        posiciones.add(opcion);
    }
    posiciones.value = ejercicio.orden;
    posiciones.disabled = ejercicio.numeroSuperset !== 0 || sesion.ejercicios.length === 1;
    campos.querySelector(".aviso-superset").hidden = ejercicio.numeroSuperset === 0;
    campos.querySelector(".eliminar").addEventListener("click", () => confirmarEliminarEjercicio(ejercicio));
    dialogo.showModal();
}

function confirmarEliminarEjercicio(ejercicio) {
    abrirFormulario("¿Eliminar " + ejercicio.orden + ". " + ejercicio.nombre + "?",
        "eliminar-ejercicio", "Confirmar eliminación");
    campos.textContent = "Se eliminará este ejercicio del entrenamiento junto con sus series.";
    if (ejercicio.numeroSuperset !== 0) {
        campos.textContent += " Se deshará el superset y el otro ejercicio conservará sus series.";
    }
    agregarCampo("posicion", ejercicio.orden);
}

function abrirSerie(ejercicio, serie) {
    const numero = serie ? serie.numero : ejercicio.series.length + 1;
    const titulo = "Serie " + numero + " · " + ejercicio.nombre;
    abrirFormulario(titulo, serie ? "editar-serie" : "series", serie ? "Guardar cambios" : "Guardar serie", "form-serie");
    agregarCampo("posicion", ejercicio.orden);
    const valores = serie || ejercicio.series[ejercicio.series.length - 1];
    if (valores) {
        formulario.elements.peso.value = valores.peso;
        formulario.elements.repeticiones.value = valores.repeticiones;
        formulario.elements.descanso.value = valores.descanso;
    }
    if (serie) {
        agregarCampo("numero", numero);
        const eliminar = document.createElement("button");
        eliminar.type = "button";
        eliminar.className = "eliminar";
        eliminar.textContent = "Eliminar serie";
        eliminar.addEventListener("click", () => confirmarEliminacion(ejercicio, serie));
        campos.append(eliminar);
    }
    dialogo.showModal();
}

function confirmarEliminacion(ejercicio, serie) {
    abrirFormulario("¿Eliminar la serie " + serie.numero + " de " + ejercicio.nombre + "?",
        "eliminar-serie", "Confirmar eliminación");
    campos.textContent = serie.peso.toLocaleString("es-ES") + " kg · " + serie.repeticiones
        + " rep. · " + serie.descanso + " s de descanso";
    agregarCampo("posicion", ejercicio.orden);
    agregarCampo("numero", serie.numero);
}

function abrirSuperset() {
    abrirFormulario("Crear superset", "supersets", "Agrupar", "form-superset");
    const sesion = entrenamientos.find(sesion => sesion.id === Number(selector.value));
    for (const ejercicio of sesion.ejercicios) {
        if (ejercicio.numeroSuperset === 0) {
            const nombre = ejercicio.orden + ". " + ejercicio.nombre;
            formulario.elements.primero.add(new Option(nombre, ejercicio.orden));
            formulario.elements.segundo.add(new Option(nombre, ejercicio.orden));
        }
    }
    formulario.elements.segundo.selectedIndex = 1;
    dialogo.showModal();
}

function guardarEnAndroid(ruta, datos) {
    const id = Number(datos.get("entrenamiento"));
    switch (ruta) {
        case "crear-catalogo":
            return android.crearEjercicioCatalogo(datos.get("nombre"), datos.get("grupoMuscular"));
        case "editar-catalogo":
            return android.editarEjercicioCatalogo(Number(datos.get("ejercicio")), datos.get("nombre"),
                datos.get("grupoMuscular"));
        case "eliminar-catalogo":
            return android.eliminarEjercicioCatalogo(Number(datos.get("ejercicio")));
        case "entrenamientos":
            return android.crearEntrenamiento(datos.get("nombre"));
        case "editar-entrenamiento":
            return android.editarEntrenamiento(id, datos.get("nombre"), datos.get("fecha"));
        case "eliminar-entrenamiento":
            return android.eliminarEntrenamiento(id);
        case "ejercicios":
            return android.agregarEjercicio(id, Number(datos.get("ejercicio")),
                datos.get("nombre"), datos.get("grupoMuscular"));
        case "editar-ejercicio":
            return android.editarEjercicio(id, Number(datos.get("posicion")), Number(datos.get("ejercicio")),
                Number(datos.get("nuevaPosicion") || datos.get("posicion")));
        case "eliminar-ejercicio":
            return android.eliminarEjercicio(id, Number(datos.get("posicion")));
        case "series":
            return android.registrarSerie(id, Number(datos.get("posicion")), datos.get("peso"),
                datos.get("repeticiones"), datos.get("descanso"));
        case "editar-serie":
            return android.editarSerie(id, Number(datos.get("posicion")), Number(datos.get("numero")),
                datos.get("peso"), datos.get("repeticiones"), datos.get("descanso"));
        case "eliminar-serie":
            return android.eliminarSerie(id, Number(datos.get("posicion")), Number(datos.get("numero")));
        case "supersets":
            return android.crearSuperset(id, Number(datos.get("primero")), Number(datos.get("segundo")));
        case "deshacer-superset":
            return android.deshacerSuperset(id, Number(datos.get("superset")));
    }
}

async function guardarCambios(evento) {
    evento.preventDefault();
    if (guardar.disabled) return;
    guardar.disabled = true;
    errorFormulario.textContent = "";
    try {
        const ruta = formulario.dataset.ruta;
        const datos = new URLSearchParams(new FormData(formulario));
        datos.set("entrenamiento", selector.value);
        let resultado;
        if (android) {
            resultado = JSON.parse(guardarEnAndroid(ruta, datos));
        } else {
            datos.set("version", version);
            const respuesta = await fetch("/api/" + ruta, {
                method: "POST",
                headers: { "X-GymApp": "web" },
                body: datos
            });
            resultado = await respuesta.json();
        }
        if (resultado.error) {
            errorFormulario.textContent = resultado.error;
            return;
        }
        dialogo.close();
        mostrarDatos(resultado.datos, resultado.id);
        if (datos.has("posicion") && ruta !== "eliminar-ejercicio") {
            const posicion = Number(datos.get("nuevaPosicion") || datos.get("posicion"));
            lista.querySelectorAll("details")[posicion - 1].scrollIntoView({ block: "nearest" });
        }
    } catch (error) {
        errorFormulario.textContent = android
            ? "No se pudo guardar el cambio."
            : "No se pudo confirmar el cambio. Comprueba la conexión y pulsa Actualizar.";
    } finally {
        guardar.disabled = false;
    }
}

function actualizarBoton() {
    alternar.textContent = lista.querySelector("details[open]") ? "Contraer todo" : "Expandir todo";
}

alternar.addEventListener("click", () => {
    const abrir = !lista.querySelector("details[open]");
    for (const detalle of lista.querySelectorAll("details")) {
        detalle.open = abrir;
    }
    actualizarBoton();
});

selector.addEventListener("change", () => mostrarEntrenamiento(Number(selector.value)));
actualizar.addEventListener("click", cargarEntrenamientos);
document.getElementById("nuevo").addEventListener("click", () => {
    abrirFormulario("Nuevo entrenamiento", "entrenamientos", "Crear entrenamiento", "form-entrenamiento");
    dialogo.showModal();
});
document.getElementById("anadir").addEventListener("click", abrirEjercicio);
agrupar.addEventListener("click", abrirSuperset);
document.getElementById("cerrar").addEventListener("click", () => dialogo.close());
formulario.addEventListener("submit", guardarCambios);
if (android) {
    document.body.classList.add("android");
    abrirCatalogo.addEventListener("click", cambiarVista);
    nuevoCatalogo.addEventListener("click", () => abrirFormularioCatalogo());
    const editar = document.getElementById("editar-entrenamiento");
    editar.hidden = false;
    editar.addEventListener("click", editarEntrenamiento);
    document.getElementById("sin-ejercicios").textContent = "Pulsa + Ejercicio para añadir el primero de esta sesión.";
}
cargarEntrenamientos();
