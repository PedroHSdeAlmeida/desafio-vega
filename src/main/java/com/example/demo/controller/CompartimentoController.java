package com.example.demo.controller;

import com.example.demo.dto.CompartimentoResponse;
import com.example.demo.dto.ConsultaDisponibilidade;
import com.example.demo.entity.TipoIngrediente;
import com.example.demo.hypermedia.ArmazemLinks;
import com.example.demo.hypermedia.HalCollection;
import com.example.demo.hypermedia.HalResource;
import com.example.demo.service.CompartimentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "/compartimentos", produces = {ArmazemLinks.HAL, "application/json"})
@Tag(name = "Compartimentos")
public class CompartimentoController {
    private final CompartimentoService compartimentos;
    private final ArmazemLinks links;

    public CompartimentoController(CompartimentoService compartimentos, ArmazemLinks links) {
        this.compartimentos = compartimentos;
        this.links = links;
    }

    @Operation(summary = "Listar os cinco compartimentos do armazém")
    @GetMapping
    public HalCollection<CompartimentoResponse> listar() {
        return links.colecao("compartimentos", compartimentos.listar().stream().map(links::compartimento).toList());
    }

    @Operation(summary = "Consultar um compartimento por ID")
    @GetMapping("/{id}")
    public HalResource<CompartimentoResponse> buscar(@PathVariable UUID id) {
        return links.compartimento(compartimentos.buscar(id));
    }

    @Operation(summary = "Listar os compartimentos que têm espaço e aceitam o tipo solicitado")
    @GetMapping("/disponiveis")
    public HalCollection<CompartimentoResponse> disponiveis(@ParameterObject @Valid @ModelAttribute ConsultaDisponibilidade consulta) {
        return links.colecao("compartimentos", compartimentos.disponiveis(consulta).stream()
                .map(links::compartimento).toList());
    }

    @Operation(summary = "Listar os compartimentos com estoque do tipo solicitado")
    @GetMapping("/disponiveis-para-venda")
    public HalCollection<CompartimentoResponse> disponiveisParaVenda(@RequestParam TipoIngrediente tipo) {
        return links.colecao("compartimentos", compartimentos.disponiveisParaVenda(tipo).stream()
                .map(links::compartimento).toList());
    }
}
