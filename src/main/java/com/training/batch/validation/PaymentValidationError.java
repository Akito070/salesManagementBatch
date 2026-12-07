package com.training.batch.validation;

import com.training.batch.validation.ValidationIssue.Severity;

/**
 * 支払情報の検証エラーを表す列挙型。
 * 各エラーにはエラーコード、エラーメッセージ、エラーレベルが関連付けられている。
 * PaymentValidationError
 */
public enum PaymentValidationError {

    PAYMENT_INFO_NOT_FOUND("PAY001", "支払情報が存在しません。", ValidationIssue.Severity.ERROR),
    PAYMENT_DATE_MISSING("PAY002", "支払日が登録されていません。", ValidationIssue.Severity.ERROR),
    PAYMENT_AMOUNT_INVALID("PAY003", "支払額が0以下です。", ValidationIssue.Severity.ERROR);

    private final String errorCode;
    private final String errorMessage;
    private final Severity errorLevel;

    PaymentValidationError(String errorCode, String errorMessage, Severity errorLevel) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.errorLevel = errorLevel;
    }

    /**
     * ValidationIssue オブジェクトに変換する。
     * 
     * @return ValidationIssue オブジェクト
     */
    public ValidationIssue toIssue() {
        return new ValidationIssue(
                errorCode,
                errorMessage,
                errorLevel);
    }
}
