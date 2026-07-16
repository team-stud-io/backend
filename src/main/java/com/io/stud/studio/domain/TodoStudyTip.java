package com.io.stud.studio.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "TODO_STUDY_TIPS")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TodoStudyTip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "todo_id", nullable = false)
    private DailyTodo todo;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Lob
    @Column(name = "content", nullable = false)
    private String content;

    @Builder
    public TodoStudyTip(DailyTodo todo, int displayOrder, String title, String content) {
        this.todo = todo;
        this.displayOrder = displayOrder;
        this.title = title;
        this.content = content;
    }

    void assignTodo(DailyTodo todo) {
        this.todo = todo;
    }
}
