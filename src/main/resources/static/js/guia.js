const MODULOS_GUIA = {
    panel: {
        titulo: 'Panel principal',
        pasos: [
            ['Consulta las métricas', 'Revisa el stock crítico, la ocupación y los indicadores operativos del almacén.'],
            ['Usa «Por hacer»', 'La barra superior agrupa las tareas pendientes disponibles para tu rol y te lleva directamente al módulo correspondiente.'],
            ['Navega por los reportes', 'Desde los módulos de salida y inventario puedes consultar información operativa detallada.']
        ]
    },
    recepciones: {
        titulo: 'Recepciones',
        pasos: [
            ['Registra una recepción', 'Pulsa «Nueva recepción», selecciona el proveedor y registra los datos del arribo.'],
            ['Realiza el pesaje', 'Ingresa el peso bruto y la tara para obtener el peso neto y confirmar la conciliación.'],
            ['Agrega lotes y etiqueta', 'Desde el detalle crea los lotes recibidos y utiliza la opción de etiquetas para imprimir sus códigos QR.'],
            ['Cierra la recepción', 'Finaliza el proceso solo cuando todos los pesos y lotes estén registrados correctamente.']
        ]
    },
    ubicaciones: {
        titulo: 'Ubicar lotes',
        pasos: [
            ['Selecciona un lote', 'Busca un lote pendiente de ubicación desde la lista disponible.'],
            ['Revisa las sugerencias', 'El sistema muestra ubicaciones compatibles según zona, capacidad y tipo de producto.'],
            ['Confirma con QR', 'Escanea o escribe la ubicación seleccionada y confirma la operación.'],
            ['Verifica el movimiento', 'Comprueba que el lote quede registrado en Stock y en el Kárdex.']
        ]
    },
    traslado: {
        titulo: 'Traslados',
        pasos: [
            ['Escoge el lote', 'Selecciona el lote que deseas mover y revisa su ubicación actual.'],
            ['Busca una ubicación destino', 'Confirma que la ubicación tenga espacio y sea compatible con el producto.'],
            ['Confirma el traslado', 'Completa la operación y revisa el nuevo movimiento en el inventario.']
        ]
    },
    pedidos: {
        titulo: 'Pedidos',
        pasos: [
            ['Crea o importa pedidos', 'Puedes registrar uno manualmente o utilizar «Importar CSV» con el formato indicado.'],
            ['Revisa el detalle', 'Verifica cliente, productos, cantidades y estado antes de generar la preparación.'],
            ['Genera el picking', 'Cuando el pedido esté confirmado, crea la orden de picking para reservar el stock.']
        ]
    },
    picking: {
        titulo: 'Picking',
        pasos: [
            ['Abre una orden pendiente', 'Selecciona una orden de picking generada desde Pedidos.'],
            ['Escanea ubicación y lote', 'Lee primero el QR de la ubicación y luego el QR del lote indicado.'],
            ['Confirma cada tarea', 'Repite el proceso hasta completar todas las tareas de la orden.'],
            ['Continúa en Despachos', 'Una vez terminado el picking, el pedido queda preparado para la salida.']
        ]
    },
    despachos: {
        titulo: 'Despachos',
        pasos: [
            ['Selecciona un pedido listo', 'Elige un pedido cuyo picking haya sido completado.'],
            ['Registra el despacho', 'Indica transportista, guía y datos requeridos por la operación de salida.'],
            ['Realiza el pesaje de salida', 'Completa el control de peso si corresponde al flujo configurado.'],
            ['Consulta la guía', 'Abre la guía imprimible y verifica que los datos estén correctos.']
        ]
    },
    stock: {
        titulo: 'Stock',
        pasos: [
            ['Consulta existencias', 'Revisa el saldo disponible, reservado y físico de cada producto o lote.'],
            ['Filtra los resultados', 'Utiliza los filtros y búsquedas disponibles para localizar rápidamente una existencia.'],
            ['Revisa el detalle', 'Desde los enlaces del resultado accede al lote o a su trazabilidad.']
        ]
    },
    kardex: {
        titulo: 'Kárdex',
        pasos: [
            ['Consulta los movimientos', 'Revisa entradas, salidas y traslados registrados en el inventario.'],
            ['Filtra por producto o lote', 'Reduce los resultados según la operación que quieras auditar.'],
            ['Exporta el reporte', 'Utiliza la opción CSV para descargar la información visible.']
        ]
    },
    trazabilidad: {
        titulo: 'Trazabilidad',
        pasos: [
            ['Ingresa el código', 'Escribe el código del lote o escanéalo si el módulo lo permite.'],
            ['Revisa el recorrido', 'Consulta recepción, ubicaciones, movimientos y despachos asociados al lote.'],
            ['Verifica documentos', 'Utiliza la información para identificar dónde y cuándo ocurrió cada operación.']
        ]
    },
    conteos: {
        titulo: 'Conteo cíclico',
        pasos: [
            ['Crea o abre un conteo', 'Selecciona una zona o grupo de ubicaciones que requiera auditoría.'],
            ['Registra las cantidades', 'Cuenta físicamente cada ubicación y registra las diferencias encontradas.'],
            ['Envía para aprobación', 'Presenta los ajustes al jefe o administrador responsable.'],
            ['Aprueba con criterio', 'Revisa diferencias, justificación y movimientos antes de aplicar los ajustes.']
        ]
    },
    reportes: {
        titulo: 'Reportes',
        pasos: [
            ['Selecciona el reporte', 'Elige stock, despachos u otro indicador disponible.'],
            ['Aplica filtros', 'Define fechas o criterios para limitar la información mostrada.'],
            ['Analiza y exporta', 'Revisa las cifras y utiliza las opciones de descarga o impresión.']
        ]
    },
    productos: {
        titulo: 'Maestro de productos',
        pasos: [
            ['Busca un producto', 'Localiza un producto por código, descripción o familia.'],
            ['Crea o edita', 'Completa nombre, unidad, familia y demás datos maestros.'],
            ['Revisa dependencias', 'Confirma que el producto tenga correctamente configuradas sus reglas de almacenamiento.']
        ]
    },
    zonas: {
        titulo: 'Maestro de zonas',
        pasos: [
            ['Consulta las zonas', 'Revisa las zonas, familias admitidas y ubicaciones asociadas.'],
            ['Crea o edita una zona', 'Define su nombre, tipo y características operativas.'],
            ['Administra ubicaciones', 'Desde este módulo puedes relacionar la zona con racks y posiciones.']
        ]
    },
    maestrosUbicaciones: {
        titulo: 'Maestro de ubicaciones',
        pasos: [
            ['Busca una ubicación', 'Filtra por zona, código o estado.'],
            ['Crea o actualiza', 'Define código, zona, capacidad y características de la ubicación.'],
            ['Imprime su QR', 'Usa la opción de etiquetas para generar el código que se escaneará en operaciones.']
        ]
    },
    clientes: {
        titulo: 'Maestro de clientes',
        pasos: [
            ['Consulta clientes', 'Busca por nombre, documento o razón social.'],
            ['Crea o edita', 'Mantén actualizados los datos de facturación y contacto.'],
            ['Usa el cliente en pedidos', 'Los datos registrados estarán disponibles al crear o importar pedidos.']
        ]
    },
    transportistas: {
        titulo: 'Maestro de transportistas',
        pasos: [
            ['Consulta transportistas', 'Revisa la información de empresas y conductores disponibles.'],
            ['Crea o actualiza', 'Mantén vigentes documentos, teléfonos y datos de identificación.'],
            ['Úsalo en despachos', 'Selecciona el transportista desde el flujo de despacho correspondiente.']
        ]
    },
    usuarios: {
        titulo: 'Administración de usuarios',
        pasos: [
            ['Consulta los usuarios', 'Revisa usuario, nombre, rol y estado de acceso.'],
            ['Crea o edita', 'Asigna un rol y una contraseña según las funciones que realizará la persona.'],
            ['Desactiva si corresponde', 'Evita eliminar historiales: desactiva los usuarios que ya no deben ingresar.']
        ]
    },
    auditoria: {
        titulo: 'Auditoría',
        pasos: [
            ['Consulta los registros', 'Revisa usuario, fecha, acción y entidad relacionada con cada evento.'],
            ['Filtra la información', 'Busca por módulo, usuario o acción para investigar una operación.'],
            ['Utiliza como respaldo', 'La auditoría permite rastrear cambios y actividades realizadas en el sistema.']
        ]
    }
};

function detectarModulo(ruta) {
    if (ruta === '/panel' || ruta === '/') return 'panel';
    if (ruta.startsWith('/recepciones')) return 'recepciones';
    if (ruta.startsWith('/ubicaciones/traslado')) return 'traslado';
    if (ruta.startsWith('/ubicaciones')) return 'ubicaciones';
    if (ruta.startsWith('/pedidos')) return 'pedidos';
    if (ruta.startsWith('/picking')) return 'picking';
    if (ruta.startsWith('/despachos')) return 'despachos';
    if (ruta.startsWith('/inventario/trazabilidad')) return 'trazabilidad';
    if (ruta.startsWith('/inventario/kardex')) return 'kardex';
    if (ruta.startsWith('/inventario/stock')) return 'stock';
    if (ruta.startsWith('/conteos')) return 'conteos';
    if (ruta.startsWith('/reportes')) return 'reportes';
    if (ruta.startsWith('/maestros/productos')) return 'productos';
    if (ruta.startsWith('/maestros/zonas')) return 'zonas';
    if (ruta.startsWith('/maestros/ubicaciones')) return 'maestrosUbicaciones';
    if (ruta.startsWith('/maestros/clientes')) return 'clientes';
    if (ruta.startsWith('/maestros/transportistas')) return 'transportistas';
    if (ruta.startsWith('/admin/usuarios')) return 'usuarios';
    if (ruta.startsWith('/admin/auditoria')) return 'auditoria';
    return null;
}

const dialogo = document.querySelector('#guia-inicio');
const abrirGuia = document.querySelector('#abrir-guia');

if (dialogo && abrirGuia && typeof dialogo.showModal === 'function') {
    const progreso = dialogo.querySelector('#guia-progreso');
    const titulo = dialogo.querySelector('#guia-titulo');
    const listaPasos = dialogo.querySelector('#guia-pasos');
    const anterior = dialogo.querySelector('#guia-anterior');
    const siguiente = dialogo.querySelector('#guia-siguiente');
    let pasos = [];
    let paso = 0;
    let moduloActual = null;
    const usuario = dialogo.dataset.usuario;

    function mostrarPaso(indice) {
        paso = indice;
        [...listaPasos.children].forEach((seccion, posicion) => {
            seccion.hidden = posicion !== paso;
        });
        progreso.textContent = `Paso ${paso + 1} de ${pasos.length}`;
        anterior.disabled = paso === 0;
        siguiente.textContent = paso === pasos.length - 1 ? 'Finalizar' : 'Siguiente';
    }

    function prepararModulo(modulo) {
        const configuracion = MODULOS_GUIA[modulo];
        if (!configuracion) return false;

        moduloActual = modulo;
        pasos = configuracion.pasos;
        titulo.textContent = configuracion.titulo;
        abrirGuia.setAttribute('aria-label', `Abrir guía de ${configuracion.titulo}`);
        abrirGuia.title = `Guía de ${configuracion.titulo}`;
        listaPasos.replaceChildren();

        pasos.forEach(([encabezado, descripcion]) => {
            const seccion = document.createElement('section');
            const h3 = document.createElement('h3');
            const p = document.createElement('p');
            h3.className = 'h6 fw-bold';
            h3.textContent = encabezado;
            p.textContent = descripcion;
            seccion.append(h3, p);
            listaPasos.appendChild(seccion);
        });

        mostrarPaso(0);
        abrirGuia.hidden = false;
        return true;
    }

    function abrir(manual = true) {
        if (prepararModulo(moduloActual)) {
            dialogo.showModal();
            titulo.focus();
        }
    }

    moduloActual = detectarModulo(window.location.pathname);
    if (moduloActual) {
        prepararModulo(moduloActual);

        try {
            const clave = `acerlong.guia.modulo.v1.${usuario}.${moduloActual}`;
            if (!localStorage.getItem(clave)) {
                dialogo.showModal();
                localStorage.setItem(clave, 'vista');
                titulo.focus();
            }
        } catch {
            // El botón manual sigue disponible si el almacenamiento está bloqueado.
        }
    }

    abrirGuia.addEventListener('click', () => abrir(true));
    dialogo.querySelector('#cerrar-guia').addEventListener('click', () => dialogo.close());
    anterior.addEventListener('click', () => mostrarPaso(paso - 1));
    siguiente.addEventListener('click', () => {
        if (paso === pasos.length - 1) dialogo.close();
        else mostrarPaso(paso + 1);
    });
}
