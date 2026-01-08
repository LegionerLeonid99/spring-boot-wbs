package org.example.team6wbs.analysis;

import jakarta.servlet.http.HttpServletRequest;
import org.example.team6wbs.analytics.entity.Location;
import org.example.team6wbs.analytics.service.AnalyticsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "testuser", roles = {"STAFF"})
public class AnalyticsServiceTests {

    @Autowired
    private AnalyticsService service;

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

    @Test
    void checkGetLocation() {
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getHeader("X-Forwarded-For")).thenReturn("192.168.1.1, proxy");

        Location location = this.service.getLocation(request);

        assertThat(location).isNotNull();
        assertThat(location.getLatitude()).isEqualTo(0.0D);
        assertThat(location.getLongitude()).isEqualTo(0.0D);
        assertThat(location.getDescription()).isEqualTo("null, null");
    }
}
