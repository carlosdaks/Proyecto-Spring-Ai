async function buscarRespuesta() {
    const pregunta = document.getElementById('preguntaInput').value;
    const divRespuesta = document.getElementById('respuesta');

    // Leemos qué agente ha seleccionado el usuario
    const rutaSeleccionada = document.getElementById('modoSeleccionado').value;

    if (!pregunta) {
        alert("Por favor, escribe algo primero.");
        return;
    }

    // Le ponemos texto de carga animado
    divRespuesta.innerHTML = "<pre>Pensando y trabajando...</pre>";

    try {
        // Hacemos la petición a la ruta que hemos elegido en el desplegable
        const response = await fetch(rutaSeleccionada + '?mensaje=' + encodeURIComponent(pregunta));
        const texto = await response.text();

        // Lo metemos en una etiqueta <pre> para que respete los saltos de línea del código
        divRespuesta.innerHTML = "<pre>" + texto + "</pre>";
    } catch (error) {
        divRespuesta.innerHTML = "<pre>Error al conectar con el servidor.</pre>";
    }
}