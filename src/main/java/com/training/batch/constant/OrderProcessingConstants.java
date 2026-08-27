package com.training.batch.constant;

/**
 * 注文処理バッチで利用する定数をまとめたクラス。
 */
public final class OrderProcessingConstants {

    /**
     * 注文ステータスコードの定数。
     */
    public static final class StatusCode {
        // 処理対象の注文
        public static final String PROCESSING = "PROCESSING";
        // 正常に処理が完了した注文
        public static final String COMPLETE = "COMPLETE";
        // 処理中にエラーが発生した注文
        public static final String ERROR = "ERROR";
    }

    /**
     * 注文処理時に記録するエラーコードの定数。
     */
    public static final class ErrorCode {
        // 汎用エラーコード
        public static final String GENERIC_ERROR = "ERROR";
        // 支払情報が存在しない
        public static final String PAY001 = "PAY001";
        // 支払日が未設定
        public static final String PAY002 = "PAY002";
        // 支払額が不正
        public static final String PAY003 = "PAY003";
        // 出荷情報が存在しない
        public static final String SHIP001 = "SHIP001";
        // 出荷日が未設定
        public static final String SHIP002 = "SHIP002";
    }

    /**
     * バッチ処理結果を表す定数。
     */
    public static final class BatchResult {
        // すべての処理が成功
        public static final String SUCCESS = "SUCCESS";
        // 一部の処理でエラーが発生
        public static final String PARTIAL_ERROR = "PARTIAL_ERROR";
        // バッチ全体としてエラー終了
        public static final String ERROR = "ERROR";
        // バッチ全体として致命的なエラーが発生
        public static final String FATAL_ERROR = "FATAL_ERROR";
    }
}
