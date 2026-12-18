package com.example.demo.controller;

import com.example.demo.dto.MovimentacaoResponse;
import com.example.demo.hypermedia.ArmazemLinks;
import com.example.demo.hypermedia.HalCollection;
import com.example.demo.hypermedia.HalResource;
import com.example.demo.service.HistoricoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "/historico", produces = {ArmazemLinks.HAL, "application/json"})
@Tag(name = "Histórico")
public class HistoricoController {
    private final HistoricoService historico;
    private final ArmazemLinks links;

    public HistoricoController(HistoricoService historico, ArmazemLinks links) {
        this.historico = historico;
        this.links = links;
    }

    @Operation(summary = "Listar movimentações por data ou compartimento")
    @GetMapping
    public HalCollection<MovimentacaoResponse> listar(@RequestParam(defaultValue = "date") String sortBy,
                                                     @RequestParam(defaultValue = "desc") String order) {
        return links.colecao("movimentacoes", historico.listar(sortBy, order).stream()
                .map(links::movimentacao).toList());
    }

    @Operation(summary = "Consultar uma movimentação")
    @GetMapping("/{id}")
    public HalResource<MovimentacaoResponse> buscar(@PathVariable UUID id) {
        return links.movimentacao(historico.buscar(id));
    }
}
