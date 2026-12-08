package com.boogle.app.service;

import com.boogle.app.entity.Board;
import com.boogle.app.dto.BoardRequest;
import com.boogle.app.dto.BoardResponse;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.exception.DuplicateException;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardService {
    private final BoardRepository boardRepository;

    @Transactional(readOnly = true)
    public List<BoardResponse> findBoards(boolean includeHidden) {
        List<Board> boards = includeHidden
                ? boardRepository.findAllByOrderBySortOrderAsc()
                : boardRepository.findByActiveTrueOrderBySortOrderAsc();
        return boards.stream().map(BoardResponse::new).toList();
    }

    @Transactional
    public BoardResponse create(BoardRequest request) {
        if (request.getCode() == null || request.getName() == null || request.getName().isBlank()) {
            throw new BadRequestException("게시판 코드와 이름은 필수입니다.");
        }
        if (boardRepository.existsByCode(request.getCode())) {
            throw new DuplicateException("이미 있는 게시판 코드예요.");
        }

        Board board = new Board();
        board.setCode(request.getCode());
        apply(board, request);
        return new BoardResponse(boardRepository.save(board));
    }

    @Transactional
    public BoardResponse update(Long id, BoardRequest request) {
        Board board = getBoard(id);
        if (request.getName() != null && request.getName().isBlank()) {
            throw new BadRequestException("게시판 이름을 입력해 주세요.");
        }
        if (request.getCode() != null && !request.getCode().equals(board.getCode())) {
            if (boardRepository.existsByCode(request.getCode())) {
                throw new DuplicateException("이미 있는 게시판 코드예요.");
            }
            board.setCode(request.getCode());
        }
        apply(board, request);
        return new BoardResponse(board);
    }

    @Transactional(readOnly = true)
    public Board getBoard(Long id) {
        return boardRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("게시판을 찾을 수 없어요."));
    }

    @Transactional(readOnly = true)
    public Board getBoardByCode(String code) {
        return boardRepository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("게시판을 찾을 수 없어요."));
    }

    private void apply(Board board, BoardRequest request) {
        if (request.getName() != null) {
            board.setName(request.getName().trim());
        }
        if (request.getDescription() != null) {
            board.setDescription(request.getDescription().trim());
        }
        if (request.getBookRequired() != null) {
            board.setBookRequired(request.getBookRequired());
        }
        if (request.getSortOrder() != null) {
            board.setSortOrder(request.getSortOrder());
        }
        if (request.getActive() != null) {
            board.setActive(request.getActive());
        }
    }
}
