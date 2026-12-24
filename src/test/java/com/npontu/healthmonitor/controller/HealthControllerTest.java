package com.npontu.healthmonitor.controller;

import com.npontu.healthmonitor.model.HealthStatus;
import com.npontu.healthmonitor.model.ServiceHealth;
import com.npontu.healthmonitor.service.EndpointHealthChecker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EndpointHealthChecker healthChecker;

    @Test
    void shouldReturnOkWhenAllServicesAreHealthy() throws Exception {
        when(healthChecker.check(anyString(), anyString()))
                .thenAnswer(invocation -> new ServiceHealth(
                        invocation.getArgument(0),
                        invocation.getArgument(1),
                        HealthStatus.UP,
                        100,
                        null
                ));

        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.totalServices").value(3))
                .andExpect(jsonPath("$.healthyServices").value(3))
                .andExpect(jsonPath("$.unhealthyServices").value(0));
    }

    @Test
    void shouldReturnServiceUnavailableWhenSomeServicesAreDown()
            throws Exception {
        when(healthChecker.check(anyString(), anyString()))
                .thenAnswer(invocation -> {
                    String name = invocation.getArgument(0);

                    if (name.equals("Payment Service")) {
                        return new ServiceHealth(
                                name,
                                invocation.getArgument(1),
                                HealthStatus.DOWN,
                                100,
                                "Connection or network failure"
                        );
                    }

                    return new ServiceHealth(
                            name,
                            invocation.getArgument(1),
                            HealthStatus.UP,
                            100,
                            null
                    );
                });

        mockMvc.perform(get("/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("DEGRADED"))
                .andExpect(jsonPath("$.healthyServices").value(2))
                .andExpect(jsonPath("$.unhealthyServices").value(1));
    }

    @Test
    void shouldReturnServiceUnavailableWhenAllServicesAreDown()
            throws Exception {
        when(healthChecker.check(anyString(), anyString()))
                .thenAnswer(invocation -> new ServiceHealth(
                        invocation.getArgument(0),
                        invocation.getArgument(1),
                        HealthStatus.DOWN,
                        100,
                        "Connection or network failure"
                ));

        mockMvc.perform(get("/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("DOWN"))
                .andExpect(jsonPath("$.healthyServices").value(0))
                .andExpect(jsonPath("$.unhealthyServices").value(3));
    }
}
