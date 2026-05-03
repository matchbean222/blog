package com.matchbean.blog.mapper;

import com.matchbean.blog.domain.PostStatus;
import com.matchbean.blog.domain.dtos.CategoryDto;
import com.matchbean.blog.domain.dtos.CreateCategoryRequest;
import com.matchbean.blog.domain.entities.Category;
import com.matchbean.blog.domain.entities.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    @Mapping(target = "postCount", source = "posts", qualifiedByName = "calculatePostCount")
    CategoryDto toDto(Category category);

    Category toEntity(CreateCategoryRequest request);

    @Named("calculatePostCount")
    default long calculatePostCount(List<Post> posts) {
        if (posts == null) {
            return 0;
        }
        return posts.stream()
                .filter(p -> p.getStatus() == PostStatus.PUBLISHED)
                .count();
    }
}
