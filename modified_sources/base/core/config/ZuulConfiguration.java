package com.deloitte.tms.base.core.config;

import org.springframework.cloud.netflix.zuul.metrics.DefaultCounterFactory;
import org.springframework.cloud.netflix.zuul.metrics.EmptyCounterFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.netflix.zuul.monitoring.CounterFactory;

@Configuration
public class ZuulConfiguration {
	/*** 获取ZullDefaultCounterFactory的值
 * @return 返回CounterFactory类型的对象
 */
	@Bean
	public CounterFactory getZullDefaultCounterFactory() {
		DefaultCounterFactory.initialize(new EmptyCounterFactory());
		return DefaultCounterFactory.instance();
	}
}
