package org.example.domain.vo;

import lombok.Data;
import org.springframework.cglib.core.Local;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class NoteVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String title;

    private LocalDate pubTime;

    private Long noteId;

    private Long typeId;

}
