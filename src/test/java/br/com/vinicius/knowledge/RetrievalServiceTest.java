package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
class RetrievalServiceTest {

    @Mock JdbcTemplate jdbc;
    @Mock EmbeddingProbe embeddingProbe;
    @InjectMocks RetrievalService service;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(service, "modelDigest",
            "ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d");
    }

    @Test
    void searchLimiteZeroLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> service.search("query", 0));
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchLimiteValidoDelegaParaJdbc() {
        when(embeddingProbe.generate(anyString())).thenReturn(new float[]{0.1f});
        when(jdbc.query(anyString(), any(RowMapper.class), any(), any(), any(), any()))
            .thenReturn(List.of());

        var result = service.search("query", 5);
        assertNotNull(result);
    }
}
