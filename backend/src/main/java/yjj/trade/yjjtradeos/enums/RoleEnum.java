package yjj.trade.yjjtradeos.enums;

/**
 * 用户角色枚举
 */
public enum RoleEnum {

    /**
     * 普通用户
     */
    USER("USER", "普通用户"),

    /**
     * 管理员
     */
    ADMIN("ADMIN", "管理员");

    private final String code;
    private final String description;

    RoleEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据code获取枚举
     */
    public static RoleEnum getByCode(String code) {
        for (RoleEnum roleEnum : values()) {
            if (roleEnum.code.equals(code)) {
                return roleEnum;
            }
        }
        return USER; // 默认为普通用户
    }
}
