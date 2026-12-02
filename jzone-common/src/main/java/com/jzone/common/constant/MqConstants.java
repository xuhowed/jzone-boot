package com.jzone.common.constant;

/**
 * RocketMQ Topic/Tag 常量
 */
public interface MqConstants {

    /** 操作日志 Topic */
    String TOPIC_OPER_LOG = "jzone-oper-log";

    /** 短信发送 Topic */
    String TOPIC_SMS = "jzone-sms";

    /** 示例模块中间件体验 Topic */
    String TOPIC_DEMO_MIDDLEWARE = "jzone-demo-middleware";

    /** 默认 Tag */
    String TAG_DEFAULT = "*";
}
