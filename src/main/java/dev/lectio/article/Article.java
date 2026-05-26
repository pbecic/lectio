package dev.lectio.article;

import dev.lectio.tag.Tag;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "article")
public class Article {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    private String url;

    @Column(nullable = false)
    private String title;

    private String author;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ArticleStatus status;

    @Column(name = "published_at")
    private OffsetDateTime publishedAt;

    @Column(name = "added_at", nullable = false)
    private OffsetDateTime addedAt;

    @Column(name = "read_at")
    private OffsetDateTime readAt;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "article_tag",
            joinColumns = @JoinColumn(name = "article_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    protected Article() { /* JPA */ }

    public Article(UUID id, String url, String title, String author,
                   String content, ArticleStatus status,
                   OffsetDateTime publishedAt, OffsetDateTime addedAt) {
        this.id = id;
        this.url = url;
        this.title = title;
        this.author = author;
        this.content = content;
        this.status = status;
        this.publishedAt = publishedAt;
        this.addedAt = addedAt;
    }

    // --- domain behavior ---

    public void markRead() {
        this.readAt = OffsetDateTime.now();
    }

    public void archive() {
        this.status = ArticleStatus.ARCHIVED;
    }

    public void addTag(Tag tag) {
        this.tags.add(tag);
    }

    // --- getters ---
    public UUID getId() { return id; }
    public String getUrl() { return url; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getContent() { return content; }
    public ArticleStatus getStatus() { return status; }
    public OffsetDateTime getPublishedAt() { return publishedAt; }
    public OffsetDateTime getAddedAt() { return addedAt; }
    public OffsetDateTime getReadAt() { return readAt; }
    public Set<Tag> getTags() { return tags; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Article other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
