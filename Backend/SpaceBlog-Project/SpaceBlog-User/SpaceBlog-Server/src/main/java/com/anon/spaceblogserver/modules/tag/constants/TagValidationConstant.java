package com.anon.spaceblogserver.modules.tag.constants;


/**
 * 用于验证和标准化过程中的参数校验
 */
public class TagValidationConstant {


    private TagValidationConstant() {
    }


    public static final int MAX_DISPLAY_NAME_LENGTH = 64;
    public static final int MAX_SLUG_LENGTH = 120;
    public static final int DEFAULT_LIMIT = 10;
    public static final int MAX_LIMIT = 50;

}
