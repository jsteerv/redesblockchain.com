package com.redesblockchain;

import com.redesblockchain.modules.content.application.ArticuloNuevo;
import com.redesblockchain.modules.content.application.ArticleService;
import com.redesblockchain.modules.devlog.application.DevLogRequest;
import com.redesblockchain.modules.devlog.application.DevLogService;
import com.redesblockchain.modules.users.domain.Role;
import jakarta.persistence.EntityManager;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * La auditoria es de solo insercion: el rol de la aplicacion no puede modificar ni
 * borrar un rastro (V6). Este test mira el SQL que emite Hibernate, porque un UPDATE
 * espurio solo falla en produccion, donde el permiso esta revocado.
 */
class AuditoriaSqlTest extends ApiTest {

    private static final List<String> SQL = new CopyOnWriteArrayList<>();

    @TestConfiguration
    static class InspectorDeSql {

        @Bean
        HibernatePropertiesCustomizer inspectorDeSql() {
            return propiedades -> propiedades.put(AvailableSettings.STATEMENT_INSPECTOR,
                    (StatementInspector) sql -> {
                        SQL.add(sql);
                        return sql;
                    });
        }
    }

    @Autowired
    private ArticleService articulos;

    @Autowired
    private DevLogService devlog;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSoloInsertarWhenSeRegistraUnaAccion() {
        SQL.clear();

        usuarios.crear("sql@pruebas.local", "Sql", "password-de-prueba-123", Set.of(Role.EDITOR),
                admin().getId());
        // Sin flush, la transaccion del test se revierte y Hibernate nunca llega a confirmar.
        entityManager.flush();

        assertThat(SQL).filteredOn(sql -> sql.contains("audit_log"))
                .singleElement().satisfies(sql -> assertThat(sql).startsWith("insert into audit_log"));
    }

    @Test
    void shouldNoEmitirUpdateWhenSeCreanArticulosYEntradasDelDevLog() {
        SQL.clear();

        articulos.crear(new ArticuloNuevo("Sql", "sql-articulo", "Resumen.", "Cuerpo.", null, null),
                admin().getId());
        devlog.crear(new DevLogRequest("S98", LocalDate.of(2026, 12, 6), "Titulo", "Resumen.",
                "- Un paso", java.util.Map.of("tests", 1)), admin().getId());
        entityManager.flush();

        assertThat(SQL).noneMatch(sql -> sql.startsWith("update article"));
        assertThat(SQL).noneMatch(sql -> sql.startsWith("update devlog_entry"));
        assertThat(SQL).noneMatch(sql -> sql.startsWith("update audit_log"));
        assertThat(SQL).noneMatch(sql -> sql.startsWith("update article_revision"));
        assertThat(SQL).anyMatch(sql -> sql.startsWith("insert into article_revision"));
    }
}
