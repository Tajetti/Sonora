package br.com.tajetti.backend.track.dto.response;

import java.util.UUID;

import br.com.tajetti.backend.track.entity.Track;

public record TrackResponseDTO(
    UUID id, 
    String title, 
    String thumbnailUrl, 
    String channelName, 
    Integer durationSeconds
) {
    public static TrackResponseDTO from(Track track){
        return new TrackResponseDTO(
            track.getId(),
            track.getTitle(),
            track.getThumbnailUrl(),
            track.getChannelName(),
            track.getDurationSeconds()
        );
    }
} 
