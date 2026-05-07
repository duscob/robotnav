package dev.duscob.robotnav.api;

import dev.duscob.robotnav.domain.Direction;
import dev.duscob.robotnav.domain.NavigationStatus;
import dev.duscob.robotnav.service.NavigationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NavigationController.class)
class NavigationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NavigationService service;

    @Test
    void validRequestReturns200AndExpectedBody() throws Exception {
        when(service.execute(any())).thenReturn(
            new NavigationResponse(2, 2, Direction.E, NavigationStatus.SUCCESS));

        String body = """
            {
              "width": 5,
              "height": 5,
              "startX": 0,
              "startY": 0,
              "startDirection": "N",
              "obstacles": [],
              "commands": "FFRFF"
            }
            """;

        mockMvc.perform(post("/navigate").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.x").value(2))
            .andExpect(jsonPath("$.y").value(2))
            .andExpect(jsonPath("$.direction").value("E"))
            .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void invalidCommandCharacterReturns400() throws Exception {
        String body = """
            {
              "width": 5,
              "height": 5,
              "startX": 0,
              "startY": 0,
              "startDirection": "N",
              "obstacles": [],
              "commands": "FXR"
            }
            """;

        mockMvc.perform(post("/navigate").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest());
        verify(service, never()).execute(any());
    }

    @Test
    void zeroWidthReturns400() throws Exception {
        String body = """
            {
              "width": 0,
              "height": 5,
              "startX": 0,
              "startY": 0,
              "startDirection": "N",
              "obstacles": [],
              "commands": ""
            }
            """;

        mockMvc.perform(post("/navigate").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest());
        verify(service, never()).execute(any());
    }

    @Test
    void serviceThrowingIllegalArgumentReturns400WithProblemDetail() throws Exception {
        when(service.execute(any())).thenThrow(
            new IllegalArgumentException("Starting position is on an obstacle: Position[x=1, y=1]"));

        String body = """
            {
              "width": 5,
              "height": 5,
              "startX": 1,
              "startY": 1,
              "startDirection": "N",
              "obstacles": [{"x": 1, "y": 1}],
              "commands": ""
            }
            """;

        mockMvc.perform(post("/navigate").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.title").value("Invalid request"))
            .andExpect(jsonPath("$.detail").value(
                "Starting position is on an obstacle: Position[x=1, y=1]"));
    }
}
