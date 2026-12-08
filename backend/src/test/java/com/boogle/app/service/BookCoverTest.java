package com.boogle.app.service;

import com.boogle.app.dto.BookRequest;
import com.boogle.app.entity.Member;
import com.boogle.app.repository.BookRepository;
import com.boogle.app.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"GOOGLE_CLIENT_ID=test", "GOOGLE_CLIENT_SECRET=test",
        "spring.datasource.url=jdbc:h2:mem:book-cover-test"})
@Transactional
class BookCoverTest {
    @Autowired BookService bookService;
    @Autowired BookRepository books;
    @Autowired MemberRepository members;

    @Test
    void storesImageBytesAndReturnsOnlyBase64() {
        Member member = new Member();
        member.setUsername("테스트 독자");
        members.save(member);

        BookRequest request = new BookRequest();
        request.setTitle("표지 테스트");
        request.setAuthor("테스트 저자");
        request.setContents("책 표지의 저장 형식을 확인합니다.");
        request.setCoverImageUrl("iVBORw==");
        Long id = bookService.create(request, member).getId();

        assertThat(books.findById(id).orElseThrow().getImage()).isEqualTo(new byte[]{(byte) 0x89, 'P', 'N', 'G'});
        assertThat(bookService.findById(id, null).getCoverImageUrl()).isEqualTo("iVBORw==");

        BookRequest edit = new BookRequest();
        edit.setTitle("바뀐 제목");
        assertThat(bookService.update(id, edit, member).getCoverImageUrl()).isEqualTo("iVBORw==");
        edit.setCoverImageUrl("");
        assertThat(bookService.update(id, edit, member).getCoverImageUrl()).isEmpty();
    }
}
