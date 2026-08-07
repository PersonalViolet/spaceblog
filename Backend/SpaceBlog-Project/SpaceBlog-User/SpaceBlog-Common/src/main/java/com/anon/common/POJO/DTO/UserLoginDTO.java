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
    /** 设备指纹：由前端基于浏览器环境生成，用于 JWT 令牌绑定设备 */
    private String deviceId;
}
