package com.shapepractice.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
class GameControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsLevelCatalog() throws Exception {
        mockMvc.perform(get("/api/levels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].number").value(1))
                .andExpect(jsonPath("$[0].title").value("Straight Line"))
                .andExpect(jsonPath("$[0].type").value("line"))
                .andExpect(jsonPath("$[0].start.x").value(180.0))
                .andExpect(jsonPath("$[0].start.y").value(320.0))
                .andExpect(jsonPath("$[0].end.x").value(780.0))
                .andExpect(jsonPath("$[0].end.y").value(320.0));
    }

    @Test
    void accurateStrokePasses() throws Exception {
        mockMvc.perform(post("/api/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "levelNumber": 1,
                                  "points": [
                                    {"x": 180, "y": 320},
                                    {"x": 480, "y": 320},
                                    {"x": 780, "y": 320}
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.score").value(100));
    }

    @Test
    void inaccurateStrokeFails() throws Exception {
        mockMvc.perform(post("/api/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "levelNumber": 1,
                                  "points": [
                                    {"x": 180, "y": 320},
                                    {"x": 480, "y": 420},
                                    {"x": 780, "y": 320}
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(false))
                .andExpect(jsonPath("$.score").value(0));
    }

    @Test
    void missingPointsAreTreatedAsAnEmptyStroke() throws Exception {
        mockMvc.perform(post("/api/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"levelNumber": 1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(false))
                .andExpect(jsonPath("$.score").value(0));
    }

    @Test
    void nullPointIsRejected() throws Exception {
        mockMvc.perform(post("/api/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"levelNumber": 1, "points": [null]}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownLevelReturnsNotFound() throws Exception {
        mockMvc.perform(post("/api/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"levelNumber": 99, "points": [{"x": 0, "y": 0}]}
                                """))
                .andExpect(status().isNotFound());
    }
}
