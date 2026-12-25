// Datos de ejemplo con los mismos campos que usa el modelo de GymApp.
const entrenamientos = [
    {
        id: 1, nombre: "Torso", fecha: "2026-12-23",
        ejercicios: [
            {
                orden: 1, nombre: "Press banca", numeroSuperset: 1,
                series: [
                    { numero: 1, peso: 60, repeticiones: 10, descanso: 0 },
                    { numero: 2, peso: 62.5, repeticiones: 8, descanso: 0 },
                    { numero: 3, peso: 65, repeticiones: 6, descanso: 0 }
                ]
            },
            {
                orden: 2, nombre: "Remo con barra", numeroSuperset: 1,
                series: [
                    { numero: 1, peso: 50, repeticiones: 10, descanso: 90 },
                    { numero: 2, peso: 52.5, repeticiones: 8, descanso: 90 },
                    { numero: 3, peso: 55, repeticiones: 8, descanso: 120 }
                ]
            },
            {
                orden: 3, nombre: "Press militar", numeroSuperset: 0,
                series: [
                    { numero: 1, peso: 30, repeticiones: 10, descanso: 60 },
                    { numero: 2, peso: 32.5, repeticiones: 8, descanso: 90 },
                    { numero: 3, peso: 35, repeticiones: 6, descanso: 90 }
                ]
            }
        ]
    },
    {
        id: 2, nombre: "Pierna", fecha: "2026-12-21",
        ejercicios: [
            {
                orden: 1, nombre: "Sentadilla", numeroSuperset: 0,
                series: [
                    { numero: 1, peso: 75, repeticiones: 10, descanso: 90 },
                    { numero: 2, peso: 80, repeticiones: 8, descanso: 120 },
                    { numero: 3, peso: 85, repeticiones: 6, descanso: 120 }
                ]
            },
            {
                orden: 2, nombre: "Peso muerto rumano", numeroSuperset: 0,
                series: [
                    { numero: 1, peso: 60, repeticiones: 10, descanso: 90 },
                    { numero: 2, peso: 65, repeticiones: 8, descanso: 90 }
                ]
            },
            { orden: 3, nombre: "Zancadas", numeroSuperset: 0, series: [] }
        ]
    },
    {
        id: 3, nombre: "Brazos", fecha: "2026-12-19",
        ejercicios: [
            {
                orden: 1, nombre: "Curl con mancuernas", numeroSuperset: 1,
                series: [
                    { numero: 1, peso: 12.5, repeticiones: 12, descanso: 0 },
                    { numero: 2, peso: 12.5, repeticiones: 10, descanso: 0 }
                ]
            },
            {
                orden: 2, nombre: "Fondos", numeroSuperset: 1,
                series: [
                    { numero: 1, peso: 0, repeticiones: 10, descanso: 60 },
                    { numero: 2, peso: 0, repeticiones: 8, descanso: 60 }
                ]
            },
            {
                orden: 3, nombre: "Curl martillo", numeroSuperset: 2,
                series: [{ numero: 1, peso: 10, repeticiones: 12, descanso: 0 }]
            },
            {
                orden: 4, nombre: "Extensión de tríceps", numeroSuperset: 2,
                series: [{ numero: 1, peso: 20, repeticiones: 12, descanso: 60 }]
            }
        ]
    }
];

const sesiones = document.getElementById("sesiones");
const selector = document.getElementById("selector");
const lista = document.getElementById("ejercicios");
const alternar = document.getElementById("alternar");
const plantilla = document.getElementById("plantilla-ejercicio");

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

function crearSelector() {
    const plantillaSesion = document.getElementById("plantilla-sesion");
    for (const sesion of entrenamientos) {
        const boton = plantillaSesion.content.firstElementChild.cloneNode(true);
        boton.value = sesion.id;
        const fecha = new Date(sesion.fecha + "T00:00:00");
        boton.querySelector(".dia strong").textContent = fecha.getDate();
        boton.querySelector(".dia span").textContent = fecha.toLocaleDateString("es-ES", { month: "short" });
        boton.querySelector(".info strong").textContent = sesion.nombre;
        boton.querySelector("small").textContent =
            sesion.ejercicios.length + " ejercicios · " + contarSeries(sesion.ejercicios) + " series";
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
    const cantidad = ejercicio.series.length;
    detalle.querySelector(".cantidad").textContent = cantidad + (cantidad === 1 ? " serie" : " series");
    detalle.querySelector("table").hidden = cantidad === 0;
    detalle.querySelector(".vacio").hidden = cantidad !== 0;

    const tabla = detalle.querySelector("tbody");
    for (const serie of ejercicio.series) {
        const fila = tabla.insertRow();
        fila.insertCell().textContent = serie.numero;
        fila.insertCell().textContent = serie.peso.toLocaleString("es-ES") + " kg";
        fila.insertCell().textContent = serie.repeticiones;
        fila.insertCell().textContent = serie.descanso + " s";
    }
    detalle.addEventListener("toggle", actualizarBoton);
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
    const totales = document.getElementById("totales");
    totales.replaceChildren();
    const datos = [
        [sesion.ejercicios.length, "Ejercicios"],
        [contarSeries(sesion.ejercicios), "Series"],
        [supersets, supersets === 1 ? "Superset" : "Supersets"]
    ];
    for (const [valor, etiqueta] of datos) {
        const bloque = document.createElement("div");
        const cifra = document.createElement("strong");
        cifra.textContent = valor;
        bloque.append(cifra, etiqueta);
        totales.append(bloque);
    }
    actualizarBoton();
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
crearSelector();
mostrarEntrenamiento(entrenamientos[0].id);
