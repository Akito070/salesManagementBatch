package com.training.batch.constant;

/**
 * ログメッセージの定数を定義するクラス。
 * このクラスは、注文処理バッチの実行中に使用されるログメッセージを一元管理するための定数クラスです。
 * OrderLogMessages
 */
public final class OrderLogMessages {

    /**
     * ログINFOメッセージの定数
     * このクラスは、注文処理バッチの実行中に使用されるログメッセージを一元管理するための定数クラスです。
     */
    /* バッチ開始メッセージ */
    public static final String BATCH_START = "=== 注文バッチ 開始 ===";
    /* バッチ終了メッセージ */
    public static final String BATCH_END = "=== 注文バッチ 終了 ===";
    /* バッチ履歴保存メッセージ */
    public static final String BATCH_HISTORY_SAVED = "バッチ履歴を保存しました。BATCH_NAME: {}, STATUS: {}, TOTAL_COUNT: {}, SUCCESS_COUNT: {}, ERROR_COUNT: {}, MESSAGE: {}";

    /* 注文処理成功メッセージ */
    public static final String ORDER_PROCESSING_SUCCESS = "注文処理が成功しました。ORDER_ID: {}";
    /* 注文ステータス更新メッセージ */
    public static final String ORDER_STATUS_UPDATED = "注文ステータスを更新しました。ORDER_ID: {}, 新しいステータス: {}";

    /**
     * ログERRORメッセージの定数
     * このクラスは、注文処理バッチの実行中に使用されるログメッセージを一元管理するための定数クラスです。
     */
    /* ステータスが見つからない場合のエラーメッセージ */
    public static final String STATUS_NOT_FOUND = "ステータス情報に {} ステータスが存在しません";
    /* バッチ処理中の致命的なエラー発生時のメッセージ */
    public static final String BATCH_ERROR = "注文バッチで致命的なエラーが発生しました";

    /* 注文処理エラー */
    public static final String ORDER_PROCESSING_ERROR = "注文処理中にエラーが発生しました。ORDER_ID: {}, エラー: {}";
    /* エラーログ記録メッセージ */
    public static final String ERROR_LOG_RECORDING = "エラーログを記録しました。ORDER_ID: {}, BATCH_NAME: {}, ERROR_CODE: {}, ERROR_MESSAGE: {}, ERROR_LEVEL: {}";

}
