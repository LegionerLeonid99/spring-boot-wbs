package org.example.team6wbs.analysis;

import org.example.team6wbs.analytics.RawLocation;
import org.example.team6wbs.analytics.controller.AnalyticsApiController;
import org.example.team6wbs.analytics.service.AnalyticsService;
import org.example.team6wbs.analytics.service.ResultService;
import org.example.team6wbs.utility.Pair;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AnalyticsApiController.class)
class AnalyticsApiControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalyticsService analyticsService;

    @MockitoBean
    private ResultService resultService;

    @Test
    void testGetIntensityPoints() throws Exception {
        List<Pair<RawLocation, Long>> intensityPoints = List.of(
                new Pair<>(new RawLocation(53.215771, -4.132686, "Bangor"), 12L),
                new Pair<>(new RawLocation(51.481583, -3.179090, "Cardiff"), 10L),
                new Pair<>(new RawLocation(52.512255, -3.374838, "Newtown"), 8L),
                new Pair<>(new RawLocation(51.652701, -3.956335, "Swansea"), 6L)
        );
        given(resultService.getIntensityPoints()).willReturn(intensityPoints);

        mockMvc.perform(get("/api/analytics/intensity-points")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].first.description").value("Bangor"))
                .andExpect(jsonPath("$[1].first.description").value("Cardiff"))
                .andExpect(jsonPath("$[2].first.description").value("Newtown"))
                .andExpect(jsonPath("$[3].first.description").value("Swansea"));
    }

    @Test
    void testGetMostIntensePoint() throws Exception {
        Pair<RawLocation, Long> mostIntense = new Pair<>(new RawLocation(53.215771, -4.132686, "Bangor"), 12L);
        given(resultService.getMostIntensePoint()).willReturn(mostIntense);

        mockMvc.perform(get("/api/analytics/most-intense-point")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.first.latitude").value(53.215771))
                .andExpect(jsonPath("$.first.longitude").value(-4.132686))
                .andExpect(jsonPath("$.first.description").value("Bangor"))
                .andExpect(jsonPath("$.second").value(12L));
    }

    @Test
    void testGetLeastIntensePoint() throws Exception {
        Pair<RawLocation, Long> leastIntense = new Pair<>(new RawLocation(51.652701, -3.956335, "Swansea"), 6L);
        given(resultService.getLeastIntensePoint()).willReturn(leastIntense);

        mockMvc.perform(get("/api/analytics/least-intense-point")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.first.latitude").value(51.652701))
                .andExpect(jsonPath("$.first.longitude").value(-3.956335))
                .andExpect(jsonPath("$.first.description").value("Swansea"))
                .andExpect(jsonPath("$.second").value(6L));
    }
}

