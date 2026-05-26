package dev.lectio.article;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

public record CreateArticleRequest(
        @URL @Size(max = 2048) String url,
        @NotBlank @Size(max = 512) String title,
        @Size(max = 255) String author,
        String content
) {}

record ArticleResponse(
        UUID id,
        String url,
        String title,
        String author,
        ArticleStatus status,
        OffsetDateTime publishedAt,
        OffsetDateTime addedAt,
        OffsetDateTime readAt,
        Set<String> tags
) {
    static ArticleResponse from(Article a) {
        return new ArticleResponse(
                a.getId(),
                a.getUrl(),
                a.getTitle(),
                a.getAuthor(),
                a.getStatus(),
                a.getPublishedAt(),
                a.getAddedAt(),
                a.getReadAt(),
                a.getTags().stream().map(t -> t.getName()).collect(java.util.stream.Collectors.toUnmodifiableSet())
        );
    }
}
