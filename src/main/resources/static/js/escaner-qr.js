// Lector QR con la camara del dispositivo (html5-qrcode).
// Botones: <button type="button" data-qr-target="inputId" data-qr-submit="true">
(function () {
    let scanner = null;
    let target = null;
    let autoSubmit = false;
    const modalEl = document.getElementById('qrModal');
    if (!modalEl) return;
    const modal = new bootstrap.Modal(modalEl);

    document.querySelectorAll('[data-qr-target]').forEach(btn => {
        btn.addEventListener('click', () => {
            target = document.getElementById(btn.dataset.qrTarget);
            autoSubmit = btn.dataset.qrSubmit === 'true';
            modal.show();
        });
    });

    modalEl.addEventListener('shown.bs.modal', () => {
        scanner = new Html5Qrcode('qrReader');
        scanner.start({facingMode: 'environment'}, {fps: 10, qrbox: 220}, texto => {
            if (target) {
                target.value = texto.trim().toUpperCase();
                target.classList.add('is-valid');
            }
            modal.hide();
            if (autoSubmit && target && target.form) {
                // envia solo si todos los campos requeridos estan completos
                if (target.form.checkValidity()) target.form.submit();
                else {
                    const vacio = target.form.querySelector('input[required]:invalid');
                    if (vacio) vacio.focus();
                }
            }
        }).catch(err => {
            document.getElementById('qrReader').innerHTML =
                '<div class="alert alert-warning mb-0">No se pudo abrir la cámara: ' + err + '</div>';
        });
    });

    modalEl.addEventListener('hidden.bs.modal', () => {
        if (scanner) {
            scanner.stop().catch(() => {}).finally(() => { scanner.clear(); scanner = null; });
        }
    });
})();
