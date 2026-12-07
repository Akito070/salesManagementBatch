package com.training.batch.validation;

import com.training.batch.validation.ValidationIssue.Severity;

/**
 * 出荷情報の検証エラーを表す列挙型。
 * 各エラーにはエラーコード、エラーメッセージ、エラーレベルが関連付けられている。
 * ShipmentValidationError
 */
public enum ShipmentValidationError {

    SHIPMENT_INFO_NOT_FOUND("SHIP001", "出荷情報が存在しません。", ValidationIssue.Severity.ERROR),
    TRACKING_NO_NOT_FOUND("SHIP002", "追跡番号が登録されていません。", ValidationIssue.Severity.ERROR),
    SHIPMENT_DATE_MISSING("SHIP003", "出荷日が登録されていません。", ValidationIssue.Severity.ERROR);

    private final String errorCode;
    private final String errorMessage;
    private final Severity errorLevel;

    ShipmentValidationError(String errorCode, String errorMessage, Severity errorLevel) {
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
