package br.com.tajetti.backend.track.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.tajetti.backend.track.dto.request.SaveTrackRequestDTO;
import br.com.tajetti.backend.track.dto.response.SearchTrackResponseDTO;
import br.com.tajetti.backend.track.repository.TrackRepository;
import br.com.tajetti.backend.track.entity.Track;


@Service 
public class TrackService {
    
    public final YtDlpService ytDlpService;
    public final TrackRepository trackRepository;
    public final TrackSelectionStore trackSelectionStore;

    public TrackService(
        YtDlpService ytDlpService, 
        TrackRepository trackRepository,
        TrackSelectionStore trackSelectionStore
    ) {
        this.ytDlpService = ytDlpService;
        this.trackRepository = trackRepository;
        this.trackSelectionStore = trackSelectionStore;
    }

    public List<SearchTrackResponseDTO> searchTracks(String query, int quantityMusic) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                "A pesquisa não pode ser vazia"
            );
        }

        if(quantityMusic <= 0) {
            throw new IllegalArgumentException(
                "A quantidade de músicas deve ser maior que zero"
            );
        }

        if (quantityMusic > 20) {
            throw new IllegalArgumentException(
                "A quantidade de músicas deve ser menor ou igual a 20"
            );
        }  
        
        var tracks = ytDlpService.searchTracks(query, quantityMusic);

        for (SearchTrackResponseDTO track : tracks){
            var selectionUuid = trackSelectionStore.save(track);
            track.setSelectionUuid(selectionUuid);
        }

        return tracks; 
    }

    public Track saveTrack(SaveTrackRequestDTO request) {
        var selectionUuid = request.getSelectionUuid();

        var result = trackSelectionStore.search(selectionUuid);

        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                "Dados inválidos! Faça uma nova busca!"
            );
        }

        if(request.getSourceId() == null || request.getSourceId().isBlank()) {
            throw new IllegalArgumentException(
                "O sourceId está vazio. Escolha outra música ou video"
            );
        }

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                "O titulo do vídeo não pode ser vazio"
            );
        }

        var trackExists = result.get();

        Track newTrack = new Track();
        newTrack.setSourceId(request.getSourceId());
        newTrack.setTitle(request.getTitle());
        newTrack.setSourceUrl(request.getSourceUrl());
        newTrack.setThumbnailUrl(request.getThumbnailUrl());
        newTrack.setChannelName(request.getChannelName());
        newTrack.setUploaderName(request.getUploaderName());
        newTrack.setDurationSeconds(request.getDurationSeconds());

        var saveTrack = trackRepository.save(newTrack);
        return saveTrack;
    }
}
