package com.redesblockchain;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

/**
 * El sitio publico se ve con el contenido propio: portada, listado, articulo, glosario,
 * DevLog, Acerca de, sitemap y robots. Se apoya en el contenido de V16 y V17.
 */
class SitioPublicoTest extends IntegrationTest {

    private static final String SLUG_BLOQUES =
            "bloques-hashes-y-cadena-por-que-alterar-el-pasado-sale-tan-caro";
    private static final String SLUG_MICA =
            "mica-que-cambia-en-europa-para-quien-opera-con-criptoactivos";
    private static final String SLUG_SEED =
            "aave-como-un-protocolo-de-lending-mueve-capital-entre-depositos-y-prestamos";
    private static final String BASE = "http://localhost:8080";

    @Test
    void shouldMostrarLosArticulosPropiosWhenSePideLaPortada() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Últimos artículos")))
            .andExpect(content().string(containsString("MiCA: qué cambia en Europa")))
            .andExpect(content().string(containsString("href=\"/articulos/" + SLUG_MICA + "\"")))
            .andExpect(content().string(not(containsString("Aave: cómo un protocolo"))));
    }

    @Test
    void shouldMostrarElEsloganWhenSePideLaPortada() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("La red, explicada")))
            .andExpect(content().string(containsString("nodo a nodo")));
    }

    @Test
    void shouldNoMostrarLosArticulosDeEjemploWhenSePideElListado() throws Exception {
        mockMvc.perform(get("/articulos"))
            .andExpect(status().isOk())
            .andExpect(content().string(not(containsString("Aave: cómo un protocolo"))));

        mockMvc.perform(get("/articulos/" + SLUG_SEED))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldMostrarLasCuatroEntradasWhenSePideCualquierPagina() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("href=\"/articulos\">Artículos</a>")))
            .andExpect(content().string(containsString("href=\"/glosario\">Glosario</a>")))
            .andExpect(content().string(containsString("href=\"/devlog\">DevLog</a>")))
            .andExpect(content().string(containsString("href=\"/acerca-de\">Acerca de</a>")));
    }

    @Test
    void shouldMostrarElListadoWhenSePideArticulos() throws Exception {
        mockMvc.perform(get("/articulos"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("<h1>Artículos</h1>")))
            .andExpect(content().string(containsString("<h2 class=\"tarjeta__titulo\">")))
            .andExpect(content().string(containsString("Stablecoins: el dinero estable")));
    }

    @Test
    void shouldMostrarElArticuloConEtiquetasWhenElSlugExiste() throws Exception {
        mockMvc.perform(get("/articulos/" + SLUG_BLOQUES))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("<h3>El hash: un resumen que no se puede deshacer</h3>")))
            .andExpect(content().string(containsString("href=\"/etiquetas/hash\"")))
            .andExpect(content().string(containsString("19 de noviembre de 2026")))
            .andExpect(content().string(containsString("href=\"/categorias/fundamentos\"")));
    }

    @Test
    void shouldIncluirMetadatosYOpenGraphWhenSePideUnArticulo() throws Exception {
        mockMvc.perform(get("/articulos/" + SLUG_BLOQUES))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("property=\"og:type\" content=\"article\"")))
            .andExpect(content().string(containsString("property=\"og:title\"")))
            .andExpect(content().string(containsString("name=\"description\"")))
            .andExpect(content().string(containsString("rel=\"canonical\" href=\"" + BASE + "/articulos/" + SLUG_BLOQUES + "\"")));
    }

    @Test
    void shouldDevolver404WhenElSlugNoExiste() throws Exception {
        mockMvc.perform(get("/articulos/no-existe"))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldDevolver404WhenLaRutaNoExiste() throws Exception {
        mockMvc.perform(get("/ruta-que-no-existe"))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldFiltrarPorCategoriaWhenSePideUnaCategoria() throws Exception {
        mockMvc.perform(get("/categorias/seguridad"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("<h1>Seguridad</h1>")))
            .andExpect(content().string(containsString("Llaves, semillas y billeteras")))
            .andExpect(content().string(not(containsString("Capas 2 y rollups"))));
    }

    @Test
    void shouldFiltrarPorEtiquetaWhenSePideUnaEtiqueta() throws Exception {
        mockMvc.perform(get("/etiquetas/ethereum"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Consenso: cómo se ponen de acuerdo")))
            .andExpect(content().string(not(containsString("Bloques, hashes y cadena"))));
    }

    @Test
    void shouldDevolver404WhenLaCategoriaNoExiste() throws Exception {
        mockMvc.perform(get("/categorias/no-existe"))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldMostrarTerminosEnEspanolWhenSePideElGlosario() throws Exception {
        mockMvc.perform(get("/glosario"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Colateral")))
            .andExpect(content().string(containsString("id=\"contrato-inteligente\"")))
            // Los terminos de V17 se agrupan por inicial y el indice lleva a cada grupo.
            .andExpect(content().string(containsString("Validador")))
            .andExpect(content().string(containsString("id=\"letra-V\"")))
            .andExpect(content().string(containsString("href=\"#letra-V\"")));
    }

    @Test
    void shouldMostrarLaEntradaDeS0WhenSePideElDevLog() throws Exception {
        mockMvc.perform(get("/devlog"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString(">S0</span>")))
            .andExpect(content().string(containsString("Dejar el esqueleto corriendo en el VPS")))
            .andExpect(content().string(containsString("5 de diciembre de 2026")))
            .andExpect(content().string(containsString("<li>Leí la base de conocimiento del servidor")))
            .andExpect(content().string(containsString("tests 8")));
    }

    @Test
    void shouldMostrarLaEntradaDeS2WhenSePideElDevLog() throws Exception {
        mockMvc.perform(get("/devlog"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString(">S2</span>")))
            .andExpect(content().string(containsString("Dar identidad al panel y definir su API")))
            .andExpect(content().string(containsString("tests 244")));
    }

    @Test
    void shouldMostrarElTextoAprobadoWhenSePideAcercaDe() throws Exception {
        mockMvc.perform(get("/acerca-de"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("<h1>Acerca de</h1>")))
            .andExpect(content().string(containsString("Jesús David Steer Varela")))
            .andExpect(content().string(containsString("Cartagena de Indias")))
            .andExpect(content().string(containsString("<img src=\"/placeholder/foto-acerca.svg\"")))
            .andExpect(content().string(not(containsString("Texto provisional"))))
            // El renderizador baja un nivel los encabezados del Markdown: «#» es el h2 de la vista.
            .andExpect(content().string(containsString("<h2>Cómo trabajo</h2>")))
            .andExpect(content().string(not(containsString("<h3"))));
    }

    @Test
    void shouldServirElMarcadorDePosicionWhenSePideLaFotoDeAcercaDe() throws Exception {
        mockMvc.perform(get("/placeholder/foto-acerca.svg"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("image/svg+xml"));
    }

    @Test
    void shouldMostrarLaEntradaDeS3WhenSePideElDevLog() throws Exception {
        mockMvc.perform(get("/devlog"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString(">S3</span>")))
            .andExpect(content().string(containsString("Convertir la API en un panel usable")))
            .andExpect(content().string(containsString("tests 439")));
    }

    @Test
    void shouldMostrarLaEntradaDeS4WhenSePideElDevLog() throws Exception {
        mockMvc.perform(get("/devlog"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString(">S4</span>")))
            .andExpect(content().string(containsString("Contar quién soy en la página del sitio")))
            .andExpect(content().string(containsString("tests 442")));
    }

    @Test
    void shouldMostrarLaEntradaDeS5WhenSePideElDevLog() throws Exception {
        mockMvc.perform(get("/devlog"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString(">S5</span>")))
            .andExpect(content().string(containsString("Publicar el sitio y dejar la operación resuelta")))
            .andExpect(content().string(containsString("tests 563")));
    }

    @Test
    void shouldMostrarLaEntradaDeS6WhenSePideElDevLog() throws Exception {
        mockMvc.perform(get("/devlog"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString(">S6</span>")))
            .andExpect(content().string(containsString("Darle al sitio su identidad y su propio contenido")))
            .andExpect(content().string(containsString("tests 568")));
    }

    @Test
    void shouldEnlazarAlPanelWhenSePideUnaPaginaPublica() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("href=\"/admin\">Administración</a>")));
    }

    @Test
    void shouldMostrarLosFormulariosWhenSePideContacto() throws Exception {
        mockMvc.perform(get("/contacto"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("<h1>Contacto</h1>")))
            .andExpect(content().string(containsString("action=\"/newsletter\"")));
    }
    @Test
    void shouldIncluirLosArticulosPublicadosWhenSePideElSitemap() throws Exception {
        mockMvc.perform(get("/sitemap.xml"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("application/xml"))
            .andExpect(content().string(containsString("<loc>" + BASE + "/</loc>")))
            .andExpect(content().string(containsString("<loc>" + BASE + "/articulos/" + SLUG_MICA + "</loc>")))
            .andExpect(content().string(containsString("<loc>" + BASE + "/acerca-de</loc>")))
            .andExpect(content().string(containsString("<loc>" + BASE + "/contacto</loc>")))
            .andExpect(content().string(containsString("<lastmod>2026-12-06</lastmod>")))
            .andExpect(content().string(not(containsString(SLUG_SEED))));
    }

    @Test
    void shouldIndicarElSitemapWhenSePideRobots() throws Exception {
        mockMvc.perform(get("/robots.txt"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("text/plain"))
            .andExpect(content().string(containsString("Sitemap: " + BASE + "/sitemap.xml")))
            .andExpect(content().string(containsString("Disallow: /admin")));
    }

    @Test
    void shouldServirLaHojaDeEstilosWhenSePideElCss() throws Exception {
        mockMvc.perform(get("/css/site.css"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("text/css"));
    }
}
