package com.boogle.app.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookRequest {
    private String title;
    private String author;
    private String contents;
    private String category;
    private String genre;
    private String coverImageUrl;
}
