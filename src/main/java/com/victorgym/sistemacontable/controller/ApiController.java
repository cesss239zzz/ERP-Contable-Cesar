package com.victorgym.sistemacontable.controller;

import com.victorgym.sistemacontable.model.Cuenta;
import com.victorgym.sistemacontable.service.CuentaService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final CuentaService cuentaService;

    @GetMapping("/cuentas/buscar")
    public Map<String, Object> buscarCuenta(
            @RequestParam String codigo,
            HttpSession session) {

        Map<String, Object> resp = new HashMap<>();
        Long empresaId = (Long) session.getAttribute(EmpresaController.SESSION_EMPRESA_ID);

        if (empresaId == null) {
            resp.put("encontrado", false);
            resp.put("error", "Sin empresa activa en sesión.");
            return resp;
        }

        Optional<Cuenta> opt = cuentaService.buscarPorCodigo(empresaId, codigo);
        if (opt.isPresent()) {
            Cuenta c = opt.get();
            resp.put("encontrado",    true);
            resp.put("id",            c.getId());
            resp.put("codigo",        c.getCodigo());
            resp.put("nombre",        c.getNombre());
            resp.put("naturaleza",    c.getNaturaleza().name());
            resp.put("esCuentaMayor", c.isEsCuentaMayor());
        } else {
            resp.put("encontrado", false);
        }
        return resp;
    }
}