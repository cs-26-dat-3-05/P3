package com.place2book.internal.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables {@code @Scheduled}, which the jobs use
 */
@Configuration
@EnableScheduling
class SchedulingConfig {}
