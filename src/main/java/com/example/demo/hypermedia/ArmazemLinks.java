package com.example.demo.hypermedia;

import com.example.demo.dto.CompartimentoResponse;
import com.example.demo.dto.IngredienteResponse;
import com.example.demo.dto.MovimentacaoResponse;
import com.example.demo.dto.VolumeTipoResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ArmazemLinks {
    public static final String HAL = "application/hal+json";

    public HalResource<IngredienteResponse> ingrediente(IngredienteResponse dados) {
        String path = "/ingredientes/" + dados.id();
        Map<String, HalLink> links = new LinkedHashMap<>();
        links.put("self", link(path));
        links.put("ingredientes", link("/ingredientes"));
        links.put("compartimento", link("/compartimentos/" + dados.compartimentoId()));
        links.put("registrar-entrada", link(path + "/entradas"));
        if (dados.quantidade().signum() > 0) {
            links.put("registrar-saida", link(path + "/saidas"));
        }
        links.put("historico", link("/historico"));
        return new HalResource<>(dados, links);
    }

    public HalResource<CompartimentoResponse> compartimento(CompartimentoResponse dados) {
        return new HalResource<>(dados, Map.of(
                "self", link("/compartimentos/" + dados.id()),
                "compartimentos", link("/compartimentos"),
                "ingredientes", link("/ingredientes"),
                "disponiveis", template("/compartimentos/disponiveis", "{?tipo,quantidade}"),
                "disponiveis-para-venda", template("/compartimentos/disponiveis-para-venda", "{?tipo}")));
    }

    public HalResource<MovimentacaoResponse> movimentacao(MovimentacaoResponse dados) {
        return new HalResource<>(dados, Map.of(
                "self", link("/historico/" + dados.id()),
                "ingrediente", link("/ingredientes/" + dados.ingredienteId()),
                "compartimento", link("/compartimentos/" + dados.compartimentoId()),
                "historico", link("/historico")));
    }

    public HalResource<VolumeTipoResponse> volume(VolumeTipoResponse dados) {
        return new HalResource<>(dados, Map.of(
                "volume", link("/ingredientes/volume"),
                "disponiveis-para-venda", new HalLink(link("/compartimentos/disponiveis-para-venda").href() + "?tipo=" + dados.type())));
    }

    public <T> HalCollection<T> colecao(String rel, List<HalResource<T>> recursos) {
        return new HalCollection<>(Map.of(rel, recursos), Map.of(
                "self", new HalLink(ServletUriComponentsBuilder.fromCurrentRequest().build().toUriString()),
                "inicio", link("/")));
    }

    public Map<String, HalLink> inicio() {
        return Map.of(
                "self", link("/"),
                "ingredientes", link("/ingredientes"),
                "cadastrar-ingrediente", link("/ingredientes"),
                "volume", link("/ingredientes/volume"),
                "compartimentos", link("/compartimentos"),
                "disponiveis", template("/compartimentos/disponiveis", "{?tipo,quantidade}"),
                "disponiveis-para-venda", template("/compartimentos/disponiveis-para-venda", "{?tipo}"),
                "historico", template("/historico", "{?sortBy,order}"),
                "swagger", link("/swagger-ui/index.html"));
    }

    public URI uri(String path) {
        return URI.create(link(path).href());
    }

    private HalLink link(String path) {
        return new HalLink(ServletUriComponentsBuilder.fromCurrentContextPath().path(path).build().toUriString());
    }

    private HalLink template(String path, String queryTemplate) {
        return new HalLink(link(path).href() + queryTemplate, true);
    }
}
