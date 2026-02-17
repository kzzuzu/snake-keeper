package com.snakekeeper;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Profile;

/**
 * 測試配置類
 * 用於定義測試環境專用的 Bean 配置
 * 適用於前後端分離架構，可在此配置測試用的 Mock 服務或測試數據
 */
@TestConfiguration
@Profile("test")
public class TestConfig {

    // 未來可在此添加測試用的 Bean 配置
    // 例如：Mock 的外部服務、測試數據初始化器等

}
