package com.example.demo.controller;

import com.example.demo.entity.Member;
import com.example.demo.dto.BoardRequest;
import com.example.demo.dto.BoardResponse;
import com.example.demo.service.AuthService;
import com.example.demo.service.BoardService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/boards")
@RequiredArgsConstructor
public class BoardController {
    private final BoardService boardService;
    private final AuthService authService;

    @GetMapping
    public List<BoardResponse> getBoards(HttpSession session) {
        Member login = authService.findLoginMember(session);
        return boardService.findBoards(login != null && login.isAdmin());
    }

    @PostMapping
    public ResponseEntity<BoardResponse> createBoard(@Valid @RequestBody BoardRequest request, HttpSession session) {
        authService.requireAdmin(session);
        return ResponseEntity.status(HttpStatus.CREATED).body(boardService.create(request));
    }

    @PatchMapping("/{id}")
    public BoardResponse updateBoard(@PathVariable Long id, @Valid @RequestBody BoardRequest request,
                                     HttpSession session) {
        authService.requireAdmin(session);
        return boardService.update(id, request);
    }
}
