package com.pickglow.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 图形验证码VO
 */
@Data
public class CaptchaVO implements Serializable {

	/**
	 * 图形验证码 key
	 */
	private String captchaKey;

	/**
	 * 图形验证码图片, 进行 base64 编码
	 */
	private String captchaImage;

	private static final long serialVersionUID = 1L;
}