package br.com.tajetti.backend.track.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.tajetti.backend.track.dto.request.SaveTrackRequestDTO;
import br.com.tajetti.backend.track.dto.response.SearchTrackResponseDTO;
import br.com.tajetti.backend.track.entity.Track;
import br.com.tajetti.backend.track.repository.TrackRepository;


@Service 
public class TrackService {
    
    public final YtDlpService ytDlpService;
    public final TrackRepository trackRepository;

    public TrackService(YtDlpService ytDlpService, TrackRepository trackRepository) {
        this.ytDlpService = ytDlpService;
        this.trackRepository = trackRepository;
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

        return ytDlpService.searchTracks(query, quantityMusic);
    }

    public Track saveTrack(SaveTrackRequestDTO request) {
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

        var trackExists = trackRepository.findBySourceId(request.getSourceId());

        if (trackExists.isPresent()) {
            return trackExists.get();
        }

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
