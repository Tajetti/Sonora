package br.com.tajetti.backend.track.service;

import java.util.UUID;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import br.com.tajetti.backend.track.dto.response.SearchTrackResponseDTO;


@Component 
public class TrackSelectionStore {
    Cache<UUID, SearchTrackResponseDTO> selections = Caffeine.newBuilder()
                                                        .maximumSize(1000)
                                                        .expireAfterWrite(5, TimeUnit.MINUTES)
                                                        .build();

    public UUID save(SearchTrackResponseDTO request) {
        var generatedUuid = UUID.randomUUID();
        selections.put(generatedUuid, request);
        return generatedUuid;
    }

    public Optional<SearchTrackResponseDTO> search(UUID uuid) {
        var result = selections.getIfPresent(uuid);
        return Optional.ofNullable(result);
    }
}
