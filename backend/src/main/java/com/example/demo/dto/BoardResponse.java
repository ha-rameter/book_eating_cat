package com.example.demo.dto;

import com.example.demo.entity.Board;
import lombok.Getter;

@Getter
public class BoardResponse {
    private final Long id;
    private final String code;
    private final String name;
    private final String description;
    private final Boolean bookRequired;
    private final Integer sortOrder;
    private final Boolean active;

    public BoardResponse(Board board) {
        this.id = board.getId();
        this.code = board.getCode();
        this.name = board.getName();
        this.description = board.getDescription();
        this.bookRequired = board.getBookRequired();
        this.sortOrder = board.getSortOrder();
        this.active = board.getActive();
    }
}
