package com.maggie.assigmentapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AssigmentAppApplicationTests {

    @Autowired
    private MockMvc mockMvc;


    @Test
    void testFetchEarthquakes() throws Exception {
        mockMvc.perform(post("/api/earthquakes/fetch"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAllEarthquakes() throws Exception {
        mockMvc.perform(get("/api/earthquakes"))
                .andExpect(status().isOk());
    }

}
