package br.com.tajetti.backend.track.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.tajetti.backend.exception.SelectionExpiredException;
import br.com.tajetti.backend.track.dto.request.SaveTrackRequestDTO;
import br.com.tajetti.backend.track.dto.response.SearchTrackResponseDTO;
import br.com.tajetti.backend.track.dto.response.TrackResponseDTO;
import br.com.tajetti.backend.track.repository.TrackRepository;
import br.com.tajetti.backend.track.entity.Track;

@ExtendWith (MockitoExtension.class)
public class TrackServiceTest {

    @Mock 
    private YtDlpService ytDlpService;

    @Mock 
    private TrackRepository trackRepository;

    @Mock
    private TrackSelectionStore trackSelectionStore;

    @InjectMocks 
    private TrackService trackService;

    @Test
    void shouldRegisterTrackUsingCachedMetadata() {
        UUID selectionUuid = UUID.randomUUID();
        SaveTrackRequestDTO request = new SaveTrackRequestDTO();
        request.setSelectionUuid(selectionUuid);

        SearchTrackResponseDTO selectedTrack = new SearchTrackResponseDTO();
        selectedTrack.setSourceId("317935719");
        selectedTrack.setTitle("Leonardo beber beber");
        selectedTrack.setSourceUrl("https://www.youtube.com/watch?v=317935719");
        selectedTrack.setThumbnailUrl("https://i.ytimg.com/vi/317935719/hqdefault.jpg");
        selectedTrack.setChannelName("Canal teste");
        selectedTrack.setUploaderName("Uploader teste");
        selectedTrack.setDurationSeconds(180);

        when(trackSelectionStore.search(selectionUuid)).thenReturn(Optional.of(selectedTrack));
        when(trackRepository.findBySourceId(selectedTrack.getSourceId())).thenReturn(Optional.empty());
        when(trackRepository.saveAndFlush(any(Track.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TrackResponseDTO response = trackService.saveTrack(request);

        ArgumentCaptor<Track> trackCaptor = ArgumentCaptor.forClass(Track.class);
        verify(trackRepository).saveAndFlush(trackCaptor.capture());
        Track savedTrack = trackCaptor.getValue();

        assertEquals(selectedTrack.getSourceId(), savedTrack.getSourceId());
        assertEquals(selectedTrack.getTitle(), savedTrack.getTitle());
        assertEquals(selectedTrack.getSourceUrl(), savedTrack.getSourceUrl());
        assertEquals(selectedTrack.getThumbnailUrl(), savedTrack.getThumbnailUrl());
        assertEquals(selectedTrack.getChannelName(), savedTrack.getChannelName());
        assertEquals(selectedTrack.getUploaderName(), savedTrack.getUploaderName());
        assertEquals(selectedTrack.getDurationSeconds(), savedTrack.getDurationSeconds());
        assertEquals(TrackResponseDTO.from(savedTrack), response);
    }

    @Test
    void shouldReturnExistingTrackWithoutSavingAgain() {
        UUID selectionUuid = UUID.randomUUID();
        SaveTrackRequestDTO request = new SaveTrackRequestDTO();
        request.setSelectionUuid(selectionUuid);

        SearchTrackResponseDTO selectedTrack = new SearchTrackResponseDTO();
        selectedTrack.setSourceId("h6TQQZKX0rI");
        selectedTrack.setTitle("Al compás de mi caballo");

        Track existingTrack = new Track();
        existingTrack.setSourceId(selectedTrack.getSourceId());
        existingTrack.setTitle(selectedTrack.getTitle());

        when(trackSelectionStore.search(selectionUuid)).thenReturn(Optional.of(selectedTrack));
        when(trackRepository.findBySourceId(selectedTrack.getSourceId())).thenReturn(Optional.of(existingTrack));

        TrackResponseDTO result = trackService.saveTrack(request);

        assertEquals(TrackResponseDTO.from(existingTrack), result);
        verify(trackRepository, never()).saveAndFlush(any(Track.class));
    }

    @Test
    void shouldRejectSelectedTrackWithoutSourceId() {
        UUID selectionUuid = UUID.randomUUID();
        SaveTrackRequestDTO request = new SaveTrackRequestDTO();
        request.setSelectionUuid(selectionUuid);

        SearchTrackResponseDTO selectedTrack = new SearchTrackResponseDTO();
        selectedTrack.setSourceId("");
        selectedTrack.setTitle("As rosas não falam");
        when(trackSelectionStore.search(selectionUuid)).thenReturn(Optional.of(selectedTrack));

        var exception = assertThrows(IllegalArgumentException.class, () -> trackService.saveTrack(request));

        assertEquals("O sourceId está vazio. Escolha outra música ou video", exception.getMessage());
        verifyNoInteractions(trackRepository);
    }

    @Test
    void shouldRejectSelectedTrackWithBlankTitle() {
        UUID selectionUuid = UUID.randomUUID();
        SaveTrackRequestDTO request = new SaveTrackRequestDTO();
        request.setSelectionUuid(selectionUuid);

        SearchTrackResponseDTO selectedTrack = new SearchTrackResponseDTO();
        selectedTrack.setSourceId("423423234");
        selectedTrack.setTitle("  ");
        when(trackSelectionStore.search(selectionUuid)).thenReturn(Optional.of(selectedTrack));

        var exception = assertThrows(IllegalArgumentException.class, () -> trackService.saveTrack(request));

        assertEquals("O titulo do vídeo não pode ser vazio", exception.getMessage());
        verifyNoInteractions(trackRepository);
    }

    @Test
    void shouldRejectSelectionNotFoundInCache() {
        UUID selectionUuid = UUID.randomUUID();
        SaveTrackRequestDTO request = new SaveTrackRequestDTO();
        request.setSelectionUuid(selectionUuid);
        when(trackSelectionStore.search(selectionUuid)).thenReturn(Optional.empty());

        var exception = assertThrows(SelectionExpiredException.class, () -> trackService.saveTrack(request));

        assertEquals("Dados inválidos! Faça uma nova busca!", exception.getMessage());
        verifyNoInteractions(trackRepository);
    }

    // Testes com buscas do yt-dlp
    @Test
    @DisplayName("should return five tracks when everything is ok")
    void shouldReturnFiveTracks() {
        List<SearchTrackResponseDTO> tracks = new ArrayList<>();
        List<UUID> selectionUuids = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            SearchTrackResponseDTO track = new SearchTrackResponseDTO();
            track.setTitle("Música " + i);
            track.setChannelName("Canal teste");

            UUID selectionUuid = UUID.randomUUID();
            when(trackSelectionStore.save(track)).thenReturn(selectionUuid);
            selectionUuids.add(selectionUuid);
            tracks.add(track);
        }

        when(ytDlpService.searchTracks("Leonardo", 5))
            .thenReturn(tracks);

        List<SearchTrackResponseDTO> execution =
            trackService.searchTracks("Leonardo", 5);

        assertEquals(5, execution.size());
        assertNotNull(execution.get(0).getTitle());
        assertNotNull(execution.get(0).getChannelName());
        assertEquals(selectionUuids, execution.stream().map(SearchTrackResponseDTO::getSelectionUuid).toList());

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
