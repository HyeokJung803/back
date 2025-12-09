// src/main/java/com/korit/perfume/entity/User.java
package com.korit.perfume.entity;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class User {
    private Integer userId;
    private String username;
    private String password;
    private String email;
    private String name;
    private String profileImg;
    private String nickname;

    private Boolean isVerified;

    private LocalDateTime createDt;
    private LocalDateTime updateDt;
}