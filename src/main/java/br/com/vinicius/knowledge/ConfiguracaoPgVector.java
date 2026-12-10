package br.com.vinicius.knowledge;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** DataSource opt-in para o protótipo pgvector; inativo em todos os outros perfis. */
@Configuration(proxyBeanMethods = false)
@Profile("recuperacao-pgvector")
class ConfiguracaoPgVector {

    @Bean
    DataSource dataSource(
        @Value("${spring.datasource.url}") String url,
        @Value("${spring.datasource.username:}") String username,
        @Value("${spring.datasource.password:}") String password
    ) {
        var ds = new DriverManagerDataSource(url);
        var connectionProperties = new java.util.Properties();
        connectionProperties.setProperty("connectTimeout","5");
        connectionProperties.setProperty("socketTimeout","15");
        ds.setConnectionProperties(connectionProperties);
        if (!username.isBlank()) {
            ds.setUsername(username);
            ds.setPassword(password);
        }
        return ds;
    }
}
