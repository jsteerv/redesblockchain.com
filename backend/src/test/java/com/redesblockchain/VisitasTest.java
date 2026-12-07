package com.redesblockchain;

import com.redesblockchain.modules.engagement.application.VisitasService;
import com.redesblockchain.modules.engagement.domain.PoliticaDeEnvio;
import com.redesblockchain.modules.engagement.infrastructure.PageViewDao;
import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Contador de visitas por articulo y dia: que se cuenta, que no y que devuelve la API. */
class VisitasTest extends IntegrationTest {

    private static final String SLUG_BLOQUES =
            "bloques-hashes-y-cadena-por-que-alterar-el-pasado-sale-tan-caro";
    private static final String SLUG_CAPAS2 =
            "capas-2-y-rollups-como-se-descongestiona-la-red-principal";
    private static final String NAVEGADOR = "Mozilla/5.0 (X11; Linux x86_64) Chrome/131.0 Safari/537.36";
    private static final String RASTREADOR = "Mozilla/5.0 (compatible; Googlebot/2.1)";
    private static final UsuarioAutenticado ADMIN =
            new UsuarioAutenticado(1L, "admin@pruebas.local", "Administrador", "x", List.of("ADMIN"), false);
    private static final UsuarioAutenticado EDITOR =
            new UsuarioAutenticado(2L, "editor@pruebas.local", "Editora", "x", List.of("EDITOR"), false);

    @Autowired
    private PageViewDao dao;

    @Autowired
    private NamedParameterJdbcTemplate jdbc;

    @BeforeEach
    void limpiar() {
        jdbc.getJdbcTemplate().update("DELETE FROM page_view");
    }

    @Test
    void shouldSumarUnaVisitaWhenSeAbreElArticulo() throws Exception {
        abrir(SLUG_BLOQUES, "203.0.113.1", NAVEGADOR).andExpect(status().isOk());
        abrir(SLUG_BLOQUES, "203.0.113.2", NAVEGADOR).andExpect(status().isOk());

        assertThat(visitas()).isEqualTo(2);
        assertThat(dao.porDiaDesde(hoy())).singleElement()
                .satisfies(dia -> assertThat(dia.visitas()).isEqualTo(2));
    }

    @Test
    void shouldNoContarWhenElVisitanteTieneSesionAbiertaEnElPanel() throws Exception {
        mockMvc.perform(get("/articulos/" + SLUG_BLOQUES).header("User-Agent", NAVEGADOR).with(user(ADMIN)))
            .andExpect(status().isOk());

        assertThat(visitas()).isZero();
    }

    @Test
    void shouldNoContarWhenElAgenteEsDeUnRastreador() throws Exception {
        abrir(SLUG_BLOQUES, "203.0.113.3", RASTREADOR).andExpect(status().isOk());

        assertThat(visitas()).isZero();
    }

    @Test
    void shouldNoContarWhenSeSuperaElLimitePorIpYArticulo() throws Exception {
        for (int visita = 0; visita < PoliticaDeEnvio.MAX_VISITAS_POR_ARTICULO + 5; visita++) {
            abrir(SLUG_BLOQUES, "203.0.113.4", NAVEGADOR).andExpect(status().isOk());
        }

        assertThat(visitas()).isEqualTo(PoliticaDeEnvio.MAX_VISITAS_POR_ARTICULO);
    }

    @Test
    void shouldNoContarWhenElArticuloNoExiste() throws Exception {
        abrir("no-existe", "203.0.113.5", NAVEGADOR).andExpect(status().isNotFound());

        assertThat(visitas()).isZero();
    }

    @Test
    void shouldDevolverElTotalYLosArticulosMasLeidosWhenSePidenLasVisitas() throws Exception {
        abrir(SLUG_BLOQUES, "203.0.113.6", NAVEGADOR);
        abrir(SLUG_BLOQUES, "203.0.113.7", NAVEGADOR);
        abrir(SLUG_CAPAS2, "203.0.113.8", NAVEGADOR);

        mockMvc.perform(get("/api/v1/metricas/visitas").param("dias", "30").with(user(EDITOR)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.dias").value(30))
            .andExpect(jsonPath("$.total").value(3))
            .andExpect(jsonPath("$.porDia.length()").value(1))
            .andExpect(jsonPath("$.porDia[0].fecha").value(hoy().toString()))
            .andExpect(jsonPath("$.porArticulo.length()").value(2))
            .andExpect(jsonPath("$.porArticulo[0].slug").value(SLUG_BLOQUES))
            .andExpect(jsonPath("$.porArticulo[0].visitas").value(2))
            .andExpect(jsonPath("$.porArticulo[1].slug").value(SLUG_CAPAS2))
            .andExpect(jsonPath("$.porArticulo[1].visitas").value(1));
    }

    @Test
    void shouldDevolver400WhenElPeriodoNoEsValido() throws Exception {
        mockMvc.perform(get("/api/v1/metricas/visitas").param("dias", "0").with(user(EDITOR)))
            .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/metricas/visitas").param("dias", String.valueOf(VisitasService.DIAS_MAXIMOS + 1))
                        .with(user(EDITOR)))
            .andExpect(status().isBadRequest());
    }

    private ResultActions abrir(String slug, String ip, String agente)
            throws Exception {
        return mockMvc.perform(get("/articulos/" + slug).header("User-Agent", agente).with(desde(ip)));
    }

    private long visitas() {
        return dao.totalDesde(hoy());
    }

    private static LocalDate hoy() {
        return LocalDate.now(ZoneOffset.UTC);
    }

    private static RequestPostProcessor desde(String ip) {
        return peticion -> {
            peticion.setRemoteAddr(ip);
            return peticion;
        };
    }
}
