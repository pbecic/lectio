package dev.lectio.article;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService service;

    public ArticleController(ArticleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody CreateArticleRequest req) {
        var article = service.create(req);
        return ResponseEntity
                .created(URI.create("/api/articles/" + article.getId()))
                .body(ArticleResponse.from(article));
    }

    @GetMapping("/{id}")
    public ArticleResponse get(@PathVariable UUID id) {
        return ArticleResponse.from(service.get(id));
    }

    @GetMapping
    public Page<ArticleResponse> list(Pageable pageable) {
        return service.list(pageable).map(ArticleResponse::from);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
