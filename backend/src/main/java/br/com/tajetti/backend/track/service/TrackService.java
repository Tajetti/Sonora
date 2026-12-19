package br.com.tajetti.backend.track.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.core.io.FileSystemResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import br.com.tajetti.backend.exception.SelectionExpiredException;
import br.com.tajetti.backend.exception.TrackNotFoundException;
import br.com.tajetti.backend.track.dto.request.SaveTrackRequestDTO;
import br.com.tajetti.backend.track.dto.response.SearchTrackResponseDTO;
import br.com.tajetti.backend.track.dto.response.TrackResponseDTO;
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

    public TrackResponseDTO saveTrack(SaveTrackRequestDTO request) {
        var selectionUuid = request.getSelectionUuid();

        var result = trackSelectionStore.search(selectionUuid);

        if (result.isEmpty()) {
            throw new SelectionExpiredException(
                "Dados inválidos! Faça uma nova busca!"
            );
        }

        var selectedTrack = result.get();

        if(selectedTrack.getSourceId() == null || selectedTrack.getSourceId().isBlank()) {
            throw new IllegalArgumentException(
                "O sourceId está vazio. Escolha outra música ou video"
            );
        }

        if (selectedTrack.getTitle() == null || selectedTrack.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                "O titulo do vídeo não pode ser vazio"
            );
        }

        var existingTrack = trackRepository.findBySourceId(selectedTrack.getSourceId());

        if (!existingTrack.isEmpty()) {
            return TrackResponseDTO.from(existingTrack.get());
        }

        Track newTrack = new Track();
        newTrack.setSourceId(selectedTrack.getSourceId());
        newTrack.setTitle(selectedTrack.getTitle());
        newTrack.setSourceUrl(selectedTrack.getSourceUrl());
        newTrack.setThumbnailUrl(selectedTrack.getThumbnailUrl());
        newTrack.setChannelName(selectedTrack.getChannelName());
        newTrack.setUploaderName(selectedTrack.getUploaderName());
        newTrack.setDurationSeconds(selectedTrack.getDurationSeconds());

        try{
            var savedTrack = trackRepository.saveAndFlush(newTrack);
            ytDlpService.downloadTrack(savedTrack.getId(), savedTrack.getSourceUrl());
            return TrackResponseDTO.from(savedTrack);
        } catch (DataIntegrityViolationException e) {
            Track track = trackRepository.findBySourceId(selectedTrack.getSourceId()).orElseThrow(() -> e);
            return TrackResponseDTO.from(track);
        }
    }

    public TrackResponseDTO listTrackById(UUID uuid) {
        if(uuid == null) {
            throw new IllegalArgumentException(
                "Para encontrar uma música, é necessário enviar um id válido!"
            );
        }

        var result = trackRepository.findById(uuid);
        
        if (result.isEmpty() || result == null) {
            throw new TrackNotFoundException(
                "Música não encontrada"
            );
        }
    
        Track selectedTrack = result.get();
        
        TrackResponseDTO foundTrack = TrackResponseDTO.from(selectedTrack);

        return foundTrack;

    }

    public FileSystemResource getAudio(UUID uuid) {
        var existingMusic = trackRepository.findById(uuid);

        if(!existingMusic.isPresent()) {
            throw new TrackNotFoundException("A música não foi encontrada!");
        }

        return new FileSystemResource("../tracks-installed/" + uuid + ".opus");
    }
}
