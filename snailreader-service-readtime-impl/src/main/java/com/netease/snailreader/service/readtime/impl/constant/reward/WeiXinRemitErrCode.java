package com.netease.snailreader.service.readtime.impl.constant.reward;

import com.netease.snailreader.common.component.enumeration.StringEnum;

public enum WeiXinRemitErrCode implements StringEnum {

    NAME_MISMATCH("NAME_MISMATCH", "亲爱的蜗牛用户你好，你提交的真实姓名信息验证没有通过，请至提现页面重新填写"),

    V2_ACCOUNT_SIMPLE_BAN("V2_ACCOUNT_SIMPLE_BAN", "亲爱的蜗牛用户你好，你绑定的微信账号未进行实名认证，请在微信中对绑定的微信账号进行实名认证后，再申请提现");

    private String code;

    private String message;

    WeiXinRemitErrCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public String getStringValue() {
        return code;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static WeiXinRemitErrCode parse(String code) {
        for (WeiXinRemitErrCode errCode : WeiXinRemitErrCode.values()) {
            if (errCode.getStringValue().equalsIgnoreCase(code)) {
                return errCode;
            }
        }
        return null;
    }
}
