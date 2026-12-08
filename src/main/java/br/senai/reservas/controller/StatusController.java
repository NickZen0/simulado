package br.senai.reservas.controller;

import br.senai.reservas.dto.StatusResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/status")
public class StatusController {

    @GetMapping
    public ResponseEntity<StatusResponse> verificar() {
        return ResponseEntity.ok(new StatusResponse("online"));
    }
}
