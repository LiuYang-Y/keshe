package com.example.xupt.pojo;

import lombok.Data;
import java.util.Date;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String name;
    private String role;
    private String email;
    private Integer status;
    private String avatar;
    private Date createdAt;
    private Date updatedAt;
}