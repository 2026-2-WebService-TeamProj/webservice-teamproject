package com.webservice.travel.bookmark;

import com.webservice.travel.article.Article;
import com.webservice.travel.article.ArticleRepository;
import com.webservice.travel.article.dto.ArticleResponse;
import com.webservice.travel.bookmark.dto.BookmarkResponse;
import com.webservice.travel.global.exception.NotFoundException;
import com.webservice.travel.user.User;
import com.webservice.travel.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;

    /** 북마크 추가: 이미 북마크한 글이면 새로 만들지 않고 현재 상태를 그대로 돌려준다. */
    @Transactional
    public BookmarkResponse add(Long articleId, Long userId) {
        Article article = findArticle(articleId);

        if (!bookmarkRepository.existsByUserIdAndArticleId(userId, articleId)) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id=" + userId));
            bookmarkRepository.save(new Bookmark(user, article));
        }
        return status(articleId, userId);
    }

    /** 북마크 취소: 북마크하지 않은 글이어도 오류 없이 현재 상태를 돌려준다. */
    @Transactional
    public BookmarkResponse remove(Long articleId, Long userId) {
        findArticle(articleId);
        bookmarkRepository.findByUserIdAndArticleId(userId, articleId)
                .ifPresent(bookmarkRepository::delete);
        return status(articleId, userId);
    }

    /** 북마크 상태 조회: 로그인하지 않았으면(userId == null) bookmarked는 false */
    public BookmarkResponse getStatus(Long articleId, Long userId) {
        findArticle(articleId);
        return status(articleId, userId);
    }

    /** 내가 북마크한 후기 목록 */
    public List<ArticleResponse> getMyBookmarks(Long userId) {
        return bookmarkRepository.findBookmarkedArticles(userId).stream()
                .map(ArticleResponse::from)
                .toList();
    }

    private BookmarkResponse status(Long articleId, Long userId) {
        boolean bookmarked = userId != null && bookmarkRepository.existsByUserIdAndArticleId(userId, articleId);
        return new BookmarkResponse(articleId, bookmarked, bookmarkRepository.countByArticleId(articleId));
    }

    private Article findArticle(Long articleId) {
        return articleRepository.findById(articleId)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다. id=" + articleId));
    }
}
