package com.backend.itjob.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@TableName("interview_practice_questions")
public class InterviewPracticeQuestion {

    @TableId(type = IdType.ASSIGN_UUID)
    private UUID id;

    private String category;
    private String level;
    private String difficulty;
    private String question;
    private String hint;

    @TableField("sample_answer")
    private String sampleAnswer;

    @TableField("code_snippet")
    private String codeSnippet;

    @TableField("display_order")
    private Integer displayOrder;

    @TableField("is_active")
    private boolean active;

    @TableField("created_at")
    private OffsetDateTime createdAt;

    @TableField("updated_at")
    private OffsetDateTime updatedAt;
}
