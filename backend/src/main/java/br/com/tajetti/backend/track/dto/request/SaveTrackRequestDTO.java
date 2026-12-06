package br.com.tajetti.backend.track.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaveTrackRequestDTO {

    @NotNull (message = "A referência de faixa é obrigatória.")
    private UUID selectionUuid;

    @Size (max = 255, message = "O limite de caracteres deve ser menor que 255")
    private String sourceId;
    
    @Size (max = 255, message = "O limite de caracteres deve ser menor que 255")
    private String title;
    
    private String sourceUrl;
    
    private String thumbnailUrl;
    
    private String channelName;
    
    private String uploaderName;
    
    private Integer durationSeconds;
}
