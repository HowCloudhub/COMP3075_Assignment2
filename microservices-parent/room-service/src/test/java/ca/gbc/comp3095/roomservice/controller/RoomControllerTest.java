package ca.gbc.comp3095.roomservice.controller;

import ca.gbc.comp3095.roomservice.dto.RoomResponse;
import ca.gbc.comp3095.roomservice.service.RoomService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.mock.http.server.reactive.MockServerHttpRequest.post;
/*
@WebMvcTest(RoomController.class)
class RoomControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private RoomService roomService;
    @Test
    void createRoom_returnsCreated() throws Exception {
        when(roomService.createRoom(any())).thenReturn(
                new RoomResponse();
        mockMvc.perform(post("/api/room")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
{"name":"Laptop","price":1299.99}
"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laptop"));
    }
}*/

