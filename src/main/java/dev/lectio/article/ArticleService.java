package dev.lectio.article;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class ArticleService {

    private final ArticleRepository repository;

    public ArticleService(ArticleRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Article create(CreateArticleRequest req) {
        var article = new Article(
                UUID.randomUUID(),
                req.url(),
                req.title(),
                req.author(),
                req.content(),
                ArticleStatus.PENDING,
                null,
                OffsetDateTime.now()
        );
        return repository.save(article);
    }

    @Transactional(readOnly = true)
    public Article get(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ArticleNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<Article> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ArticleNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
