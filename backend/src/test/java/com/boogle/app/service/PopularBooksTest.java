package com.boogle.app.service;

import com.boogle.app.dto.BookResponse;
import com.boogle.app.entity.Book;
import com.boogle.app.entity.Member;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.sql.init.mode=never")
@Import(BookService.class)
class PopularBooksTest {
    @Autowired private BookService bookService;
    @Autowired private EntityManager entityManager;

    @Test
    void countsAndPagesOnlyBooksWithLikes() {
        Member member = new Member();
        member.setUsername("독자");
        entityManager.persist(member);
        saveBook(member, "좋아요 없음", 0, 5.0);
        assertThat(bookService.findPopularBooks(1, 2, null).getTotalElements()).isZero();

        saveBook(member, "별점 낮은 책", 1, 3.0);
        saveBook(member, "별점 높은 책", 1, 5.0);
        saveBook(member, "좋아요 많은 책", 2, 4.0);

        Page<BookResponse> first = bookService.findPopularBooks(1, 2, null);
        assertThat(first.getTotalElements()).isEqualTo(3);
        assertThat(first.getContent()).extracting(BookResponse::getTitle)
                .containsExactly("좋아요 많은 책", "별점 높은 책");
        assertThat(bookService.findPopularBooks(2, 2, null).getContent()).extracting(BookResponse::getTitle)
                .containsExactly("별점 낮은 책");
    }

    private void saveBook(Member member, String title, int likeCount, double rating) {
        Book book = new Book();
        book.setMember(member);
        book.setTitle(title);
        book.setAuthor("저자");
        book.setContents("인기 도서 조회 테스트용 도서입니다.");
        book.setLikeCount(likeCount);
        book.setRating(rating);
        entityManager.persist(book);
    }
}
