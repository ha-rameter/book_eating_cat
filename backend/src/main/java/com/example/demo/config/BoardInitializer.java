package com.example.demo.config;

import com.example.demo.entity.Board;
import com.example.demo.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class BoardInitializer implements CommandLineRunner {
    private final BoardRepository boardRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (boardRepository.count() > 0) {
            return;
        }
        addBoard("FREE", "교감", "책과 산책, 일상 이야기를 자유롭게 나눠요.", false, 1);
        addBoard("RECOMMEND", "도서 추천", "함께 읽고 싶은 책을 추천해 주세요.", true, 2);
        addBoard("REPORT", "독후감", "읽고 난 마음을 기록해요.", true, 3);
    }

    private void addBoard(String code, String name, String description, boolean bookRequired, int sortOrder) {
        Board board = new Board();
        board.setCode(code);
        board.setName(name);
        board.setDescription(description);
        board.setBookRequired(bookRequired);
        board.setSortOrder(sortOrder);
        boardRepository.save(board);
    }
}
