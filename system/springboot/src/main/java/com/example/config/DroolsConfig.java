package com.example.config;

import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.KieModule;
import org.kie.api.builder.ReleaseId;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.internal.io.ResourceFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.IOException;

/**
 * Drools规则引擎配置类
 * 负责加载DRL规则文件并创建KieContainer
 */
@Configuration
public class DroolsConfig {

    private static final String RULES_PATH = "rules/";

    /**
     * 获取规则文件资源
     */
    private Resource[] getRuleFiles() throws IOException {
        ResourcePatternResolver resourcePatternResolver = new PathMatchingResourcePatternResolver();
        return resourcePatternResolver.getResources("classpath*:" + RULES_PATH + "**/*.drl");
    }

    /**
     * 创建KieFileSystem并加载所有规则文件
     */
    private KieFileSystem createKieFileSystem() throws IOException {
        KieFileSystem kieFileSystem = KieServices.Factory.get().newKieFileSystem();
        for (Resource file : getRuleFiles()) {
            kieFileSystem.write(ResourceFactory.newClassPathResource(
                    RULES_PATH + file.getFilename(), "UTF-8"));
        }
        return kieFileSystem;
    }

    /**
     * 创建KieContainer
     * 使用单例模式确保只有一个容器实例
     */
    @Bean
    public KieContainer kieContainer() throws IOException {
        KieServices kieServices = KieServices.Factory.get();
        KieFileSystem kieFileSystem = createKieFileSystem();
        
        ReleaseId releaseId = kieServices.newReleaseId("com.example", "scheduling-rules", "1.0.0");
        kieFileSystem.generateAndWritePomXML(releaseId);
        
        KieBuilder kieBuilder = kieServices.newKieBuilder(kieFileSystem);
        kieBuilder.buildAll();
        
        if (kieBuilder.getResults().hasMessages(org.kie.api.builder.Message.Level.ERROR)) {
            throw new RuntimeException("规则文件编译错误: " + kieBuilder.getResults().toString());
        }
        
        return kieServices.newKieContainer(releaseId);
    }

    /**
     * 创建KieBase（规则库）
     */
    @Bean
    public KieBase kieBase(KieContainer kieContainer) {
        return kieContainer.getKieBase();
    }

    /**
     * 创建KieSession（规则会话）
     * 注意：KieSession不是线程安全的，每次使用应该新建
     */
    @Bean
    public KieSession kieSession(KieContainer kieContainer) {
        return kieContainer.newKieSession();
    }
}
