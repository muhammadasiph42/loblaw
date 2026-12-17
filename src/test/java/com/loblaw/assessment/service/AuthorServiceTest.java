package com.loblaw.assessment.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AuthorServiceTest {
    private static final String API_BASE_URL = "https://jsonmock.hackerrank.com/api";

    private MockRestServiceServer mockServer;
    private AuthorService authorService;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(API_BASE_URL);
        mockServer = MockRestServiceServer.bindTo(builder).build();
        authorService = new AuthorService(builder.build());
    }

    @Test
    void rejectsNullOrBlankAuthorName() {
        assertThatThrownBy(() -> authorService.getAuthorHistory(null))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThatThrownBy(() -> authorService.getAuthorHistory("  "))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        mockServer.verify();
    }

    @Test
    void returnsEmptyHistoryWhenUserResponseIsNull() {
        mockServer.expect(requestTo(API_BASE_URL + "/article_users?username=alice"))
                .andRespond(withSuccess("null", MediaType.APPLICATION_JSON));
        mockServer.expect(requestTo(API_BASE_URL + "/articles?author=alice&page=1"))
                .andRespond(withSuccess("""
                        {"total_pages":1,"data":[]}
                        """, MediaType.APPLICATION_JSON));

        assertThat(authorService.getAuthorHistory("alice")).isEmpty();
        mockServer.verify();
    }

    @Test
    void returnsEmptyHistoryWhenUserDataIsEmpty() {
        mockServer.expect(requestTo(API_BASE_URL + "/article_users?username=alice"))
                .andRespond(withSuccess("""
                        {"data":[]}
                        """, MediaType.APPLICATION_JSON));
        mockServer.expect(requestTo(API_BASE_URL + "/articles?author=alice&page=1"))
                .andRespond(withSuccess("""
                        {"total_pages":1,"data":[]}
                        """, MediaType.APPLICATION_JSON));

        assertThat(authorService.getAuthorHistory("alice")).isEmpty();
        mockServer.verify();
    }

    @Test
    void handlesMissingPaginationMetadata() {
        mockServer.expect(requestTo(API_BASE_URL + "/article_users?username=alice"))
                .andRespond(withSuccess("""
                        {"data":[{"about":"Author bio"}]}
                        """, MediaType.APPLICATION_JSON));
        mockServer.expect(requestTo(API_BASE_URL + "/articles?author=alice&page=1"))
                .andRespond(withSuccess("""
                        {"data":[{"title":"Only page"}]}
                        """, MediaType.APPLICATION_JSON));

        assertThat(authorService.getAuthorHistory("alice")).containsExactly("Author bio", "Only page");
        mockServer.verify();
    }

    @Test
    void handlesNullArticleResponse() {
        mockServer.expect(requestTo(API_BASE_URL + "/article_users?username=alice"))
                .andRespond(withSuccess("""
                        {"data":[{"about":"Author bio"}]}
                        """, MediaType.APPLICATION_JSON));
        mockServer.expect(requestTo(API_BASE_URL + "/articles?author=alice&page=1"))
                .andRespond(withSuccess("null", MediaType.APPLICATION_JSON));

        assertThat(authorService.getAuthorHistory("alice")).containsExactly("Author bio");
        mockServer.verify();
    }

    @Test
    void skipsNullEntriesAndCollectsAboutAndArticleTitlesAcrossPages() {
        mockServer.expect(requestTo(API_BASE_URL + "/article_users?username=alice"))
                .andRespond(withSuccess("""
                        {"data":[null,{"about":"Author bio"},{"about":"  "}]}
                        """, MediaType.APPLICATION_JSON));
        mockServer.expect(requestTo(API_BASE_URL + "/articles?author=alice&page=1"))
                .andRespond(withSuccess("""
                        {"total_pages":2,"data":[null,{"title":"Article title"},{"title":"","story_title":"Story title"}]}
                        """, MediaType.APPLICATION_JSON));
        mockServer.expect(requestTo(API_BASE_URL + "/articles?author=alice&page=2"))
                .andRespond(withSuccess("""
                        {"data":[{"title":"  ","story_title":"Second story"}]}
                        """, MediaType.APPLICATION_JSON));

        assertThat(authorService.getAuthorHistory("alice"))
                .containsExactly("Author bio", "Article title", "Story title", "Second story");
        mockServer.verify();
    }

    @Test
    void returnsArticlesEvenWhenUserNotFound() {
        mockServer.expect(requestTo(API_BASE_URL + "/article_users?username=alice"))
                .andRespond(withSuccess("""
                        {"data":[]}
                        """, MediaType.APPLICATION_JSON));
        mockServer.expect(requestTo(API_BASE_URL + "/articles?author=alice&page=1"))
                .andRespond(withSuccess("""
                        {"total_pages":1,"data":[{"title":"Orphan article"}]}
                        """, MediaType.APPLICATION_JSON));

        assertThat(authorService.getAuthorHistory("alice")).containsExactly("Orphan article");
        mockServer.verify();
    }
}
