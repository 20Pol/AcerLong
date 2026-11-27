const guia = document.querySelector('#guia-inicio');
const abrirGuia = document.querySelector('#abrir-guia');

if (guia && abrirGuia && typeof guia.showModal === 'function') {
    const pasos = [...guia.querySelectorAll('[data-paso-guia]')];
    const anterior = guia.querySelector('#guia-anterior');
    const siguiente = guia.querySelector('#guia-siguiente');
    const progreso = guia.querySelector('#guia-progreso');
    const titulo = guia.querySelector('#guia-titulo');
    const clave = `acerlong.guia.v1.${guia.dataset.usuario}`;
    let paso = 0;

    function mostrarPaso(indice) {
        paso = indice;
        pasos.forEach((seccion, posicion) => { seccion.hidden = posicion !== paso; });
        progreso.textContent = `Paso ${paso + 1} de ${pasos.length}`;
        anterior.disabled = paso === 0;
        siguiente.textContent = paso === pasos.length - 1 ? 'Finalizar' : 'Siguiente';
    }

    function abrir() {
        mostrarPaso(0);
        guia.showModal();
        titulo.focus();
    }

    abrirGuia.hidden = false;
    abrirGuia.addEventListener('click', abrir);
    guia.querySelector('#cerrar-guia').addEventListener('click', () => guia.close());
    anterior.addEventListener('click', () => mostrarPaso(paso - 1));
    siguiente.addEventListener('click', () => {
        if (paso === pasos.length - 1) guia.close();
        else mostrarPaso(paso + 1);
    });

    try {
        if (!localStorage.getItem(clave)) {
            abrir();
            localStorage.setItem(clave, 'vista');
        }
    } catch {
        // La guía sigue disponible desde el botón cuando el navegador bloquea el almacenamiento.
    }
}
