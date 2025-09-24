package net.ethandankiw.data.enums;

/**
 * Type of token according to JSON format. Can be one of the following characters:
 * <p>{</p>
 * <p>}</p>
 * <p>[</p>
 * <p>]</p>
 * <p>:</p>
 * <p>,</p>
 * <p>" or '</p>
 * <p>digit or -</p>
 * <p>t or T for TRUE</p>
 * <p>f or F for FALSE</p>
 * <p>n or N for NULL</p>
 */
public enum JsonTokenType {
	LEFT_BRACE,
	RIGHT_BRACE,
	LEFT_BRACKET,
	RIGHT_BRACKET,
	COLON,
	COMMA,
	STRING,
	NUMBER,
	TRUTHY,
	FALSY,
	NULL,
	EOF
}
