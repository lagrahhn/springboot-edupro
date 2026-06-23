package cn.srw.springbootedupro.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String originalId; // 爬取的网站中提供的源id

    private String answer;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String questionContent; // 问题内容

    @Column(columnDefinition = "TEXT")
    private String optionsContent; // 选项内容，以表格的形式

    @Column(nullable = false)
    private String subject; // 试题科目

    @Column(nullable = false)
    private String grade; // 试题年级

    @Column(nullable = false)
    private String questionType; // 试题类型

    @Column(length = 50)
    private String difficultyLevel; // 试题难度等级，举例0.85

    @Column(columnDefinition = "TEXT")
    private String knowledgePoints; // 知识点

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt; // 创建时间

    @UpdateTimestamp
    private LocalDateTime updatedAt; // 更新时间
}
