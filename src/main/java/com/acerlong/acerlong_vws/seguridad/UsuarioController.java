package com.acerlong.acerlong_vws.seguridad;

import com.acerlong.acerlong_vws.auditoria.AuditoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final AuditoriaService auditoria;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("usuarios", repo.findAllByOrderByRolAscUsernameAsc());
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", Rol.values());
        return "admin/usuarios";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult br,
                        @RequestParam String password, Model model, RedirectAttributes ra) {
        if (repo.existsByUsername(usuario.getUsername())) {
            br.rejectValue("username", "dup", "El usuario ya existe");
        }
        if (password == null || password.length() < 6) {
            br.reject("pwd", "La contraseña debe tener al menos 6 caracteres");
        }
        if (br.hasErrors()) {
            model.addAttribute("usuarios", repo.findAllByOrderByRolAscUsernameAsc());
            model.addAttribute("roles", Rol.values());
            return "admin/usuarios";
        }
        usuario.setPasswordHash(encoder.encode(password));
        usuario.setActivo(true);
        repo.save(usuario);
        auditoria.registrar("CREAR", "usuario", "Usuario " + usuario.getUsername() + " rol " + usuario.getRol());
        ra.addFlashAttribute("ok", "Usuario creado");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, RedirectAttributes ra) {
        Usuario u = repo.findById(id).orElseThrow();
        u.setActivo(!u.isActivo());
        repo.save(u);
        auditoria.registrar(u.isActivo() ? "ACTIVAR" : "DESACTIVAR", "usuario", u.getUsername());
        ra.addFlashAttribute("ok", "Estado del usuario actualizado");
        return "redirect:/admin/usuarios";
    }
}
