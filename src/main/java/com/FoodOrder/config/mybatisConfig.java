package com.FoodOrder.config;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

@Configuration
@MapperScan("com.FoodOrder.mapper") // This tells Spring where your mappers are
public class mybatisConfig {

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);

        // If you have XML mapper files in resources, add this line:
        factoryBean.setMapperLocations(new PathMatchingResourcePatternResolver()
             .getResources("classpath:mapper/*.xml"));

        return factoryBean.getObject();
    }
}