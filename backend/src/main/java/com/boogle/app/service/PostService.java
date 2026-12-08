package com.boogle.app.service;

import com.boogle.app.entity.Board;
import com.boogle.app.entity.Book;
import com.boogle.app.entity.Member;
import com.boogle.app.entity.Post;
import com.boogle.app.dto.PostRequest;
import com.boogle.app.dto.PostResponse;
import com.boogle.app.dto.PostUpdateRequest;
import com.boogle.app.exception.BadRequestException;
import com.boogle.app.exception.ForbiddenException;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.BookRepository;
import com.boogle.app.repository.PostRepository;
import com.boogle.app.repository.PostLikeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {
    private static final List<String> SEARCH_TYPES = List.of("title", "content", "author", "book");

    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final BoardService boardService;
    private final BookRepository bookRepository;

    @Transactional(readOnly = true)
    public Page<PostResponse> findPosts(String boardCode, Integer page, Integer size, String searchType, String keyword, Member login) {
        Board board = boardService.getBoardByCode(boardCode);
        if (!board.getActive() && (login == null || !login.isAdmin())) {
            throw new NotFoundException("게시판을 찾을 수 없어요.");
        }
        String type = (searchType != null && SEARCH_TYPES.contains(searchType)) ? searchType : "title";
        String word = (keyword == null || keyword.isBlank()) ? null : escapeLike(keyword.trim());
        int pageNumber = (page == null || page < 1) ? 0 : page - 1;
        int pageSize = (size == null || size < 1) ? 10 : Math.min(size, 50);

        return postRepository.search(board.getId(), type, word, PageRequest.of(pageNumber, pageSize))
                .map(post -> new PostResponse(post, false));
    }

    @Transactional(readOnly = true)
    public List<PostResponse> findPopular(Integer size) {
        int pageSize = (size == null || size < 1) ? 10 : Math.min(size, 50);
        return postRepository.findPopular(PageRequest.of(0, pageSize)).stream()
                .map(post -> new PostResponse(post, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public PostResponse findById(Long id, Member login) {
        Post post = getPost(id);
        if (!post.getBoard().getActive() && (login == null || !login.isAdmin())) {
            throw new NotFoundException("이야기를 찾을 수 없어요.");
        }
        PostResponse response = new PostResponse(post, true);
        response.setLiked(login != null && postLikeRepository.existsByPostIdAndMemberId(id, login.getId()));
        return response;
    }

    @Transactional
    public PostResponse create(PostRequest request, Member login) {
        Board board = boardService.getBoard(request.getBoardId());
        if (!board.getActive()) {
            throw new BadRequestException("지금은 글을 쓸 수 없는 게시판이에요.");
        }

        boolean notice = Boolean.TRUE.equals(request.getNotice());
        if (notice && !login.isAdmin()) {
            throw new ForbiddenException("알림말은 관리자만 작성할 수 있어요.");
        }
        if (board.getBookRequired() && request.getBookId() == null) {
            throw new BadRequestException("어떤 도서에 대한 글인지 선택해 주세요.");
        }

        Post post = new Post();
        post.setBoard(board);
        post.setMember(login);
        post.setNotice(notice);
        post.setTitle(request.getTitle().trim());
        post.setContents(request.getContent().trim());
        post.setCategory(textOrNull(request.getCategory()));
        if (request.getBookId() != null) {
            post.setBook(getBook(request.getBookId()));
        }
        return new PostResponse(postRepository.save(post), true);
    }

    @Transactional
    public PostResponse update(Long id, PostUpdateRequest request, Member login) {
        Post post = getPost(id);
        AuthService.checkOwner(post.getMember(), login);
        if ((post.getNotice() || request.getNotice() != null) && !login.isAdmin()) {
            throw new ForbiddenException("알림말은 관리자만 수정할 수 있어요.");
        }

        if (request.getTitle() != null) {
            post.setTitle(request.getTitle().trim());
        }
        if (request.getContent() != null) {
            post.setContents(request.getContent().trim());
        }
        if (request.getCategory() != null) {
            post.setCategory(textOrNull(request.getCategory()));
        }
        if (request.getBookId() != null) {
            post.setBook(getBook(request.getBookId()));
        }
        if (request.getNotice() != null) {
            post.setNotice(request.getNotice());
        }

        postRepository.flush();
        return findById(id, login);
    }

    @Transactional
    public void delete(Long id, Member login) {
        Post post = getPost(id);
        AuthService.checkOwner(post.getMember(), login);
        postRepository.delete(post);
    }

    private String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private String textOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private Book getBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("도서를 찾을 수 없어요."));
    }

    @Transactional(readOnly = true)
    public Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("이야기를 찾을 수 없어요."));
    }

    // 마이페이지: 내가 좋아요한 글
    @Transactional(readOnly = true)
    public Page<PostResponse> findMyLikedPosts(Long memberId, Pageable pageable) {
        return postRepository.findLikedPosts(memberId, pageable).map(post -> {
            PostResponse response = new PostResponse(post, false);
            response.setLiked(true);
            return response;
        });
    }

    // 마이페이지: 내가 쓴 글
    @Transactional(readOnly = true)
    public Page<PostResponse> findMyPosts(Long memberId, Pageable pageable) {
        return postRepository.findMyPosts(memberId, pageable)
                .map(post -> new PostResponse(post, false));
    }
}
