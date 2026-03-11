package com.alphaforum.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateThreadRequest {

    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;

    private String content;
}
