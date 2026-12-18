package com.example.demo.controller;

import com.example.demo.dto.CadastroIngredienteRequest;
import com.example.demo.dto.IngredienteResponse;
import com.example.demo.dto.MovimentacaoRequest;
import com.example.demo.dto.MovimentacaoResponse;
import com.example.demo.dto.VolumeTipoResponse;
import com.example.demo.hypermedia.ArmazemLinks;
import com.example.demo.hypermedia.HalCollection;
import com.example.demo.hypermedia.HalResource;
import com.example.demo.service.EstoqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "/ingredientes", produces = {ArmazemLinks.HAL, "application/json"})
@Tag(name = "Ingredientes")
public class IngredienteController {
    private final EstoqueService estoque;
    private final ArmazemLinks links;

    public IngredienteController(EstoqueService estoque, ArmazemLinks links) {
        this.estoque = estoque;
        this.links = links;
    }

    @Operation(summary = "Cadastrar um ingrediente com entrada inicial de estoque")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<HalResource<IngredienteResponse>> cadastrar(@Valid @RequestBody CadastroIngredienteRequest request) {
        IngredienteResponse ingrediente = estoque.cadastrar(request);
        return ResponseEntity.created(links.uri("/ingredientes/" + ingrediente.id())).body(links.ingrediente(ingrediente));
    }

    @Operation(summary = "Listar ingredientes cadastrados e seus saldos")
    @GetMapping
    public HalCollection<IngredienteResponse> listar() {
        return links.colecao("ingredientes", estoque.listar().stream().map(links::ingrediente).toList());
    }

    @Operation(summary = "Consultar ingrediente por ID")
    @GetMapping("/{id}")
    public HalResource<IngredienteResponse> buscar(@PathVariable UUID id) {
        return links.ingrediente(estoque.buscar(id));
    }

    @Operation(summary = "Consultar o volume total armazenado por tipo")
    @GetMapping("/volume")
    public HalCollection<VolumeTipoResponse> volume() {
        return links.colecao("volumes", estoque.volume().stream().map(links::volume).toList());
    }

    @Operation(summary = "Registrar entrada de um ingrediente já cadastrado")
    @PostMapping("/{id}/entradas")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<HalResource<MovimentacaoResponse>> entrada(@PathVariable UUID id,
                                                                     @Valid @RequestBody MovimentacaoRequest request) {
        return movimentoCriado(estoque.entrada(id, request));
    }

    @Operation(summary = "Registrar saída de um ingrediente do estoque")
    @PostMapping("/{id}/saidas")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<HalResource<MovimentacaoResponse>> saida(@PathVariable UUID id,
                                                                   @Valid @RequestBody MovimentacaoRequest request) {
        return movimentoCriado(estoque.saida(id, request));
    }

    private ResponseEntity<HalResource<MovimentacaoResponse>> movimentoCriado(MovimentacaoResponse movimento) {
        return ResponseEntity.created(links.uri("/historico/" + movimento.id())).body(links.movimentacao(movimento));
    }
}
