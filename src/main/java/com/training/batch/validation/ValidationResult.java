package com.training.batch.validation;

import java.util.List;

import com.training.batch.constant.OrderExceptionMessages;

/**
 * 検証結果を表すクラス。
 * ValidationResult は、検証中に発生したすべての ValidationIssue
 * を保持し、エラーが存在するかどうかを判定するためのメソッドを提供する。
 */
public class ValidationResult {
    private final List<ValidationIssue> issues;

    public ValidationResult(List<ValidationIssue> issues) {
        this.issues = issues;
    }

    /**
     * 検証中に発生したすべての ValidationIssue を取得する。
     * 
     * @return 検証結果のリスト
     */
    public List<ValidationIssue> getIssues() {
        return issues;
    }

    /**
     * 検証が成功した場合の ValidationResult を生成する。
     * 
     * @return 成功した ValidationResult インスタンス
     */
    public static ValidationResult success() {
        return new ValidationResult(List.of());
    }

    /**
     * 検証が失敗した場合の ValidationResult を生成する。
     * 
     * @param issue 発生した検証エラー
     * @return 失敗した ValidationResult インスタンス
     * @throws IllegalArgumentException issue の重要度が ERROR ではない場合
     */
    public static ValidationResult failure(ValidationIssue issue) {
        if (issue.severity() != ValidationIssue.Severity.ERROR) {
            throw new IllegalArgumentException(OrderExceptionMessages.INVALID_FAILURE_ISSUE);
        }
        return new ValidationResult(List.of(issue));
    }

    /**
     * 検証中にエラーが存在するかどうかを判定する。
     * 
     * @return エラーが存在する場合は true、それ以外は false
     */
    public boolean hasErrors() {
        // 重要度が ERROR の issue が存在するかどうかを判定する
        return issues.stream().anyMatch(issue -> issue.severity() == ValidationIssue.Severity.ERROR);
    }
}
