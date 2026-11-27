package com.acerlong.acerlong_vws.common;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {
    }

    /** Usuario autenticado, o "sistema" si la accion la ejecuta el propio sistema. */
    public static String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "sistema";
        }
        return auth.getName();
    }
}
