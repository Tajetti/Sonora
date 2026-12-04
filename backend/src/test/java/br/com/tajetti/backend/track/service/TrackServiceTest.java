package br.com.tajetti.backend.track.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.tajetti.backend.track.dto.request.SaveTrackRequestDTO;
import br.com.tajetti.backend.track.dto.response.SearchTrackResponseDTO;
import br.com.tajetti.backend.track.repository.TrackRepository;
import br.com.tajetti.backend.track.entity.Track;

@ExtendWith (MockitoExtension.class)
public class TrackServiceTest {

    @Mock 
    private YtDlpService ytDlpService;

    @Mock 
    private TrackRepository trackRepository;

    @InjectMocks 
    private TrackService trackService;

    @Test
    @DisplayName("should register a track when everything is ok")
    void shouldRegisterTrack(){
        SaveTrackRequestDTO request = new SaveTrackRequestDTO();
        request.setSourceId("317935719");
        request.setTitle("Leonardo beber beber");
    
        when(trackRepository.findBySourceId(request.getSourceId()))
            .thenReturn(Optional.empty());

        trackService.saveTrack(request);

        verify(trackRepository).save(any(Track.class));
    }

    @Test 
    @DisplayName("should throw a exception when the track is not available or wrong")
    void shouldNotRegisterTrackBecauseAlreadyExists(){
        Track track = new Track();
        track.setSourceId("RDh6TQQZKX0rI");
        track.setTitle("Al compás de mi caballo - Los imperials");
        track.setSourceUrl("https://www.youtube.com/watch?v=h6TQQZKX0rI&list=RDh6TQQZKX0rI&start_radio=1");
        track.setThumbnailUrl("https://i.ytimg.com/vi/h6TQQZKX0rI/hqdefault.jpg");
        track.setChannelName("Los imperials");
        track.setUploaderName("Los imperials");
        track.setDurationSeconds(208);
        

        SaveTrackRequestDTO request = new SaveTrackRequestDTO();
        request.setSourceId("RDh6TQQZKX0rI");
        request.setTitle("Al compás de mi caballo - Los imperials");

        when(trackRepository.findBySourceId(request.getSourceId())).thenReturn(Optional.of(track));
    
        Track resultado = trackService.saveTrack(request);

        assertSame(track, resultado);
        verify(trackRepository, never()).save(any(Track.class));
    }

    @Test 
    @DisplayName("should throw a exception when the track is not available or wrong")
    void shouldNotRegisterTrackBecauseSourceIDisEmpty(){
        SaveTrackRequestDTO request = new SaveTrackRequestDTO();
        request.setSourceId("");
        request.setTitle("as rosas não falam cartola");

        var exception = assertThrows(IllegalArgumentException.class, () -> {
            trackService.saveTrack(request);
        });

        assertEquals("O sourceId está vazio. Escolha outra música ou video", exception.getMessage());
    }

    @Test 
    @DisplayName("should throw a exception when the track is not available or wrong")
    void shouldNotRegisterTrackBecauseTitleisEmpty(){
        SaveTrackRequestDTO request = new SaveTrackRequestDTO();
        request.setSourceId("423423234");
        request.setTitle("  ");

        var exception = assertThrows(IllegalArgumentException.class, () -> {
            trackService.saveTrack(request);
        });

        assertEquals("O titulo do vídeo não pode ser vazio", exception.getMessage());
    }

    // Testes com buscas do yt-dlp
    @Test
    @DisplayName("should return five tracks when everything is ok")
    void shouldReturnFiveTracks() {
        List<SearchTrackResponseDTO> tracks = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            SearchTrackResponseDTO track = new SearchTrackResponseDTO();
            track.setTitle("Música " + i);
            track.setChannelName("Canal teste");

            tracks.add(track);
        }

        when(ytDlpService.searchTracks("Leonardo", 5))
            .thenReturn(tracks);

        List<SearchTrackResponseDTO> execution =
            trackService.searchTracks("Leonardo", 5);

        assertEquals(5, execution.size());
        assertNotNull(execution.get(0).getTitle());
        assertNotNull(execution.get(0).getChannelName());

        verify(ytDlpService).searchTracks("Leonardo", 5);
    }

    @Test 
    @DisplayName("should return 20 tracks when everything is ok")
    void shouldExecuteYtDlpAndReturnTwentyTracks(){
        List<SearchTrackResponseDTO> tracks = new ArrayList<>();

        for (int i = 0; i < 20; i++) {
            SearchTrackResponseDTO track = new SearchTrackResponseDTO();
            track.setTitle("Música " + i);
            track.setChannelName("Canal teste");

            tracks.add(track);
        }

        when(ytDlpService.searchTracks("Leonardo", 20))
            .thenReturn(tracks);

        List<SearchTrackResponseDTO> execution =
            trackService.searchTracks("Leonardo", 20);

        assertEquals(20, execution.size());
        assertNotNull(execution.get(0).getTitle());
        assertNotNull(execution.get(0).getChannelName());

        verify(ytDlpService).searchTracks("Leonardo", 20);
    }

    @Test
    @DisplayName("should return a illegal argument when the argument quantity music is zero")
    void shouldExecuteYtDlpAndReturnIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            trackService.searchTracks("Leonardo", 0);
        });

        assertEquals("A quantidade de músicas deve ser maior que zero", exception.getMessage());
    }

    @Test
    @DisplayName("should return a illegal argumento when the argument quantity music is bigger than zero")
    void shouldExecuteSearchTracksAndReturnTracksLimit() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            trackService.searchTracks("Leonardo", 21);
        });

        assertEquals("A quantidade de músicas deve ser menor ou igual a 20", exception.getMessage());
    }

    @Test
    @DisplayName("should return a Exception when query is blank")
    void shouldExecuteSearchTracksAndReturnQueryCantBeEmpty() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            trackService.searchTracks("", 5);
        });

        assertEquals("A pesquisa não pode ser vazia", exception.getMessage());;
    }

    @Test 
    @DisplayName("should return a exception when query is trim")
    void shouldExecuteSearchTrackAndReturnExceptionSayingQueryNeedsText() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            trackService.searchTracks("     ", 5);
        });

        assertEquals("A pesquisa não pode ser vazia", exception.getMessage());

    }

    @Test 
    @DisplayName("should return an exception when quantity music is less than 0")
    void shouldExecuteSearchTrackAndReturnExceptionBiggerThanZero(){
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            trackService.searchTracks("leonardo", -1);
        });

        assertEquals("A quantidade de músicas deve ser maior que zero", exception.getMessage());
    }
}
