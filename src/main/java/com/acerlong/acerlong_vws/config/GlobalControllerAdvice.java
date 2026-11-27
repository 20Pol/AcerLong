package com.acerlong.acerlong_vws.config;

import com.acerlong.acerlong_vws.common.SecurityUtils;
import com.acerlong.acerlong_vws.panel.Pendientes;
import com.acerlong.acerlong_vws.panel.PendientesService;
import com.acerlong.acerlong_vws.seguridad.Usuario;
import com.acerlong.acerlong_vws.seguridad.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Datos comunes para el layout: ruta actual (menu activo) y usuario conectado. */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalControllerAdvice {

    private final UsuarioRepository usuarios;
    private final PendientesService pendientesService;

    @ModelAttribute("currentUri")
    public String currentUri(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual() {
        String u = SecurityUtils.usuarioActual();
        return "sistema".equals(u) ? null : usuarios.findByUsername(u).orElse(null);
    }

    /** Tareas pendientes para la barra superior y los contadores del menu. */
    @ModelAttribute("pendientes")
    public Pendientes pendientes() {
        if ("sistema".equals(SecurityUtils.usuarioActual())) return new Pendientes();
        return pendientesService.calcular();
    }
}
