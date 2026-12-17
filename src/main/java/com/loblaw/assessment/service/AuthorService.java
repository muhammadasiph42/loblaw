package com.loblaw.assessment.service;

import com.loblaw.assessment.dto.Article;
import com.loblaw.assessment.dto.ArticleUser;
import com.loblaw.assessment.dto.PagedResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class AuthorService {
    private static final ParameterizedTypeReference<PagedResponse<ArticleUser>> ARTICLE_USER_RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };
    private static final ParameterizedTypeReference<PagedResponse<Article>> ARTICLE_RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };
    private final RestClient restClient;

    public AuthorService(RestClient restClient) {
        this.restClient = Objects.requireNonNull(restClient, "restClient must not be null");
    }

    public List<String> getAuthorHistory(String authorName) {
        if (!StringUtils.hasText(authorName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "authorName must not be blank");
        }

        List<String> authorHistory = new ArrayList<>();
        PagedResponse<ArticleUser> articleUserResp = restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/article_users")
                        .queryParam("username", authorName)
                        .build())
                .retrieve()
                .body(ARTICLE_USER_RESPONSE_TYPE);
        if (articleUserResp != null && articleUserResp.data() != null) {

            for (ArticleUser articleUser : articleUserResp.data()) {
                if (articleUser != null && StringUtils.hasText(articleUser.about())) {
                    authorHistory.add(articleUser.about());
                }
            }
        }

        int totalPages = 1;
        for (int page = 1; page <= totalPages; page++) {
            int requestedPage = page;
            PagedResponse<Article> articleResp = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/articles")
                            .queryParam("author", authorName)
                            .queryParam("page", requestedPage)
                            .build())
                    .retrieve()
                    .body(ARTICLE_RESPONSE_TYPE);
            if (articleResp != null && articleResp.data() != null) {
                totalPages = articleResp.totalPages() == null ? 0 : articleResp.totalPages();
                for (Article article : articleResp.data()) {
                    if (article == null) {
                        continue;
                    }
                    if (StringUtils.hasText(article.title())) {
                        authorHistory.add(article.title());
                    } else if (StringUtils.hasText(article.storyTitle())) {
                        authorHistory.add(article.storyTitle());
                    }
                }
            }
        }
        return authorHistory;
    }
}
