package br.com.vinicius.knowledge;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

class ResourcePreflightTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void exigeDigestEsperadoENaoAceitaModeloConcorrente() throws Exception {
        var tags = mapper.readTree("{\"models\":[{\"name\":\"m\",\"digest\":\"d\"}]}");
        var blockers = new ArrayList<String>();
        ResourcePreflight.validateOllama(tags, mapper.readTree("{\"models\":[]}"), "m", "d", blockers);
        assertTrue(blockers.isEmpty());
        ResourcePreflight.validateOllama(tags, mapper.readTree("{\"models\":[{\"name\":\"outro\",\"digest\":\"x\"}]}"), "m", "d", blockers);
        assertFalse(blockers.isEmpty());
        blockers.clear();
        ResourcePreflight.validateOllama(tags, mapper.readTree("{\"models\":[{\"name\":\"m\",\"digest\":\"antigo\"}]}"), "m", "d", blockers);
        assertFalse(blockers.isEmpty());
        blockers.clear();
        ResourcePreflight.validateOllama(tags, mapper.readTree("{}"), "m", "outro-digest", blockers);
        assertEquals(2, blockers.size());
        blockers.clear();
        ResourcePreflight.validateOllama(mapper.readTree("{\"models\":{\"x\":{\"name\":\"m\",\"digest\":\"d\"}}}"),
            mapper.readTree("{\"models\":[]}"), "m", "d", blockers);
        assertFalse(blockers.isEmpty());
    }
}
