package com.example.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DemoApplicationTests {
    private static final String C1 = "00000000-0000-0000-0000-000000000001";
    private static final String C2 = "00000000-0000-0000-0000-000000000002";

    @Container
    @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    private final HttpClient http = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();

    @BeforeEach
    void limparEstoque() {
        jdbc.update("DELETE FROM movimentacoes");
        jdbc.update("DELETE FROM ingredientes");
        jdbc.update("UPDATE compartimentos SET ultimo_tipo = NULL, ultima_movimentacao = NULL");
    }

    @Test
    void cadastroSaidaReposicaoConsultasHistoricoEHypermedia() throws Exception {
        var cadastro = post("/ingredientes", cadastro("Farinha", "SECOS", "400.125", C1));
        assertThat(cadastro.statusCode()).isEqualTo(201);
        JsonNode ingrediente = json.readTree(cadastro.body());
        String id = ingrediente.get("id").asText();
        assertThat(cadastro.headers().firstValue("Location")).hasValue(url("/ingredientes/" + id));
        assertThat(ingrediente.get("_links").get("registrar-saida").get("href").asText())
                .isEqualTo(url("/ingredientes/" + id + "/saidas"));

        var saida = post("/ingredientes/" + id + "/saidas", movimento("100.125"));
        assertThat(saida.statusCode()).isEqualTo(201);
        assertThat(json.readTree(saida.body()).get("operacao").asText()).isEqualTo("SAIDA");
        assertThat(get("/ingredientes/" + id).get("quantidade").decimalValue()).isEqualByComparingTo("300.000");
        assertThat(post("/ingredientes/" + id + "/entradas", movimento("25.500")).statusCode()).isEqualTo(201);
        assertThat(get("/ingredientes/" + id).get("quantidade").decimalValue()).isEqualByComparingTo("325.500");
        assertThat(get("/ingredientes/volume").at("/_embedded/volumes/0/totalQuantity").decimalValue())
                .isEqualByComparingTo("325.500");
        assertThat(get("/compartimentos/disponiveis?tipo=SECO&quantidade=274.500")
                .at("/_embedded/compartimentos").size()).isEqualTo(5);
        assertThat(get("/compartimentos/disponiveis?tipo=SECO&quantidade=274.501")
                .at("/_embedded/compartimentos").size()).isEqualTo(4);
        assertThat(get("/compartimentos/disponiveis-para-venda?tipo=SECOS")
                .at("/_embedded/compartimentos").size()).isEqualTo(1);
        JsonNode historico = get("/historico?sortBy=date&order=asc").at("/_embedded/movimentacoes");
        assertThat(historico.size()).isEqualTo(3);
        assertThat(historico.get(0).get("operacao").asText()).isEqualTo("ENTRADA");
        assertThat(historico.get(1).get("operacao").asText()).isEqualTo("SAIDA");
        assertThat(historico.get(1).get("responsavel").asText()).isEqualTo("Ana");
        assertThat(historico.get(2).get("operacao").asText()).isEqualTo("ENTRADA");
        assertThat(get("/").at("/_links/disponiveis/templated").asBoolean()).isTrue();
    }

    @Test
    void rejeitaCapacidadeTipoEEstoqueInsuficienteSemHistoricoExtra() throws Exception {
        var cadastro = post("/ingredientes", cadastro("Trigo", "SECO", "600", C1));
        String id = json.readTree(cadastro.body()).get("id").asText();
        assertThat(post("/ingredientes", cadastro("Trigo", "SECO", "0.001", C1)).statusCode()).isEqualTo(400);
        assertThat(post("/ingredientes", cadastro("Óleo", "LIQUIDO", "1", C1)).statusCode()).isEqualTo(400);
        assertThat(post("/ingredientes/" + id + "/saidas", movimento("600.001")).statusCode()).isEqualTo(400);
        assertThat(post("/ingredientes/" + id + "/saidas", movimento("600")).statusCode()).isEqualTo(201);
        assertThat(post("/ingredientes", cadastro("Óleo", "LIQUIDO", "1", C1)).statusCode()).isEqualTo(400);
        assertThat(get("/compartimentos/disponiveis-para-venda?tipo=SECO")
                .at("/_embedded/compartimentos").size()).isZero();
        assertThat(get("/compartimentos/disponiveis?tipo=LIQUIDO&quantidade=1")
                .at("/_embedded/compartimentos").size()).isEqualTo(4);
        assertThat(get("/historico").at("/_embedded/movimentacoes").size()).isEqualTo(2);
        assertThat(get("/ingredientes/" + id).get("quantidade").decimalValue()).isEqualByComparingTo("0");
    }

    @Test
    void validaDtosERetorna404ParaRecursoInexistente() throws Exception {
        assertThat(post("/ingredientes", cadastro("Trigo", "SECO", "0", C1)).statusCode()).isEqualTo(400);
        assertThat(post("/ingredientes", cadastro("Trigo", "SECO", "1.0001", C1)).statusCode()).isEqualTo(400);
        assertThat(post("/ingredientes", cadastro("Trigo", "INVALIDO", "1", C1)).statusCode()).isEqualTo(400);
        assertThat(post("/ingredientes", cadastro("Trigo", "SECO", "1", "00000000-0000-0000-0000-000000000099"))
                .statusCode()).isEqualTo(404);
        assertThat(get("/historico").at("/_embedded/movimentacoes").size()).isZero();
    }

    @Test
    void entradasConcorrentesNaoUltrapassamCapacidade() throws Exception {
        var resultados = concorrer("/ingredientes", cadastro("Trigo", "SECO", "400", C2));
        assertThat(resultados).containsExactlyInAnyOrder(201, 400);
        assertThat(get("/compartimentos/" + C2).get("quantidadeAtual").decimalValue()).isEqualByComparingTo("400");
        assertThat(get("/historico").at("/_embedded/movimentacoes").size()).isEqualTo(1);
    }

    @Test
    void saidasConcorrentesNaoDeixamSaldoNegativo() throws Exception {
        var cadastro = post("/ingredientes", cadastro("Trigo", "SECO", "400", C1));
        String id = json.readTree(cadastro.body()).get("id").asText();
        var resultados = concorrer("/ingredientes/" + id + "/saidas", movimento("300"));
        assertThat(resultados).containsExactlyInAnyOrder(201, 400);
        assertThat(get("/ingredientes/" + id).get("quantidade").decimalValue()).isEqualByComparingTo("100");
        assertThat(get("/historico").at("/_embedded/movimentacoes").size()).isEqualTo(2);
    }

    private List<Integer> concorrer(String path, String body) throws Exception {
        CountDownLatch iniciar = new CountDownLatch(1);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var primeira = executor.submit(() -> {
                iniciar.await();
                return post(path, body).statusCode();
            });
            var segunda = executor.submit(() -> {
                iniciar.await();
                return post(path, body).statusCode();
            });
            iniciar.countDown();
            return List.of(primeira.get(30, TimeUnit.SECONDS), segunda.get(30, TimeUnit.SECONDS));
        }
    }

    private String cadastro(String nome, String tipo, String quantidade, String compartimentoId) {
        return """
                {"nome":"%s","tipo":"%s","quantidade":%s,"compartimentoId":"%s","responsavel":"Pedro"}
                """.formatted(nome, tipo, quantidade, compartimentoId);
    }

    private String movimento(String quantidade) {
        return """
                {"quantidade":%s,"responsavel":"Ana"}
                """.formatted(quantidade);
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create(url(path)))
                .header("Content-Type", "application/json")
                .header("Accept", "application/hal+json, application/problem+json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode get(String path) throws Exception {
        var response = http.send(HttpRequest.newBuilder(URI.create(url(path)))
                .header("Accept", "application/hal+json").GET().build(), HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).as(path).isEqualTo(200);
        return json.readTree(response.body());
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
