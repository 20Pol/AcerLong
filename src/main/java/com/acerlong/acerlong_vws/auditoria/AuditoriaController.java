package com.acerlong.acerlong_vws.auditoria;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class AuditoriaController {

    private final AuditoriaRepository repo;

    @GetMapping("/admin/auditoria")
    public String lista(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("pagina", repo.findAllByOrderByIdDesc(PageRequest.of(page, 50)));
        return "admin/auditoria";
    }
}
