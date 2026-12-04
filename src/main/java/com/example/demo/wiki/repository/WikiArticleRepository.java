package com.example.demo.wiki.repository;

import com.example.demo.shared.domain.WikiArticleType;
import com.example.demo.wiki.entity.WikiArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WikiArticleRepository extends JpaRepository<WikiArticle, Long> {

    Optional<WikiArticle> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<WikiArticle> findAllByOrderByUpdatedAtDesc();

    List<WikiArticle> findByTypeOrderByUpdatedAtDesc(WikiArticleType type);

    List<WikiArticle> findTop4ByOrderByViewsDesc();

    List<WikiArticle> findTop3ByCategoryAndIdNotOrderByUpdatedAtDesc(String category, Long id);

    List<WikiArticle> findTop3ByTypeAndIdNotOrderByUpdatedAtDesc(WikiArticleType type, Long id);

    long countByType(WikiArticleType type);

    /** Indica si un ticket ya tiene documentación (artículo de wiki) asociada. */
    boolean existsByLinkedTicketId(Long ticketId);

    @Query("""
            select w from WikiArticle w
            where lower(w.title) like lower(concat('%', :q, '%'))
               or lower(w.summary) like lower(concat('%', :q, '%'))
               or lower(w.content) like lower(concat('%', :q, '%'))
               or lower(w.category) like lower(concat('%', :q, '%'))
            order by w.updatedAt desc
            """)
    List<WikiArticle> search(@Param("q") String query);
}
