package com.acerlong.acerlong_vws.auditoria;

import com.acerlong.acerlong_vws.common.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Bitacora de operaciones criticas (RF025). */
@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository repo;

    @Transactional
    public void registrar(String accion, String entidad, String detalle) {
        Auditoria a = new Auditoria();
        a.setUsuario(SecurityUtils.usuarioActual());
        a.setAccion(accion);
        a.setEntidad(entidad);
        a.setDetalle(detalle != null && detalle.length() > 1000 ? detalle.substring(0, 1000) : detalle);
        a.setFecha(LocalDateTime.now());
        repo.save(a);
    }
}
