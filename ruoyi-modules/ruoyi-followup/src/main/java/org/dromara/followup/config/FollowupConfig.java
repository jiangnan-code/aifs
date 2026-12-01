package org.dromara.followup.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * AI 随访模块配置。
 */
@AutoConfiguration
@EnableScheduling
@EnableConfigurationProperties(FollowupProperties.class)
public class FollowupConfig {
}
