package org.example.team6wbs.analysis;

import org.example.team6wbs.analytics.controller.AnalyticsApiController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@WebMvcTest(AnalyticsApiController.class)
class AnalyticsApiControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetIntensityPoints() throws Exception {
        mockMvc.perform(get("/api/analytics/intensity-points"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].first.description").value("Bangor"))
                .andExpect(jsonPath("$[1].first.description").value("Cardiff"))
                .andExpect(jsonPath("$[2].first.description").value("Newtown"))
                .andExpect(jsonPath("$[3].first.description").value("Swansea"));
    }

    @Test
    void testGetMostIntensePoint() throws Exception {
        mockMvc.perform(get("/api/analytics/most-intense-point"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.first.latitude").value(53.215771))
                .andExpect(jsonPath("$.first.longitude").value(-4.132686))
                .andExpect(jsonPath("$.first.description").value("Bangor"))
                .andExpect(jsonPath("$.second").value(12L));
    }

    @Test
    void testGetLeastIntensePoint() throws Exception {
        mockMvc.perform(get("/api/analytics/least-intense-point"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.first.latitude").value(51.652701))
                .andExpect(jsonPath("$.first.longitude").value(-3.956335))
                .andExpect(jsonPath("$.first.description").value("Swansea"))
                .andExpect(jsonPath("$.second").value(6L));
    }
}

