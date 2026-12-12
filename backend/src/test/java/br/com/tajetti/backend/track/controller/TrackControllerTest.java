package br.com.tajetti.backend.track.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.tajetti.backend.track.dto.response.SearchTrackResponseDTO;
import br.com.tajetti.backend.track.dto.response.TrackResponseDTO;
import br.com.tajetti.backend.track.service.TrackService;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

@WebMvcTest(TrackController.class) // definindo que a classe vai ser TrackController.
public class TrackControllerTest {
   
    @Autowired
    private MockMvc mockMvc; // permite simular requisições http

    @MockitoBean //Simulamos a requisição (podemos escolher req e retorno). Ele não executa a trackcontroller de verdade.
    private TrackService trackService;
    
    @Test
    void shouldReturnBadRequestWhenQuantityExceedsLimit() throws Exception {
        when(trackService.searchTracks("Leonardo", 21))
            .thenThrow(new IllegalArgumentException(
                "A quantidade de músicas deve ser menor ou igual a 20"
            ));

        mockMvc.perform(get("/api/v1/tracks/search")
                .param("query", "Leonardo")
                .param("qtmusic", "21"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnSuccessWhenParamsIsValid() throws Exception{
        when(trackService.searchTracks("Leonardo", 5))
            .thenReturn(List.of());
    
        mockMvc.perform(get("/api/v1/tracks/search")
            .param("query", "Leonardo")
            .param("qtmusic", "5"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
    }

    @Test 
    void shouldReturnTrackAsJson() throws Exception{
        UUID selectionUuid = UUID.randomUUID();
        SearchTrackResponseDTO track = new SearchTrackResponseDTO();
        track.setSelectionUuid(selectionUuid);
        track.setSourceId("1231251361247247254");
        track.setTitle("Beber Beber");

        when(trackService.searchTracks("Leonardo", 5))
            .thenReturn(List.of(track));

        mockMvc.perform(get("/api/v1/tracks/search")
            .param("query", "Leonardo")
            .param("qtmusic", "5"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("Beber Beber"))
        .andExpect(jsonPath("$[0].selectionUuid").value(selectionUuid.toString()));
    }

    @Test
    void shouldSaveTrackGivenOnlySelectionUuid() throws Exception {
        UUID selectionUuid = UUID.randomUUID();
        TrackResponseDTO track = new TrackResponseDTO(
            UUID.randomUUID(),
            "Beber Beber",
            "https://i.ytimg.com/vi/12312513612/hqdefault.jpg",
            "Canal teste",
            180
        );

        when(trackService.saveTrack(argThat(request -> selectionUuid.equals(request.getSelectionUuid()))))
            .thenReturn(track);

        mockMvc.perform(post("/api/v1/tracks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"selectionUuid": "%s"}
                    """.formatted(selectionUuid)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(track.id().toString()))
            .andExpect(jsonPath("$.title").value(track.title()));
    }

    @Test
    void shouldRejectSaveWithoutSelectionUuid() throws Exception {
        mockMvc.perform(post("/api/v1/tracks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("A referência de faixa é obrigatória."));

        verifyNoInteractions(trackService);
    }

}
