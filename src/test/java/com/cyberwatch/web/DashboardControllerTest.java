package com.cyberwatch.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DashboardControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void filterBySeverity() throws Exception {
        mvc.perform(get("/").param("severity", "CRITICAL"))
                .andExpect(status().isOk());
    }

    @Test
    void createIncidentFromForm() throws Exception {
        mvc.perform(post("/incidents")
                        .param("title", "Scan de ports")
                        .param("asset", "srv-01")
                        .param("severity", "LOW"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void invalidFormShowsErrors() throws Exception {
        mvc.perform(post("/incidents")
                        .param("title", "")
                        .param("asset", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("obligatoire")));
    }

    @Test
    void updateStatusFromDashboard() throws Exception {
        mvc.perform(post("/incidents/1/status").param("status", "RESOLVED"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void deleteFromDashboard() throws Exception {
        mvc.perform(post("/incidents/2/delete"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void updateStatusFromApi() throws Exception {
        mvc.perform(patch("/api/incidents/3/status").param("status", "IN_PROGRESS"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteFromApi() throws Exception {
        mvc.perform(delete("/api/incidents/4"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteUnknownReturns404() throws Exception {
        mvc.perform(delete("/api/incidents/999999"))
                .andExpect(status().isNotFound());
    }
}