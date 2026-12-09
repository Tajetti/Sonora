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
}
