package org.example.team6wbs.analysis;

import jakarta.servlet.http.HttpServletRequest;
import org.example.team6wbs.analysis.controller.AnalysisController;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AnalysisControllerTests {

    @Test
    void checkClientIp() {
        AnalysisController controller = new AnalysisController(null, null);
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getHeader("X-Forwarded-For")).thenReturn("192.168.1.1, proxy");
        String ip = controller.getClientIp(request);

        assertThat(ip).isEqualTo("192.168.1.1");
    }

    @Test
    void checkClientIpFallback() {
        AnalysisController controller = new AnalysisController(null, null);
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");

        String ip = controller.getClientIp(request);

        assertThat(ip).isEqualTo("127.0.0.1");
    }

}
