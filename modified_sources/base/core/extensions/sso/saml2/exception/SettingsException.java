package com.deloitte.tms.base.core.extensions.sso.saml2.exception;

public class SettingsException extends Exception {

	private static final long serialVersionUID = 1L;

    public static final int SETTINGS_INVALID_SYNTAX = 1;
    public static final int SETTINGS_INVALID = 2;
    public static final int CERT_NOT_FOUND = 3;
    public static final int PRIVATE_KEY_NOT_FOUND = 4;
    public static final int PUBLIC_CERT_FILE_NOT_FOUND = 5;    
    public static final int PRIVATE_KEY_FILE_NOT_FOUND = 6;
    
    private int errorCode;
	
	public SettingsException(String message, int errorCode) {
		super(message);
		this.errorCode = errorCode;
	}
	
    /*** 获取ErrorCode的值
 * @return 返回整数结果
 */
    public int getErrorCode() {
        return errorCode;
    }

}
