package toolschallenge.app.pagamento;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import toolschallenge.app.pagamento.bean.PagamentoRepository;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Fluxo completo HTTP -> service -> H2, com os payloads do enunciado. */
@SpringBootTest
@AutoConfigureMockMvc
class PagamentoResourceTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private PagamentoRepository repository;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
    }

    @Test
    void pagamentoAutorizadoNoFormatoDoContrato() throws Exception {
        pagar("100023568900001", "500.50", "AVISTA", "1")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/pagamentos/100023568900001")))
                .andExpect(jsonPath("$.transacao.cartao").value("4444********1234"))
                .andExpect(jsonPath("$.transacao.id").value("100023568900001"))
                .andExpect(jsonPath("$.transacao.descricao.valor").value("500.50"))
                .andExpect(jsonPath("$.transacao.descricao.dataHora").value("01/05/2021 18:30:00"))
                .andExpect(jsonPath("$.transacao.descricao.estabelecimento").value("PetShop Mundo cão"))
                .andExpect(jsonPath("$.transacao.descricao.nsu", matchesPattern("\\d{10}")))
                .andExpect(jsonPath("$.transacao.descricao.codigoAutorizacao", matchesPattern("\\d{9}")))
                .andExpect(jsonPath("$.transacao.descricao.status").value("AUTORIZADO"))
                .andExpect(jsonPath("$.transacao.formaPagamento.tipo").value("AVISTA"))
                .andExpect(jsonPath("$.transacao.formaPagamento.parcelas").value("1"));
    }

    @Test
    void pagamentoNegadoAbaixoDeUmReal() throws Exception {
        pagar("100023568900002", "0.99", "AVISTA", "1")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.descricao.status").value("NEGADO"))
                .andExpect(jsonPath("$.transacao.descricao.codigoAutorizacao").doesNotExist());
    }

    @Test
    void parceladoEmissor() throws Exception {
        pagar("100023568900003", "1200", "PARCELADO EMISSOR", "10")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.descricao.valor").value("1200.00"))
                .andExpect(jsonPath("$.transacao.formaPagamento.tipo").value("PARCELADO EMISSOR"))
                .andExpect(jsonPath("$.transacao.formaPagamento.parcelas").value("10"));
    }

    @Test
    void idDuplicadoRetorna409() throws Exception {
        pagar("100023568900001", "500.50", "AVISTA", "1").andExpect(status().isCreated());
        pagar("100023568900001", "10.00", "AVISTA", "1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("102"));
    }

    @Test
    void camposInvalidosRetornam400ComALista() throws Exception {
        String json = """
                {"transacao": {"cartao": "4444555566661234", "id": "1",
                  "descricao": {"valor": "500,50", "dataHora": "2021-05-01 18:30", "estabelecimento": "PetShop"},
                  "formaPagamento": {"tipo": "CREDITO", "parcelas": "0"}}}""";
        mvc.perform(post("/pagamentos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("400"))
                .andExpect(jsonPath("$.campos[*].campo", containsInAnyOrder(
                        "transacao.cartao", "transacao.descricao.valor", "transacao.descricao.dataHora",
                        "transacao.formaPagamento.tipo", "transacao.formaPagamento.parcelas")));
    }

    @Test
    void parcelasIncompativeisRetornam400() throws Exception {
        pagar("100023568900004", "500.50", "AVISTA", "3")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("120"));
        mvc.perform(get("/pagamentos/100023568900004")).andExpect(status().isNotFound());
    }

    @Test
    void jsonMalformadoRetorna400() throws Exception {
        mvc.perform(post("/pagamentos").contentType(MediaType.APPLICATION_JSON).content("{\"transacao\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("400"));
    }

    @Test
    void estornoDoAutorizadoEDepoisRecusaOSegundo() throws Exception {
        pagar("100023568900001", "500.50", "AVISTA", "1");

        mvc.perform(post("/pagamentos/100023568900001/estorno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacao.descricao.status").value("CANCELADO"))
                .andExpect(jsonPath("$.transacao.descricao.valor").value("500.50"));

        mvc.perform(post("/pagamentos/100023568900001/estorno"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("130"));
    }

    @Test
    void estornoDoNegadoRetorna409() throws Exception {
        pagar("100023568900002", "0.50", "AVISTA", "1");

        mvc.perform(post("/pagamentos/100023568900002/estorno"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem", containsString("NEGADO")));
    }

    @Test
    void estornoDeInexistenteRetorna404() throws Exception {
        mvc.perform(post("/pagamentos/999/estorno"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("404"));
    }

    @Test
    void consultaPorIdETodos() throws Exception {
        pagar("100023568900001", "500.50", "AVISTA", "1");
        pagar("100023568900002", "0.50", "AVISTA", "1");

        mvc.perform(get("/pagamentos/100023568900002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacao.descricao.status").value("NEGADO"));

        mvc.perform(get("/pagamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].transacao.id").value("100023568900001"))
                .andExpect(jsonPath("$[1].transacao.id").value("100023568900002"));
    }

    @Test
    void consultaSemRegistrosDevolveListaVazia() throws Exception {
        mvc.perform(get("/pagamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private ResultActions pagar(String id, String valor, String tipo, String parcelas) throws Exception {
        String json = """
                {
                  "transacao": {
                    "cartao": "4444********1234",
                    "id": "%s",
                    "descricao": {
                      "valor": "%s",
                      "dataHora": "01/05/2021 18:30:00",
                      "estabelecimento": "PetShop Mundo cão"
                    },
                    "formaPagamento": {
                      "tipo": "%s",
                      "parcelas": "%s"
                    }
                  }
                }""".formatted(id, valor, tipo, parcelas);
        return mvc.perform(post("/pagamentos").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
