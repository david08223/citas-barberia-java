const API_URL = "http://localhost:7070/api/citas";

const form = document.getElementById("cita-form");
const tablaCitas = document.getElementById("tabla-citas");
const mensajeEl = document.getElementById("mensaje");
const btnLimpiar = document.getElementById("btn-limpiar");
const btnBuscar = document.getElementById("btn-buscar");
const btnListar = document.getElementById("btn-listar");

function mostrarMensaje(texto, esError = false) {
  mensajeEl.textContent = texto ? `[${esError ? "CLASH / ERR" : "MIC CHECK"}] ${texto}` : "";
  mensajeEl.style.color = esError ? "#f87171" : "#4ade80";
}

function normalizarHora(hora) {
  return hora.length === 5 ? `${hora}:00` : hora;
}

function obtenerDatosFormulario() {
  return {
    idCita: document.getElementById("idCita").value ? Number(document.getElementById("idCita").value) : null,
    idCliente: Number(document.getElementById("idCliente").value),
    idBarbero: Number(document.getElementById("idBarbero").value),
    idServicio: Number(document.getElementById("idServicio").value),
    fechaCita: document.getElementById("fechaCita").value,
    horaCita: normalizarHora(document.getElementById("horaCita").value),
    estadoCita: document.getElementById("estadoCita").value,
  };
}

function limpiarFormulario() {
  form.reset();
  document.getElementById("idCita").value = "";
}

function renderizarCitas(lista) {
  tablaCitas.innerHTML = "";

  if (!Array.isArray(lista) || lista.length === 0) {
    tablaCitas.innerHTML = `<tr><td colspan="8">No hay sesiones en el lineup.</td></tr>`;
    return;
  }

  lista.forEach((cita) => {
    const fila = document.createElement("tr");
    fila.innerHTML = `
      <td>#${cita.idCita}</td>
      <td>${cita.idCliente}</td>
      <td>${cita.idBarbero}</td>
      <td>${cita.idServicio}</td>
      <td>${cita.fechaCita}</td>
      <td>${cita.horaCita}</td>
      <td>${cita.estadoCita}</td>
      <td>
        <button type="button" class="secondary" onclick="cargarParaEditar(${cita.idCita})">Edit</button>
        <button type="button" class="danger" onclick="eliminarCita(${cita.idCita})">Drop</button>
      </td>
    `;
    tablaCitas.appendChild(fila);
  });
}

async function listarCitas() {
  try {
    const res = await fetch(API_URL);
    if (!res.ok) throw new Error("No se pudo cargar el lineup desde el servidor.");
    const data = await res.json();
    renderizarCitas(data);
  } catch (err) {
    mostrarMensaje(err.message, true);
  }
}

window.cargarParaEditar = async function (id) {
  try {
    const res = await fetch(`${API_URL}/${id}`);
    if (!res.ok) throw new Error("Sesión no encontrada.");
    const cita = await res.json();

    document.getElementById("idCita").value = cita.idCita;
    document.getElementById("idCliente").value = cita.idCliente;
    document.getElementById("idBarbero").value = cita.idBarbero;
    document.getElementById("idServicio").value = cita.idServicio;
    document.getElementById("fechaCita").value = cita.fechaCita;
    document.getElementById("horaCita").value = cita.horaCita;
    document.getElementById("estadoCita").value = cita.estadoCita;
    mostrarMensaje(`Editando sesión #${cita.idCita}`);
  } catch (err) {
    mostrarMensaje(err.message, true);
  }
};

window.eliminarCita = async function (id) {
  try {
    const res = await fetch(`${API_URL}/${id}`, { method: "DELETE" });
    const data = await res.json();
    if (!res.ok) throw new Error(data.mensaje || "No se pudo eliminar la sesión.");
    mostrarMensaje(data.mensaje || "Sesión eliminada del lineup.");
    await listarCitas();
  } catch (err) {
    mostrarMensaje(err.message, true);
  }
};

form.addEventListener("submit", async (e) => {
  e.preventDefault();
  const datos = obtenerDatosFormulario();
  const esEdicion = Boolean(datos.idCita);

  try {
    const res = await fetch(esEdicion ? `${API_URL}/${datos.idCita}` : API_URL, {
      method: esEdicion ? "PUT" : "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(datos),
    });

    const data = await res.json();
    if (!res.ok) {
      throw new Error(data.mensaje || "Choque de horario o error al guardar.");
    }

    mostrarMensaje(data.mensaje || (esEdicion ? "Sesión actualizada." : "Sesión agendada en el lineup."));
    limpiarFormulario();
    await listarCitas();
  } catch (err) {
    mostrarMensaje(err.message, true);
  }
});

btnBuscar.addEventListener("click", async () => {
  const id = document.getElementById("buscar-id").value;
  if (!id) {
    mostrarMensaje("Escribe un ID para buscar en el lineup.", true);
    return;
  }

  try {
    const res = await fetch(`${API_URL}/${id}`);
    if (!res.ok) throw new Error("Sesión no encontrada.");
    const cita = await res.json();
    renderizarCitas([cita]);
    mostrarMensaje(`Sesión #${cita.idCita} encontrada.`);
  } catch (err) {
    mostrarMensaje(err.message, true);
  }
});

btnListar.addEventListener("click", listarCitas);
btnLimpiar.addEventListener("click", () => {
  limpiarFormulario();
  mostrarMensaje("");
});

listarCitas();
const BARBEROS_CREW = [
  {
    idBarbero: 1,
    nombre: "MC Fade",
    especialidad: "Skin Fade & Freestyle",
    telefono: "+57 300 123 4567",
    correo: "mcfade@barberstyle.co",
    instagram: "https://instagram.com/mcfade.cuts",
    handle: "@mcfade.cuts",
  },
  {
    idBarbero: 2,
    nombre: "Killa Razor",
    especialidad: "Razor Lineup & Beard",
    telefono: "+57 310 765 4321",
    correo: "killarazor@barberstyle.co",
    instagram: "https://instagram.com/killarazor.barber",
    handle: "@killarazor.barber",
  },
];

const ICONS = {
  phone: `
    <svg class="icon-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"></path>
    </svg>
  `,
  mail: `
    <svg class="icon-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      <rect width="20" height="16" x="2" y="4" rx="2"></rect>
      <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7"></path>
    </svg>
  `,
  instagram: `
    <svg class="icon-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      <rect width="20" height="20" x="2" y="2" rx="5" ry="5"></rect>
      <path d="M16 11.37A4 4 0 1 1 12.63 8 4 4 0 0 1 16 11.37z"></path>
      <line x1="17.5" x2="17.51" y1="6.5" y2="6.5"></line>
    </svg>
  `,
};

function renderizarBarberosCrew() {
  const grid = document.getElementById("barbers-grid");
  if (!grid) return;

  grid.innerHTML = BARBEROS_CREW.map((b) => {
    const telHref = `tel:${b.telefono.replace(/[^+\d]/g, "")}`;
    return `
      <article class="barber-card">
        <div class="barber-top">
          <span class="barber-name">${b.nombre}</span>
          <span class="barber-id">BARBER #${b.idBarbero}</span>
        </div>
        <p class="barber-role">${b.especialidad}</p>
        <ul class="barber-contact">
          <li>
            <a class="contact-link" href="${telHref}">
              ${ICONS.phone}
              <span>${b.telefono}</span>
            </a>
          </li>
          <li>
            <a class="contact-link" href="mailto:${b.correo}">
              ${ICONS.mail}
              <span>${b.correo}</span>
            </a>
          </li>
          <li>
            <a class="contact-link" href="${b.instagram}" target="_blank" rel="noopener noreferrer">
              ${ICONS.instagram}
              <span>${b.handle}</span>
            </a>
          </li>
        </ul>
      </article>
    `;
  }).join("");
  const BARBEROS_CREW = [
  {
    idBarbero: 1,
    nombre: "MC Fade",
    especialidad: "Skin Fade & Freestyle",
    telefono: "+57 300 123 4567",
    correo: "mcfade@barberstyle.co",
    instagram: "https://instagram.com/mcfade.cuts",
    handle: "@mcfade.cuts",
  },
  {
    idBarbero: 2,
    nombre: "Killa Razor",
    especialidad: "Razor Lineup & Beard",
    telefono: "+57 310 765 4321",
    correo: "killarazor@barberstyle.co",
    instagram: "https://instagram.com/killarazor.barber",
    handle: "@killarazor.barber",
  },
];
}

renderizarBarberosCrew();