package br.com.tajetti.backend.track.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.tajetti.backend.track.service.TrackService;
import jakarta.validation.Valid;
import br.com.tajetti.backend.track.dto.request.SaveTrackRequestDTO;
import br.com.tajetti.backend.track.dto.response.SearchTrackResponseDTO;
import br.com.tajetti.backend.track.dto.response.TrackResponseDTO;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController 
@RequestMapping("/api/v1/tracks")
public class TrackController {

    private final TrackService trackService;

    public TrackController(TrackService trackService) {
        this.trackService = trackService;
    }

    @GetMapping("/search")
    public ResponseEntity<List<SearchTrackResponseDTO>> getTracks(@Valid @RequestParam String query, @RequestParam(defaultValue = "5") int qtmusic) {
        var execution = trackService.searchTracks(query, qtmusic);
        return ResponseEntity.ok().body(execution);
    }

    @PostMapping
    public ResponseEntity<TrackResponseDTO> saveMusic(@Valid @RequestBody SaveTrackRequestDTO request) {
        var execution = trackService.saveTrack(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(execution);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrackResponseDTO> listTrackById(@PathVariable("id") UUID uuid) {
        var result = trackService.listTrackById(uuid);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }
    
    @GetMapping("/{id}/audio")
    public ResponseEntity<FileSystemResource> getAudioById(@PathVariable("id") UUID uuid) {
        var result = trackService.getAudio(uuid);
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.valueOf("audio/ogg")).body(result);
    }
    
    
}
