package com.boogle.app.service;

import com.boogle.app.dto.BookResponse;
import com.boogle.app.entity.Book;
import com.boogle.app.entity.Member;
import com.boogle.app.exception.NotFoundException;
import com.boogle.app.repository.BookRepository;
import com.boogle.app.repository.TasteRepository;
import com.boogle.app.repository.TasteRepository.Taste;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecommendationService {
    private static final Sort POPULAR = Sort.by(Sort.Direction.DESC, "likeCount", "rating", "createdAt");

    private final BookRepository bookRepository;
    private final TasteRepository tasteRepository;
    private final BookService bookService;

    public List<BookResponse> findSimilarBooks(Long bookId, int size, Long viewerId) {
        Book target = bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("존재하지 않는 도서입니다."));
        int limit = Math.min(Math.max(size, 1), 12);

        Set<Long> readers = readersOf(List.of(bookId)).getOrDefault(bookId, Set.of());
        Map<Long, Double> scores = new HashMap<>();
        if (!readers.isEmpty()) {
            Map<Long, Set<Long>> together = booksOf(readers);
            together.remove(bookId);
            Map<Long, Set<Long>> popularity = readersOf(together.keySet());
            for (Map.Entry<Long, Set<Long>> entry : together.entrySet()) {
                int total = popularity.getOrDefault(entry.getKey(), entry.getValue()).size();
                scores.put(entry.getKey(), entry.getValue().size() / Math.sqrt((double) total * readers.size()));
            }
        }

        Set<Long> picked = topIds(scores, limit, Set.of(bookId));
        if (picked.size() < limit && target.getCategory() != null) {
            fill(picked, bookRepository.findByCategoryAndGenre(target.getCategory(), null,
                    PageRequest.of(0, limit + 5, POPULAR)).getContent(), limit, Set.of(bookId), null);
        }
        if (picked.size() < limit) {
            fill(picked, bookRepository.findAll(PageRequest.of(0, limit + 5, POPULAR)).getContent(),
                    limit, Set.of(bookId), null);
        }
        return load(picked, viewerId);
    }

    public List<BookResponse> findBooksForMember(Member member, int size) {
        int limit = Math.min(Math.max(size, 1), 12);
        Set<Long> seeds = booksOf(Set.of(member.getId())).keySet();
        if (seeds.isEmpty()) {
            return List.of();
        }

        Map<Long, Integer> neighborWeights = new HashMap<>();
        for (Map.Entry<Long, Set<Long>> entry : readersOf(seeds).entrySet()) {
            for (Long reader : entry.getValue()) {
                if (!reader.equals(member.getId())) {
                    neighborWeights.merge(reader, 1, Integer::sum);
                }
            }
        }

        Map<Long, Double> scores = new HashMap<>();
        if (!neighborWeights.isEmpty()) {
            Map<Long, Set<Long>> candidates = booksOf(neighborWeights.keySet());
            seeds.forEach(candidates::remove);
            Map<Long, Set<Long>> popularity = readersOf(candidates.keySet());
            for (Map.Entry<Long, Set<Long>> entry : candidates.entrySet()) {
                double sum = 0;
                for (Long reader : entry.getValue()) {
                    sum += neighborWeights.getOrDefault(reader, 0);
                }
                int total = popularity.getOrDefault(entry.getKey(), entry.getValue()).size();
                scores.put(entry.getKey(), sum / Math.sqrt(total));
            }
        }

        Set<Long> excluded = new HashSet<>(seeds);
        Set<Long> picked = new LinkedHashSet<>();
        for (Long id : topIds(scores, limit * 2, excluded)) {
            picked.add(id);
        }
        List<Book> scored = orderedBooks(picked);
        picked.clear();
        fill(picked, scored, limit, excluded, member.getId());
        if (picked.size() < limit) {
            fill(picked, bookRepository.findAll(PageRequest.of(0, limit + seeds.size() + 10, POPULAR)).getContent(),
                    limit, excluded, member.getId());
        }
        return load(picked, member.getId());
    }

    private Map<Long, Set<Long>> readersOf(Collection<Long> bookIds) {
        Map<Long, Set<Long>> result = new HashMap<>();
        if (bookIds.isEmpty()) return result;
        List<Taste> tastes = new ArrayList<>(tasteRepository.findLikesByBooks(bookIds));
        tastes.addAll(tasteRepository.findHighRatingsByBooks(bookIds));
        for (Taste taste : tastes) {
            result.computeIfAbsent(taste.getBookId(), key -> new HashSet<>()).add(taste.getMemberId());
        }
        return result;
    }

    private Map<Long, Set<Long>> booksOf(Collection<Long> memberIds) {
        Map<Long, Set<Long>> result = new HashMap<>();
        if (memberIds.isEmpty()) return result;
        List<Taste> tastes = new ArrayList<>(tasteRepository.findLikesByMembers(memberIds));
        tastes.addAll(tasteRepository.findHighRatingsByMembers(memberIds));
        for (Taste taste : tastes) {
            result.computeIfAbsent(taste.getBookId(), key -> new HashSet<>()).add(taste.getMemberId());
        }
        return result;
    }

    private Set<Long> topIds(Map<Long, Double> scores, int limit, Set<Long> excluded) {
        Set<Long> result = new LinkedHashSet<>();
        scores.entrySet().stream()
                .filter(entry -> !excluded.contains(entry.getKey()))
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .forEach(entry -> result.add(entry.getKey()));
        return result;
    }

    private void fill(Set<Long> picked, List<Book> books, int limit, Set<Long> excluded, Long ownerId) {
        for (Book book : books) {
            if (picked.size() >= limit) return;
            if (excluded.contains(book.getId())) continue;
            if (ownerId != null && book.getMember().getId().equals(ownerId)) continue;
            picked.add(book.getId());
        }
    }

    private List<Book> orderedBooks(Collection<Long> ids) {
        Map<Long, Book> found = new HashMap<>();
        for (Book book : bookRepository.findAllById(ids)) {
            found.put(book.getId(), book);
        }
        List<Book> ordered = new ArrayList<>();
        for (Long id : ids) {
            Book book = found.get(id);
            if (book != null) ordered.add(book);
        }
        return ordered;
    }

    private List<BookResponse> load(Collection<Long> ids, Long viewerId) {
        return bookService.toResponses(orderedBooks(ids), viewerId);
    }
}
