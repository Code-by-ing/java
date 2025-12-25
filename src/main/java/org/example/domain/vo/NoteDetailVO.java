package org.example.domain.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.Date;


@Data
public class NoteDetailVO {

    private Long noteId;


    private String title;


    private String content;


    private Long typeId;


    private LocalDate pubTime;


    private String imageUrl;

    private Long userId;
}