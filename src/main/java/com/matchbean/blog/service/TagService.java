package com.matchbean.blog.service;

import com.matchbean.blog.domain.entities.Tag;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface TagService {
    List<Tag> getTags();
    List<Tag> createTags(Set<String> tags);
    void deleteTag(UUID id);
    Tag getTagById(UUID id);

    // TODO 返回值 是 List ，有重复的？  为什么，不知道, 啊 ，我知道了，为了防止用户犯傻 ，传了重复的 Tag
    List<Tag> getTagByIds(Set<UUID> ids );

}
