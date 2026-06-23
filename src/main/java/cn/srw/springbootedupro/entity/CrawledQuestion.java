package cn.srw.springbootedupro.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "crawled_question")
public class CrawledQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long crawlRecordId;
    
    private String originalId;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String questionContent;
    
    @Column(columnDefinition = "TEXT")
    private String optionsContent;
    
    @Column(nullable = false)
    private String subject;
    
    @Column(nullable = false)
    private String grade;
    
    @Column(nullable = false)
    private String questionType;
    
    @Column(nullable = false)
    private int pageNum;
    
    @Column(nullable = false)
    private int questionNum;
    
    @Column(length = 255)
    private String source;
    
    @Column(length = 50)
    private String difficultyLevel;
    
    @Column(columnDefinition = "TEXT")
    private String knowledgePoints;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}