package com.anon.common.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String account;
    private String password;
    private Boolean remember;
}
