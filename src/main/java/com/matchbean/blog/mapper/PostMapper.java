package com.matchbean.blog.mapper;

import com.matchbean.blog.domain.CreatePostRequest;
import com.matchbean.blog.domain.UpdatePostRequest;
import com.matchbean.blog.domain.dtos.CreatePostRequestDto;
import com.matchbean.blog.domain.dtos.PostDto;
import com.matchbean.blog.domain.dtos.UpdatePostRequestDto;
import com.matchbean.blog.domain.entities.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PostMapper {

    @Mapping(source = "author", target = "author")
    @Mapping(source = "category", target = "category")
    @Mapping(source = "tags", target = "tags")
    PostDto toDto(Post post);

    CreatePostRequest toCreatePostRequest(CreatePostRequestDto dto);
    UpdatePostRequest toUpdatePostRequest(UpdatePostRequestDto dto);
}
