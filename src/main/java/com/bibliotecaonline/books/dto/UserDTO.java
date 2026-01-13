package com.bibliotecaonline.books.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Integer id;
    private String email;
    private String name;
    private String password;
}