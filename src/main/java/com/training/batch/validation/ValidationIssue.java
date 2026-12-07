package com.training.batch.validation;

/**
 * 検証エラーを表すクラス。
 * ValidationIssue は、エラーコード、エラーメッセージ、およびエラーの深刻度を保持する。
 */
public record ValidationIssue(
        // エラーコード
        String errorCode,
        // エラーメッセージ
        String errorMessage,
        // エラーの深刻度
        Severity severity) {

    public enum Severity {
        ERROR,
        WARNING,
        INFO
    }
}