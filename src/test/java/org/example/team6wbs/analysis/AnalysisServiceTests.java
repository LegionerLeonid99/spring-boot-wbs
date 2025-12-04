package org.example.team6wbs.analysis;

import jakarta.servlet.http.HttpServletRequest;
import org.example.team6wbs.analysis.service.AnalysisService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
public class AnalysisServiceTests {

    @Autowired
    private AnalysisService service;

    @Test
    void checkClientIp() {
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getHeader("X-Forwarded-For")).thenReturn("192.168.1.1, proxy");
        String ip = this.service.getClientIp(request);

        assertThat(ip).isEqualTo("192.168.1.1");
    }

    @Test
    void checkClientIpFallback() {
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");

        String ip = this.service.getClientIp(request);

        assertThat(ip).isEqualTo("127.0.0.1");
    }
}
