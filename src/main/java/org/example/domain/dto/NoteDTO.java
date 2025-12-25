package org.example.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.cglib.core.Local;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;


@Data
public class NoteDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;


    @NotNull
    private Integer page;

    @NotNull
    private Integer size;


    private String keyword;


    private Long userId;

    private LocalDate startDate;

    private LocalDate endDate;

    private Long typeId;

}
