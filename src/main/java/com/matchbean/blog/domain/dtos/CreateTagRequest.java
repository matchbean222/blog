package com.matchbean.blog.domain.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateTagRequest {

    @NotEmpty(message = "At least one tag must be provided")
    @Size(max = 10, message = "Maximum {max} is allowed")
    private Set<
            @Size(min = 2,max = 30,message = "tag name must be between {min} and {max} characters")
            @Pattern(regexp = "^[\\w\\s-]+$",message = "tag name can only have letters,numbers， spaces, and hyphens")
                    String> names;
}
