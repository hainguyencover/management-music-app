package com.example.managementmusicapp.dto;

import lombok.Data;

@Data // @Data của Lombok = @Getter + @Setter + @ToString + ...
public class ArtistDTO {
    private Long id;
    private String name;
    private String bio;
    private String imageUrl;
}
