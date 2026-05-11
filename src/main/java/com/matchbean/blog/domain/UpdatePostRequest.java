package com.matchbean.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdatePostRequest {
    private UUID id;

    private String title;

    private String content;

    // 这里为什么传  UUID,而不是  对象
    private UUID categoryId;

    // 还有这里
    private Set<UUID> tagIds = new HashSet<>();

    private PostStatus status;
}
